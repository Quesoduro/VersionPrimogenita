package com.example.ui.state

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.cloud.ActivityFeedItem
import com.example.data.cloud.CloudBeachReport
import com.example.data.cloud.CloudBoatReport
import com.example.data.cloud.CloudBusinessPromotion
import com.example.data.cloud.CloudChatMessage
import com.example.data.cloud.CloudChatThread
import com.example.data.cloud.CloudCommentReaction
import com.example.data.cloud.CloudCommunityComment
import com.example.data.cloud.CloudCommunityPoll
import com.example.data.cloud.CloudCommunityReaction
import com.example.data.cloud.CloudCulturalEvent
import com.example.data.cloud.CloudGlobalChatMessage
import com.example.data.cloud.CloudJobOffer
import com.example.data.cloud.CloudLostAndFound
import com.example.data.cloud.CloudMarketListing
import com.example.data.cloud.CloudMarketRating
import com.example.data.cloud.CloudMedicineReport
import com.example.data.cloud.CloudModerationReport
import com.example.data.cloud.CloudPollVote
import com.example.data.cloud.CloudPriceReport
import com.example.data.cloud.CloudPublicProfile
import com.example.data.cloud.CloudServiceHistory
import com.example.data.cloud.CloudStationReport
import com.example.data.cloud.CloudTechnicianAvailability
import com.example.data.cloud.CloudTrafficAlert
import com.example.data.cloud.CloudTransitReport
import com.example.data.cloud.ContributorRankEntry
import com.example.data.cloud.InAppAlertItem
import com.example.data.cloud.PrimogenitaExpansionRepository
import com.example.data.local.CommunityPostEntity
import com.example.data.local.SectorScheduleEntity
import com.example.data.local.CumanaTourData
import com.example.data.remote.BcvRateApi
import com.example.util.AlertNotificationHelper
import com.example.util.AudioGuideController
import com.example.util.AudioGuideLanguage
import com.example.util.ImageCompressionHelper
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ReportDialogTarget(
    val targetType: String,
    val targetId: String,
    val targetLabel: String
)

class ExpansionViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = PrimogenitaExpansionRepository(application)
    private val prefs = application.getSharedPreferences("primogenita_exp_prefs", Context.MODE_PRIVATE)
    val audioGuide = AudioGuideController(application)

    private val _toastEvents = MutableSharedFlow<String>()
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    // BCV Live Rates
    private val _bcvUsdRate = MutableStateFlow(prefs.getFloat("bcv_usd", 54.80f).toDouble())
    val bcvUsdRate: StateFlow<Double> = _bcvUsdRate.asStateFlow()

    private val _bcvEurRate = MutableStateFlow(prefs.getFloat("bcv_eur", 59.20f).toDouble())
    val bcvEurRate: StateFlow<Double> = _bcvEurRate.asStateFlow()

    private val _bcvUpdatedLabel = MutableStateFlow(prefs.getString("bcv_date", "Caché local") ?: "Caché local")
    val bcvUpdatedLabel: StateFlow<String> = _bcvUpdatedLabel.asStateFlow()

    private val _manualBcvEnabled = MutableStateFlow(prefs.getBoolean("bcv_manual", false))
    val manualBcvEnabled: StateFlow<Boolean> = _manualBcvEnabled.asStateFlow()

    private val _isRefreshingBcv = MutableStateFlow(false)
    val isRefreshingBcv: StateFlow<Boolean> = _isRefreshingBcv.asStateFlow()

    // Cloud Collections
    private val _priceReports = MutableStateFlow<List<CloudPriceReport>>(emptyList())
    val priceReports: StateFlow<List<CloudPriceReport>> = _priceReports.asStateFlow()

    private val _transitReports = MutableStateFlow<List<CloudTransitReport>>(emptyList())
    val transitReports: StateFlow<List<CloudTransitReport>> = _transitReports.asStateFlow()

    private val _stationReports = MutableStateFlow<List<CloudStationReport>>(emptyList())
    val stationReports: StateFlow<List<CloudStationReport>> = _stationReports.asStateFlow()

    private val _culturalEvents = MutableStateFlow<List<CloudCulturalEvent>>(emptyList())
    val culturalEvents: StateFlow<List<CloudCulturalEvent>> = _culturalEvents.asStateFlow()

    private val _businessPromotions = MutableStateFlow<List<CloudBusinessPromotion>>(emptyList())
    val businessPromotions: StateFlow<List<CloudBusinessPromotion>> = _businessPromotions.asStateFlow()

    private val _verifiedBusinessIds = MutableStateFlow<Set<String>>(emptySet())
    val verifiedBusinessIds: StateFlow<Set<String>> = _verifiedBusinessIds.asStateFlow()

    private val _chatThreads = MutableStateFlow<List<CloudChatThread>>(emptyList())
    val chatThreads: StateFlow<List<CloudChatThread>> = _chatThreads.asStateFlow()

    private val _activeChat = MutableStateFlow<CloudChatThread?>(null)
    val activeChat: StateFlow<CloudChatThread?> = _activeChat.asStateFlow()

    private val _activeMessages = MutableStateFlow<List<CloudChatMessage>>(emptyList())
    val activeMessages: StateFlow<List<CloudChatMessage>> = _activeMessages.asStateFlow()

    private val _moderationReports = MutableStateFlow<List<CloudModerationReport>>(emptyList())
    val moderationReports: StateFlow<List<CloudModerationReport>> = _moderationReports.asStateFlow()

    private val _visitedSpots = MutableStateFlow<Set<String>>(emptySet())
    val visitedSpots: StateFlow<Set<String>> = _visitedSpots.asStateFlow()

    private val _publicProfiles = MutableStateFlow<Map<String, CloudPublicProfile>>(emptyMap())
    val publicProfiles: StateFlow<Map<String, CloudPublicProfile>> = _publicProfiles.asStateFlow()

    private val _marketListings = MutableStateFlow<List<CloudMarketListing>>(emptyList())
    val marketListings: StateFlow<List<CloudMarketListing>> = _marketListings.asStateFlow()

    private val _communityComments = MutableStateFlow<List<CloudCommunityComment>>(emptyList())
    val communityComments: StateFlow<List<CloudCommunityComment>> = _communityComments.asStateFlow()

    private val _commentReactions = MutableStateFlow<List<CloudCommentReaction>>(emptyList())
    val commentReactions: StateFlow<List<CloudCommentReaction>> = _commentReactions.asStateFlow()

    private val _globalChatMessages = MutableStateFlow<List<CloudGlobalChatMessage>>(emptyList())
    val globalChatMessages: StateFlow<List<CloudGlobalChatMessage>> = _globalChatMessages.asStateFlow()

    private val _selectedPublicProfileUid = MutableStateFlow<String?>(null)
    val selectedPublicProfileUid: StateFlow<String?> = _selectedPublicProfileUid.asStateFlow()

    private val _activeCommentPost = MutableStateFlow<CommunityPostEntity?>(null)
    val activeCommentPost: StateFlow<CommunityPostEntity?> = _activeCommentPost.asStateFlow()

    private val _isUploadingAvatar = MutableStateFlow(false)
    val isUploadingAvatar: StateFlow<Boolean> = _isUploadingAvatar.asStateFlow()

    private val _isPublishingMarket = MutableStateFlow(false)
    val isPublishingMarket: StateFlow<Boolean> = _isPublishingMarket.asStateFlow()

    private val _marketFavoriteIds = MutableStateFlow<Set<String>>(emptySet())
    val marketFavoriteIds: StateFlow<Set<String>> = _marketFavoriteIds.asStateFlow()

    private val _marketRatings = MutableStateFlow<List<CloudMarketRating>>(emptyList())
    val marketRatings: StateFlow<List<CloudMarketRating>> = _marketRatings.asStateFlow()

    private val _serviceHistory = MutableStateFlow<List<CloudServiceHistory>>(emptyList())
    val serviceHistory: StateFlow<List<CloudServiceHistory>> = _serviceHistory.asStateFlow()

    private val _boatReports = MutableStateFlow<List<CloudBoatReport>>(emptyList())
    val boatReports: StateFlow<List<CloudBoatReport>> = _boatReports.asStateFlow()

    private val _technicianAvailability = MutableStateFlow<List<CloudTechnicianAvailability>>(emptyList())
    val technicianAvailability: StateFlow<List<CloudTechnicianAvailability>> = _technicianAvailability.asStateFlow()

    private val _unreadChatCount = MutableStateFlow(0)
    val unreadChatCount: StateFlow<Int> = _unreadChatCount.asStateFlow()

    private val _isSendingGlobal = MutableStateFlow(false)
    val isSendingGlobal: StateFlow<Boolean> = _isSendingGlobal.asStateFlow()

    private val _isSendingChatMedia = MutableStateFlow(false)
    val isSendingChatMedia: StateFlow<Boolean> = _isSendingChatMedia.asStateFlow()

    private val _lostAndFound = MutableStateFlow<List<CloudLostAndFound>>(emptyList())
    val lostAndFound: StateFlow<List<CloudLostAndFound>> = _lostAndFound.asStateFlow()

    private val _isPublishingLostFound = MutableStateFlow(false)
    val isPublishingLostFound: StateFlow<Boolean> = _isPublishingLostFound.asStateFlow()

    private val _trafficAlerts = MutableStateFlow<List<CloudTrafficAlert>>(emptyList())
    val trafficAlerts: StateFlow<List<CloudTrafficAlert>> = _trafficAlerts.asStateFlow()

    private val _communityPolls = MutableStateFlow<List<CloudCommunityPoll>>(emptyList())
    val communityPolls: StateFlow<List<CloudCommunityPoll>> = _communityPolls.asStateFlow()

    private val _pollVotes = MutableStateFlow<List<CloudPollVote>>(emptyList())
    val pollVotes: StateFlow<List<CloudPollVote>> = _pollVotes.asStateFlow()

    private val _medicineReports = MutableStateFlow<List<CloudMedicineReport>>(emptyList())
    val medicineReports: StateFlow<List<CloudMedicineReport>> = _medicineReports.asStateFlow()

    private val _beachReports = MutableStateFlow<List<CloudBeachReport>>(emptyList())
    val beachReports: StateFlow<List<CloudBeachReport>> = _beachReports.asStateFlow()

    private val _jobOffers = MutableStateFlow<List<CloudJobOffer>>(emptyList())
    val jobOffers: StateFlow<List<CloudJobOffer>> = _jobOffers.asStateFlow()

    private val _isPublishingJobOffer = MutableStateFlow(false)
    val isPublishingJobOffer: StateFlow<Boolean> = _isPublishingJobOffer.asStateFlow()

    // Alert Subscriptions & Feed
    private val _subscribedSectors = MutableStateFlow<List<String>>(listOf("Centro", "San Luis"))
    val subscribedSectors: StateFlow<List<String>> = _subscribedSectors.asStateFlow()

    private val _alertTopics = MutableStateFlow<List<String>>(listOf("AGUA", "LUZ", "GAS", "EMERGENCIA", "VIAL"))
    val alertTopics: StateFlow<List<String>> = _alertTopics.asStateFlow()

    private val _savedEventIds = MutableStateFlow<Set<String>>(emptySet())
    val savedEventIds: StateFlow<Set<String>> = _savedEventIds.asStateFlow()

    private val _alertFeed = MutableStateFlow<List<InAppAlertItem>>(emptyList())
    val alertFeed: StateFlow<List<InAppAlertItem>> = _alertFeed.asStateFlow()

    private val _unreadAlertCount = MutableStateFlow(0)
    val unreadAlertCount: StateFlow<Int> = _unreadAlertCount.asStateFlow()

    // Overlay Dialogs/Sheets
    private val _showAlertsSheet = MutableStateFlow(false)
    val showAlertsSheet: StateFlow<Boolean> = _showAlertsSheet.asStateFlow()

    private val _showInboxSheet = MutableStateFlow(false)
    val showInboxSheet: StateFlow<Boolean> = _showInboxSheet.asStateFlow()

    private val _showModerationSheet = MutableStateFlow(false)
    val showModerationSheet: StateFlow<Boolean> = _showModerationSheet.asStateFlow()

    private val _reportTarget = MutableStateFlow<ReportDialogTarget?>(null)
    val reportTarget: StateFlow<ReportDialogTarget?> = _reportTarget.asStateFlow()

    private val _activeTourStopIndex = MutableStateFlow(0)
    val activeTourStopIndex: StateFlow<Int> = _activeTourStopIndex.asStateFlow()

    private val _audioLanguage = MutableStateFlow(
        AudioGuideLanguage.entries.firstOrNull {
            it.code == prefs.getString("tour_lang", AudioGuideLanguage.ES.code)
        } ?: AudioGuideLanguage.ES
    )
    val audioLanguage: StateFlow<AudioGuideLanguage> = _audioLanguage.asStateFlow()

    val isModerator: Boolean
        get() = Firebase.auth.currentUser?.email.equals("jorgemiguelkhayami@gmail.com", ignoreCase = true)

    private var chatMessagesJob: Job? = null
    private var typingResetJob: Job? = null
    private var lastTypingSentMillis = 0L
    private var initialSectorsSeeded = false
    private val lastSectorSignature = mutableMapOf<String, String>()
    private var initialPostsSeeded = false
    private val seenPostIds = mutableSetOf<String>()
    private var initialChatsSeeded = false
    private val lastChatSignature = mutableMapOf<String, Long>()
    private var initialCommentsSeeded = false
    private val seenCommentIds = mutableSetOf<String>()
    private val myPostTitles = mutableMapOf<String, String>()
    private val myCommentSnippets = mutableMapOf<String, String>()
    private var initialCommentReactionsSeeded = false
    private val seenCommentReactionIds = mutableSetOf<String>()
    private var initialPostReactionsSeeded = false
    private val seenPostReactionIds = mutableSetOf<String>()
    private var initialTrafficSeeded = false
    private val seenTrafficIds = mutableSetOf<String>()
    private var initialGlobalSeeded = false
    private val seenGlobalIds = mutableSetOf<String>()
    private var initialEventsSeeded = false
    private val seenEventIds = mutableSetOf<String>()

    init {
        AlertNotificationHelper.ensureChannel(application)
        startCloudObservers()
        refreshBcvRates()
    }

    private fun startCloudObservers() {
        viewModelScope.launch { repo.observePriceReports().collect { _priceReports.value = it } }
        viewModelScope.launch { repo.observeTransitReports().collect { _transitReports.value = it } }
        viewModelScope.launch { repo.observeStationReports().collect { _stationReports.value = it } }
        viewModelScope.launch {
            repo.observeCulturalEvents().collect { events ->
                _culturalEvents.value = events
                processCivicScheduleNotifications(events)
            }
        }
        viewModelScope.launch { repo.observeBusinessPromotions().collect { _businessPromotions.value = it } }
        viewModelScope.launch { repo.observeVerifiedBusinessIds().collect { _verifiedBusinessIds.value = it } }
        viewModelScope.launch {
            repo.observeMyChats().collect { threads ->
                _chatThreads.value = threads
                recomputeUnreadChats(threads)
                processChatNotifications(threads)
                val currentActive = _activeChat.value
                if (currentActive != null) {
                    threads.firstOrNull { it.id == currentActive.id }?.let { updated ->
                        _activeChat.value = updated
                    }
                }
            }
        }
        viewModelScope.launch { repo.observeModerationReports().collect { _moderationReports.value = it } }
        viewModelScope.launch { repo.observeTourProgress().collect { _visitedSpots.value = it } }
        viewModelScope.launch { repo.observePublicProfiles().collect { _publicProfiles.value = it } }
        viewModelScope.launch { repo.observeMarketListings().collect { _marketListings.value = it } }
        viewModelScope.launch {
            repo.observeCommunityComments().collect { comments ->
                _communityComments.value = comments
                processCommentNotifications(comments)
            }
        }
        viewModelScope.launch {
            repo.observeCommentReactions().collect { reactions ->
                _commentReactions.value = reactions
                processCommentReactionsNotifications(reactions)
            }
        }
        viewModelScope.launch {
            repo.observeGlobalChat().collect { msgs ->
                _globalChatMessages.value = msgs
                processGlobalMentionNotifications(msgs)
            }
        }
        viewModelScope.launch { repo.observeMarketFavoriteIds().collect { _marketFavoriteIds.value = it } }
        viewModelScope.launch { repo.observeMarketRatings().collect { _marketRatings.value = it } }
        viewModelScope.launch { repo.observeServiceHistory().collect { _serviceHistory.value = it } }
        viewModelScope.launch { repo.observeBoatReports().collect { _boatReports.value = it } }
        viewModelScope.launch { repo.observeTechnicianAvailability().collect { _technicianAvailability.value = it } }
        viewModelScope.launch { repo.observeLostAndFound().collect { _lostAndFound.value = it } }
        viewModelScope.launch {
            repo.observeTrafficAlerts().collect { alerts ->
                _trafficAlerts.value = alerts
                processTrafficAlertNotifications(alerts)
            }
        }
        viewModelScope.launch { repo.observeCommunityPolls().collect { _communityPolls.value = it } }
        viewModelScope.launch { repo.observePollVotes().collect { _pollVotes.value = it } }
        viewModelScope.launch { repo.observeMedicineReports().collect { _medicineReports.value = it } }
        viewModelScope.launch { repo.observeBeachReports().collect { _beachReports.value = it } }
        viewModelScope.launch { repo.observeJobOffers().collect { _jobOffers.value = it } }
        viewModelScope.launch {
            repo.observeAlertPreferences().collect { (sectors, topics, savedEvents) ->
                if (sectors.isNotEmpty()) _subscribedSectors.value = sectors
                if (topics.isNotEmpty()) _alertTopics.value = topics
                _savedEventIds.value = savedEvents
            }
        }
    }

    private fun recomputeUnreadChats(threads: List<CloudChatThread>) {
        val myUid = Firebase.auth.currentUser?.uid ?: run {
            _unreadChatCount.value = 0
            return
        }
        _unreadChatCount.value = threads.count { t ->
            val updatedMs = t.updatedAt?.toDate()?.time ?: 0L
            val readMs = t.lastReadBy?.get(myUid)?.toDate()?.time ?: 0L
            t.lastSenderId.isNotBlank() && t.lastSenderId != myUid && updatedMs > readMs
        }
    }

    private fun processChatNotifications(threads: List<CloudChatThread>) {
        val myUid = Firebase.auth.currentUser?.uid ?: return
        if (!initialChatsSeeded) {
            threads.forEach { t ->
                lastChatSignature[t.id] = t.updatedAt?.toDate()?.time ?: 0L
            }
            initialChatsSeeded = true
            return
        }
        val activeId = if (_showInboxSheet.value) _activeChat.value?.id else null
        threads.forEach { t ->
            val ts = t.updatedAt?.toDate()?.time ?: 0L
            val prev = lastChatSignature[t.id] ?: 0L
            lastChatSignature[t.id] = ts
            if (ts > prev && t.lastSenderId != myUid && t.id != activeId) {
                val peerName = if (t.participants.firstOrNull() == myUid) t.ownerName else t.peerName
                pushLocalAlert(
                    sector = when (t.contextType) {
                        "MARKET" -> "Mercado"
                        "JOB_OFFER" -> "Empleos"
                        else -> "Chat"
                    },
                    topic = "CHAT",
                    title = "Nuevo mensaje · $peerName",
                    body = t.lastMessage.take(120)
                )
            }
        }
    }

    private fun processCommentNotifications(comments: List<CloudCommunityComment>) {
        val myUid = Firebase.auth.currentUser?.uid ?: return
        myCommentSnippets.clear()
        comments.filter { it.authorUid == myUid }.forEach { myCommentSnippets[it.id] = it.text }
        if (!initialCommentsSeeded) {
            seenCommentIds.addAll(comments.map { it.id })
            initialCommentsSeeded = true
            return
        }
        comments.forEach { c ->
            if (seenCommentIds.add(c.id) && c.authorUid != myUid) {
                val isReplyToMe = c.replyToAuthorUid == myUid ||
                    (c.replyToCommentId != null && c.replyToCommentId in myCommentSnippets)
                val postTitle = myPostTitles[c.postId]
                if (isReplyToMe) {
                    pushLocalAlert(
                        sector = "Comunidad",
                        topic = "RESPUESTA",
                        title = "${c.authorName} respondió tu comentario",
                        body = c.text.take(120)
                    )
                } else if (postTitle != null) {
                    pushLocalAlert(
                        sector = "Comunidad",
                        topic = "COMENTARIO",
                        title = "${c.authorName} comentó tu publicación",
                        body = "$postTitle: ${c.text.take(120)}"
                    )
                }
            }
        }
    }

    private fun processCommentReactionsNotifications(reactions: List<CloudCommentReaction>) {
        val myUid = Firebase.auth.currentUser?.uid ?: return
        if (!initialCommentReactionsSeeded) {
            seenCommentReactionIds.addAll(reactions.map { it.id })
            initialCommentReactionsSeeded = true
            return
        }
        reactions.forEach { r ->
            if (seenCommentReactionIds.add(r.id) && r.authorId != myUid) {
                val snippet = myCommentSnippets[r.commentId]
                if (snippet != null) {
                    val actorName = _publicProfiles.value[r.authorId]?.displayName?.ifBlank { null } ?: "Alguien"
                    pushLocalAlert(
                        sector = "Comunidad",
                        topic = "LIKE",
                        title = "A $actorName le gustó tu comentario",
                        body = "\"${snippet.take(100)}\""
                    )
                }
            }
        }
    }

    fun processPostReactionsUpdate(reactions: List<CloudCommunityReaction>) {
        val myUid = Firebase.auth.currentUser?.uid ?: return
        if (!initialPostReactionsSeeded) {
            seenPostReactionIds.addAll(reactions.map { it.id })
            initialPostReactionsSeeded = true
            return
        }
        reactions.forEach { r ->
            if (seenPostReactionIds.add(r.id) && r.authorId != myUid) {
                val postTitle = myPostTitles[r.postId]
                if (postTitle != null) {
                    val actorName = _publicProfiles.value[r.authorId]?.displayName?.ifBlank { null } ?: "Alguien"
                    pushLocalAlert(
                        sector = "Comunidad",
                        topic = "LIKE",
                        title = "A $actorName le gustó tu publicación",
                        body = postTitle.take(100)
                    )
                }
            }
        }
    }

    private fun myFirstMentionToken(): String? {
        val raw = myPublicProfile()?.displayName?.ifBlank { null }
            ?: Firebase.auth.currentUser?.displayName?.ifBlank { null }
            ?: return null
        return raw.trim().split(" ").firstOrNull()?.lowercase()?.takeIf { it.length >= 2 }
    }

    private fun processGlobalMentionNotifications(messages: List<CloudGlobalChatMessage>) {
        val myUid = Firebase.auth.currentUser?.uid ?: return
        if (!initialGlobalSeeded) {
            seenGlobalIds.addAll(messages.map { it.id })
            initialGlobalSeeded = true
            return
        }
        val token = myFirstMentionToken() ?: return
        messages.forEach { m ->
            if (seenGlobalIds.add(m.id) && m.authorUid != myUid) {
                val mentioned = m.mentions.orEmpty().any { it.lowercase() == token } ||
                    m.text.lowercase().contains("@$token")
                if (mentioned) {
                    pushLocalAlert(
                        sector = "Chat global",
                        topic = "MENCION",
                        title = "${m.authorName} te mencionó en el chat",
                        body = m.text.take(120)
                    )
                }
            }
        }
    }

    private fun processTrafficAlertNotifications(alerts: List<CloudTrafficAlert>) {
        val myUid = Firebase.auth.currentUser?.uid ?: return
        if (!initialTrafficSeeded) {
            seenTrafficIds.addAll(alerts.map { it.id })
            initialTrafficSeeded = true
            return
        }
        val followed = _subscribedSectors.value.map { it.lowercase() }.toSet()
        alerts.forEach { a ->
            if (seenTrafficIds.add(a.id) && a.authorUid != myUid) {
                if (followed.isEmpty() || a.sector.lowercase() in followed || a.severity == "ALTA") {
                    pushLocalAlert(
                        sector = a.sector,
                        topic = "VIAL",
                        title = "${trafficTypeLabel(a.alertType)} · ${a.sector}",
                        body = a.description.take(120)
                    )
                }
            }
        }
    }

    private fun trafficTypeLabel(code: String): String = when (code) {
        "LLUVIA" -> "Lluvia / inundación"
        "MAREA_ALTA" -> "Marea alta"
        "CHOQUE" -> "Choque"
        "CIERRE_VIA" -> "Vía cerrada"
        else -> "Tráfico pesado"
    }

    private fun emitToast(msg: String) {
        viewModelScope.launch { _toastEvents.emit(msg) }
    }

    // --- Real-time Diffing for Sector Notifications ---

    fun processSectorSchedulesUpdate(schedules: List<SectorScheduleEntity>) {
        if (!initialSectorsSeeded) {
            schedules.forEach { s ->
                lastSectorSignature[s.sectorId] = "${s.waterStatus}|${s.powerStatus}|${s.gasNote}"
            }
            initialSectorsSeeded = true
            return
        }
        val followed = _subscribedSectors.value.map { it.lowercase() }.toSet()
        val topics = _alertTopics.value.toSet()

        schedules.forEach { s ->
            val sig = "${s.waterStatus}|${s.powerStatus}|${s.gasNote}"
            val prev = lastSectorSignature[s.sectorId]
            lastSectorSignature[s.sectorId] = sig
            if (prev != null && prev != sig && (followed.isEmpty() || s.sectorName.lowercase() in followed)) {
                val (prevW, prevP, prevG) = prev.split("|").let {
                    Triple(it.getOrNull(0).orEmpty(), it.getOrNull(1).orEmpty(), it.getOrNull(2).orEmpty())
                }
                val changeTopic = when {
                    s.waterStatus != prevW && "AGUA" in topics -> "AGUA"
                    s.powerStatus != prevP && "LUZ" in topics -> "LUZ"
                    s.gasNote != prevG && "GAS" in topics -> "GAS"
                    else -> null
                }
                if (changeTopic != null) {
                    val title = "Alerta $changeTopic · ${s.sectorName}"
                    val body = when (changeTopic) {
                        "AGUA" -> "Agua: ${s.waterStatus} · ${s.waterNote.ifBlank { "Actualizado por ${s.reporterName}" }}"
                        "LUZ" -> "Luz: ${s.powerStatus} · ${s.powerNote.ifBlank { "Actualizado por ${s.reporterName}" }}"
                        else -> "Gas: ${s.gasNote}"
                    }
                    pushLocalAlert(s.sectorName, changeTopic, title, body)
                }
            }
        }
    }

    fun processCommunityPostsUpdate(posts: List<CommunityPostEntity>) {
        val myUid = Firebase.auth.currentUser?.uid
        if (myUid != null) {
            myPostTitles.clear()
            posts.filter { it.authorId == myUid }.forEach { myPostTitles[it.id] = it.title }
        }
        if (!initialPostsSeeded) {
            seenPostIds.addAll(posts.map { it.id })
            initialPostsSeeded = true
            return
        }
        val followed = _subscribedSectors.value.map { it.lowercase() }.toSet()
        val topics = _alertTopics.value.toSet()

        posts.forEach { p ->
            if (seenPostIds.add(p.id) && p.authorId != myUid) {
                val isReport = p.postType == "REPORTE"
                if (isReport && ("EMERGENCIA" in topics || "VIAL" in topics) &&
                    (followed.isEmpty() || p.sector.lowercase() in followed)
                ) {
                    pushLocalAlert(
                        sector = p.sector,
                        topic = "VIAL",
                        title = "Reporte en ${p.sector}: ${p.title}",
                        body = p.body
                    )
                }
            }
        }
    }

    private fun pushLocalAlert(sector: String, topic: String, title: String, body: String) {
        val item = InAppAlertItem(
            id = "al_${System.currentTimeMillis()}_${title.hashCode()}",
            sector = sector,
            topic = topic,
            title = title,
            body = body,
            timestampMillis = System.currentTimeMillis()
        )
        _alertFeed.value = listOf(item) + _alertFeed.value.take(40)
        _unreadAlertCount.value += 1
        AlertNotificationHelper.showSectorAlert(
            context = getApplication(),
            notificationId = AlertNotificationHelper.nextNotificationId(),
            title = title,
            body = body
        )
    }

    fun setShowAlertsSheet(show: Boolean) {
        _showAlertsSheet.value = show
        if (show) _unreadAlertCount.value = 0
    }

    fun saveAlertSubscriptions(sectors: List<String>, topics: List<String>) {
        _subscribedSectors.value = sectors
        _alertTopics.value = topics
        viewModelScope.launch {
            repo.saveAlertPreferences(sectors, topics)
                .onSuccess { emitToast("Alertas por sector guardadas") }
                .onFailure { emitToast("No se pudieron guardar las alertas") }
        }
    }

    // --- BCV Rates ---

    fun refreshBcvRates(forceOverrideOff: Boolean = false) {
        if (forceOverrideOff) {
            _manualBcvEnabled.value = false
            prefs.edit().putBoolean("bcv_manual", false).apply()
        }
        viewModelScope.launch {
            _isRefreshingBcv.value = true
            BcvRateApi.fetchOfficialRates()
                .onSuccess { snap ->
                    if (!_manualBcvEnabled.value || forceOverrideOff) {
                        _bcvUsdRate.value = snap.usdRate
                        _bcvEurRate.value = snap.eurRate
                        val shortDate = snap.updatedIso.take(10).ifBlank { "Hoy" }
                        _bcvUpdatedLabel.value = "BCV oficial ($shortDate)"
                        prefs.edit()
                            .putFloat("bcv_usd", snap.usdRate.toFloat())
                            .putFloat("bcv_eur", snap.eurRate.toFloat())
                            .putString("bcv_date", _bcvUpdatedLabel.value)
                            .apply()
                    }
                    if (forceOverrideOff) emitToast("Tasa BCV actualizada en vivo")
                }
                .onFailure {
                    if (forceOverrideOff) emitToast("Sin conexión a BCV. Usando tasa guardada.")
                }
            _isRefreshingBcv.value = false
        }
    }

    fun setManualBcvRates(usd: Double, eur: Double) {
        val safeUsd = usd.coerceAtLeast(0.01)
        val safeEur = eur.coerceAtLeast(0.01)
        _manualBcvEnabled.value = true
        _bcvUsdRate.value = safeUsd
        _bcvEurRate.value = safeEur
        _bcvUpdatedLabel.value = "Edición manual"
        prefs.edit()
            .putBoolean("bcv_manual", true)
            .putFloat("bcv_usd", safeUsd.toFloat())
            .putFloat("bcv_eur", safeEur.toFloat())
            .putString("bcv_date", "Edición manual")
            .apply()
        emitToast("Tasa manual aplicada")
    }

    // --- Prices ---

    fun publishPrice(
        category: String,
        product: String,
        store: String,
        sector: String,
        usd: Double,
        note: String
    ) {
        val bs = usd * _bcvUsdRate.value
        viewModelScope.launch {
            repo.publishPriceReport(category, product, store, sector, usd, bs, note)
                .onSuccess { emitToast("Precio compartido en el comparador") }
                .onFailure { emitToast(it.localizedMessage ?: "No se pudo publicar el precio") }
        }
    }

    fun deletePrice(id: String) {
        viewModelScope.launch {
            repo.deletePriceReport(id)
                .onSuccess { emitToast("Precio eliminado") }
                .onFailure { emitToast("No se pudo eliminar") }
        }
    }

    // --- Transit & Stations ---

    fun publishTransitReport(
        routeName: String,
        routeType: String,
        reportType: String,
        fareBs: Double,
        note: String
    ) {
        viewModelScope.launch {
            repo.publishTransitReport(routeName, routeType, reportType, fareBs, note)
                .onSuccess { emitToast("Reporte de transporte publicado") }
                .onFailure { emitToast(it.localizedMessage ?: "Error al reportar transporte") }
        }
    }

    fun updateStationStatus(
        stationId: String,
        stationName: String,
        stationType: String,
        sector: String,
        lat: Double,
        lng: Double,
        status: String,
        note: String
    ) {
        viewModelScope.launch {
            repo.upsertStationReport(stationId, stationName, stationType, sector, lat, lng, status, note)
                .onSuccess { emitToast("Estado de $stationName actualizado en vivo") }
                .onFailure { emitToast(it.localizedMessage ?: "Error al actualizar estación") }
        }
    }

    // --- Cultural & Sports Events ---

    fun publishCulturalEvent(
        category: String,
        title: String,
        venue: String,
        sector: String,
        dateText: String,
        eventMillis: Long,
        description: String
    ) {
        viewModelScope.launch {
            repo.publishCulturalEvent(category, title, venue, sector, dateText, eventMillis, description)
                .onSuccess { emitToast("Evento agregado a la agenda") }
                .onFailure { emitToast(it.localizedMessage ?: "Error al crear evento") }
        }
    }

    fun deleteCulturalEvent(eventId: String) {
        viewModelScope.launch {
            repo.deleteCulturalEvent(eventId)
                .onSuccess { emitToast("Evento eliminado") }
                .onFailure { emitToast("No se pudo eliminar el evento") }
        }
    }

    fun toggleEventReminder(eventId: String) {
        viewModelScope.launch {
            repo.toggleSavedEventId(eventId, _savedEventIds.value)
                .onSuccess { _savedEventIds.value = it }
                .onFailure { emitToast("No se pudo actualizar el recordatorio") }
        }
    }

    // --- Business Promos with Photo ---

    fun publishBusinessPromo(
        businessId: String,
        title: String,
        description: String,
        priceRef: String,
        photoUri: Uri?
    ) {
        viewModelScope.launch {
            val dataUrl = if (photoUri != null) {
                ImageCompressionHelper.compressUriToDataUrl(getApplication(), photoUri).getOrElse {
                    emitToast(it.localizedMessage ?: "No se pudo procesar la foto")
                    return@launch
                }
            } else {
                null
            }
            repo.publishBusinessPromo(businessId, title, description, priceRef, dataUrl)
                .onSuccess { emitToast("Promoción publicada en la ficha") }
                .onFailure { emitToast(it.localizedMessage ?: "No se pudo publicar la promo") }
        }
    }

    fun deleteBusinessPromo(promoId: String) {
        viewModelScope.launch {
            repo.deleteBusinessPromo(promoId)
                .onSuccess { emitToast("Promoción eliminada") }
                .onFailure { emitToast("No se pudo eliminar") }
        }
    }

    // --- Private Direct Chat & Classified Offers ---

    fun setShowInboxSheet(show: Boolean) {
        _showInboxSheet.value = show
    }

    fun openChatThread(thread: CloudChatThread?) {
        val prevThread = _activeChat.value
        if (prevThread != null && prevThread.id != thread?.id) {
            viewModelScope.launch { repo.setChatTyping(prevThread.id, false) }
        }
        _activeChat.value = thread
        chatMessagesJob?.cancel()
        _activeMessages.value = emptyList()
        if (thread != null) {
            _showInboxSheet.value = true
            viewModelScope.launch { repo.markChatRead(thread.id) }
            chatMessagesJob = viewModelScope.launch {
                repo.observeChatMessages(thread.id).collect { msgs ->
                    _activeMessages.value = msgs
                    val myUid = Firebase.auth.currentUser?.uid
                    if (_showInboxSheet.value && msgs.lastOrNull()?.senderId != myUid) {
                        repo.markChatRead(thread.id)
                    }
                }
            }
        }
    }

    fun onChatTypingChanged(text: String) {
        val thread = _activeChat.value ?: return
        val now = System.currentTimeMillis()
        typingResetJob?.cancel()
        if (text.isBlank()) {
            viewModelScope.launch { repo.setChatTyping(thread.id, false) }
            return
        }
        if (now - lastTypingSentMillis > 2500L) {
            lastTypingSentMillis = now
            viewModelScope.launch { repo.setChatTyping(thread.id, true) }
        }
        typingResetJob = viewModelScope.launch {
            delay(4000L)
            repo.setChatTyping(thread.id, false)
        }
    }

    fun startChatWithOffer(
        peerUserId: String,
        peerName: String,
        contextType: String,
        contextId: String,
        contextTitle: String,
        initialMessage: String,
        offerAmount: String? = null
    ) {
        viewModelScope.launch {
            repo.openOrCreateChat(peerUserId, peerName, contextType, contextId, contextTitle, initialMessage, offerAmount)
                .onSuccess { thread ->
                    openChatThread(thread)
                }
                .onFailure { emitToast(it.localizedMessage ?: "No se pudo abrir el chat") }
        }
    }

    fun sendMessage(
        text: String,
        offerAmount: String? = null,
        photoUri: Uri? = null,
        audioDataUrl: String? = null,
        audioDurationSec: Int? = null,
        pinLat: Double? = null,
        pinLng: Double? = null,
        pinLabel: String? = null
    ) {
        val thread = _activeChat.value ?: return
        typingResetJob?.cancel()
        lastTypingSentMillis = 0L
        viewModelScope.launch {
            if (photoUri != null || !audioDataUrl.isNullOrBlank()) {
                _isSendingChatMedia.value = true
            }
            try {
                val photoDataUrl = if (photoUri != null) {
                    ImageCompressionHelper.compressUriToDataUrl(getApplication(), photoUri).getOrElse {
                        emitToast(it.localizedMessage ?: "No se pudo procesar la foto")
                        return@launch
                    }
                } else null
                repo.sendChatMessage(
                    chatId = thread.id,
                    text = text,
                    offerAmount = offerAmount,
                    photoDataUrl = photoDataUrl,
                    audioDataUrl = audioDataUrl,
                    audioDurationSec = audioDurationSec,
                    pinLat = pinLat,
                    pinLng = pinLng,
                    pinLabel = pinLabel
                )
                    .onFailure { emitToast(it.localizedMessage ?: "No se pudo enviar el mensaje") }
            } finally {
                _isSendingChatMedia.value = false
            }
        }
    }

    fun toggleChatArchived(chatId: String, archive: Boolean) {
        viewModelScope.launch {
            repo.setChatArchived(chatId, archive)
                .onSuccess {
                    if (archive && _activeChat.value?.id == chatId) {
                        _activeChat.value = null
                    }
                    emitToast(if (archive) "Chat archivado" else "Chat restaurado")
                }
                .onFailure { emitToast("No se pudo actualizar el chat") }
        }
    }

    // --- Moderation & Verified Badges ---

    fun openReportDialog(targetType: String, targetId: String, targetLabel: String) {
        _reportTarget.value = ReportDialogTarget(targetType, targetId, targetLabel)
    }

    fun dismissReportDialog() {
        _reportTarget.value = null
    }

    fun submitReport(reason: String, details: String) {
        val target = _reportTarget.value ?: return
        viewModelScope.launch {
            repo.submitModerationReport(target.targetType, target.targetId, target.targetLabel, reason, details)
                .onSuccess {
                    _reportTarget.value = null
                    emitToast("Reporte enviado. Gracias por ayudar a Cumaná.")
                }
                .onFailure { emitToast(it.localizedMessage ?: "Error al enviar reporte") }
        }
    }

    fun setShowModerationSheet(show: Boolean) {
        _showModerationSheet.value = show
    }

    fun resolveReport(reportId: String, status: String, note: String) {
        viewModelScope.launch {
            repo.resolveModerationReport(reportId, status, note)
                .onSuccess { emitToast("Reporte actualizado") }
                .onFailure { emitToast(it.localizedMessage ?: "Sin permisos de moderador") }
        }
    }

    fun toggleBusinessVerified(businessId: String, verified: Boolean) {
        viewModelScope.launch {
            repo.setBusinessVerified(businessId, verified)
                .onSuccess {
                    emitToast(if (verified) "Insignia verificada asignada" else "Verificación removida")
                }
                .onFailure { emitToast(it.localizedMessage ?: "Sin permisos de moderador") }
        }
    }

    // --- Tour Checklist & Audio Guide ---

    fun setActiveTourStop(index: Int) {
        _activeTourStopIndex.value = index.coerceIn(0, CumanaTourData.HISTORIC_STOPS.lastIndex)
    }

    fun setAudioLanguage(language: AudioGuideLanguage) {
        _audioLanguage.value = language
        prefs.edit().putString("tour_lang", language.code).apply()
        audioGuide.setLanguage(language)
    }

    fun speakTourStop(index: Int = _activeTourStopIndex.value) {
        val stops = CumanaTourData.HISTORIC_STOPS
        val safe = index.coerceIn(0, stops.lastIndex)
        _activeTourStopIndex.value = safe
        val stop = stops[safe]
        val lang = _audioLanguage.value
        audioGuide.speak(stop.id, stop.titleFor(lang), stop.scriptFor(lang), lang)
    }

    fun toggleSpotVisited(spotId: String) {
        val next = spotId !in _visitedSpots.value
        viewModelScope.launch {
            repo.setTourSpotVisited(spotId, next)
                .onSuccess {
                    if (next) emitToast("¡Lugar marcado como visitado!")
                }
                .onFailure { emitToast("No se pudo guardar el progreso") }
        }
    }

    fun contributorScore(uid: String?): Int {
        if (uid.isNullOrBlank()) return 0
        return _medicineReports.value.count { it.authorUid == uid } * 3 +
            _trafficAlerts.value.count { it.authorUid == uid } * 3 +
            _lostAndFound.value.count { it.authorUid == uid } * 3 +
            _priceReports.value.count { it.authorId == uid } * 2 +
            _transitReports.value.count { it.authorId == uid } * 2 +
            _stationReports.value.count { it.reporterId == uid } * 2 +
            _boatReports.value.count { it.authorUid == uid } * 2 +
            _beachReports.value.count { it.authorUid == uid } * 2 +
            _culturalEvents.value.count { it.authorId == uid } * 2 +
            _communityPolls.value.count { it.authorUid == uid } * 2 +
            _businessPromotions.value.count { it.ownerId == uid } +
            _marketListings.value.count { it.authorUid == uid } +
            _communityComments.value.count { it.authorUid == uid }
    }

    fun levelForScore(score: Int): String = when {
        score >= 30 -> "Héroe de Cumaná"
        score >= 15 -> "Guía local"
        score >= 5 -> "Colaborador"
        else -> "Nuevo vecino"
    }

    fun buildContributorRanking(): List<ContributorRankEntry> {
        val profiles = _publicProfiles.value
        val scores = mutableMapOf<String, Int>()
        val names = mutableMapOf<String, String>()
        val counts = mutableMapOf<String, MutableMap<String, Int>>()

        fun add(uid: String, fallbackName: String, pts: Int, bucket: String) {
            if (uid.isBlank()) return
            scores[uid] = (scores[uid] ?: 0) + pts
            if (names[uid].isNullOrBlank() && fallbackName.isNotBlank()) names[uid] = fallbackName
            val map = counts.getOrPut(uid) { mutableMapOf() }
            map[bucket] = (map[bucket] ?: 0) + 1
        }

        _medicineReports.value.forEach { add(it.authorUid, it.authorName, 3, "meds") }
        _trafficAlerts.value.forEach { add(it.authorUid, it.authorName, 3, "vial") }
        _lostAndFound.value.forEach { add(it.authorUid, it.authorName, 3, "ayuda") }
        _priceReports.value.forEach { add(it.authorId, it.authorName, 2, "precios") }
        _transitReports.value.forEach { add(it.authorId, it.authorName, 2, "rutas") }
        _stationReports.value.forEach { add(it.reporterId, it.reporterName, 2, "gas") }
        _boatReports.value.forEach { add(it.authorUid, it.authorName, 2, "playas") }
        _beachReports.value.forEach { add(it.authorUid, it.authorName, 2, "playas") }
        _culturalEvents.value.forEach { add(it.authorId, it.authorName, 2, "agenda") }
        _communityPolls.value.forEach { add(it.authorUid, it.authorName, 2, "encuestas") }
        _businessPromotions.value.forEach { add(it.ownerId, it.ownerName, 1, "otros") }
        _marketListings.value.forEach { add(it.authorUid, it.authorName, 1, "mercado") }
        _communityComments.value.forEach { add(it.authorUid, it.authorName, 1, "coment.") }

        return scores.entries
            .sortedByDescending { it.value }
            .take(25)
            .map { (uid, score) ->
                val prof = profiles[uid]
                val name = prof?.displayName?.ifBlank { null } ?: names[uid]?.ifBlank { null } ?: "Vecino"
                val breakdownMap = counts[uid].orEmpty()
                val breakdownText = breakdownMap.entries
                    .sortedByDescending { it.value }
                    .take(3)
                    .joinToString(" · ") { "${it.value} ${it.key}" }
                ContributorRankEntry(
                    uid = uid,
                    displayName = name,
                    photoDataUrl = prof?.photoDataUrl,
                    badge = prof?.badge.orEmpty().ifBlank { levelForScore(score) },
                    score = score,
                    levelTitle = levelForScore(score),
                    breakdown = breakdownText
                )
            }
    }

    // --- Public Profiles & Avatar ---

    fun myPublicProfile(): CloudPublicProfile? {
        val uid = Firebase.auth.currentUser?.uid ?: return null
        return _publicProfiles.value[uid]
    }

    fun myAvatarDataUrl(): String? = myPublicProfile()?.photoDataUrl

    fun openPublicProfile(uid: String?) {
        _selectedPublicProfileUid.value = uid?.takeIf { it.isNotBlank() }
    }

    fun syncPublicProfile(displayName: String, occupation: String, bio: String) {
        viewModelScope.launch {
            repo.upsertMyPublicProfile(displayName, occupation, bio, myAvatarDataUrl())
        }
    }

    fun updateMyAvatar(uri: Uri) {
        viewModelScope.launch {
            _isUploadingAvatar.value = true
            try {
                val dataUrl = ImageCompressionHelper.compressAvatarToDataUrl(getApplication(), uri).getOrElse {
                    emitToast(it.localizedMessage ?: "No se pudo procesar la foto")
                    return@launch
                }
                repo.updateMyAvatar(dataUrl)
                    .onSuccess { emitToast("Foto de perfil actualizada") }
                    .onFailure { emitToast(it.localizedMessage ?: "No se pudo guardar la foto") }
            } finally {
                _isUploadingAvatar.value = false
            }
        }
    }

    fun setUserBadge(targetUid: String, badge: String) {
        viewModelScope.launch {
            repo.setPublicProfileBadge(targetUid, badge)
                .onSuccess { emitToast("Insignia actualizada") }
                .onFailure { emitToast(it.localizedMessage ?: "Sin permisos de moderador") }
        }
    }

    // --- Mercado ---

    fun publishMarketListing(
        type: String,
        title: String,
        description: String,
        priceUsd: Double,
        zone: String,
        whatsapp: String?,
        photoUri: Uri?,
        acceptsSwap: Boolean = false,
        extraPhotoUris: List<Uri> = emptyList()
    ) {
        val user = Firebase.auth.currentUser
        if (user == null) {
            emitToast("Inicia sesión con Google")
            return
        }
        val cleanTitle = title.trim()
        val cleanDesc = description.trim()
        if (cleanTitle.length < 2 || cleanDesc.length < 2) {
            emitToast("Completa título y descripción")
            return
        }
        val authorName = myPublicProfile()?.displayName?.ifBlank { null }
            ?: user.displayName?.ifBlank { null }
            ?: "Vecino"
        viewModelScope.launch {
            _isPublishingMarket.value = true
            val allUris = (listOfNotNull(photoUri) + extraPhotoUris).distinct().take(4)
            val compressedPhotos = mutableListOf<String>()
            for (uri in allUris) {
                val dataUrl = ImageCompressionHelper.compressUriToDataUrl(getApplication(), uri).getOrElse {
                    _isPublishingMarket.value = false
                    emitToast(it.localizedMessage ?: "No se pudo procesar una foto")
                    return@launch
                }
                compressedPhotos.add(dataUrl)
            }
            repo.publishMarketListing(
                authorName = authorName,
                authorPhotoDataUrl = myAvatarDataUrl(),
                type = type,
                title = cleanTitle,
                description = cleanDesc,
                priceUsd = priceUsd,
                zone = zone,
                whatsapp = whatsapp,
                photoDataUrl = compressedPhotos.firstOrNull(),
                acceptsSwap = acceptsSwap,
                photoDataUrls = compressedPhotos
            ).onSuccess {
                emitToast("Publicado en Mercado")
            }.onFailure {
                emitToast(it.localizedMessage ?: "No se pudo publicar")
            }
            _isPublishingMarket.value = false
        }
    }

    fun toggleMarketStatus(listing: CloudMarketListing) {
        val next = if (listing.status == "SOLD") "ACTIVE" else "SOLD"
        viewModelScope.launch {
            repo.updateMarketListingStatus(listing.id, next)
                .onSuccess {
                    if (next == "SOLD" && com.example.util.AppPreferences.autoArchiveSoldChats.value) {
                        chatThreads.value
                            .filter { it.contextType == "MARKET" && it.contextId == listing.id }
                            .forEach { thread -> repo.setChatArchived(thread.id, true) }
                    }
                    emitToast(if (next == "SOLD") "Marcado como vendido" else "Reactivado")
                }
                .onFailure { emitToast("No se pudo actualizar") }
        }
    }

    fun deleteMarketListing(listingId: String) {
        viewModelScope.launch {
            repo.deleteMarketListing(listingId)
                .onSuccess { emitToast("Publicación eliminada") }
                .onFailure { emitToast("No se pudo eliminar") }
        }
    }

    // --- Community Comments ---

    fun openCommentsForPost(post: CommunityPostEntity?) {
        _activeCommentPost.value = post
    }

    fun publishCommunityComment(
        postId: String,
        text: String,
        replyTo: CloudCommunityComment? = null
    ) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val user = Firebase.auth.currentUser
        if (user == null) {
            emitToast("Inicia sesión con Google")
            return
        }
        val authorName = myPublicProfile()?.displayName?.ifBlank { null }
            ?: user.displayName?.ifBlank { null }
            ?: "Vecino"
        viewModelScope.launch {
            repo.publishCommunityComment(postId, authorName, myAvatarDataUrl(), clean, replyTo)
                .onFailure { emitToast(it.localizedMessage ?: "No se pudo comentar") }
        }
    }

    fun toggleCommentLike(comment: CloudCommunityComment) {
        val myUid = Firebase.auth.currentUser?.uid ?: run {
            emitToast("Inicia sesión con Google")
            return
        }
        val currentlyLiked = _commentReactions.value.any { it.commentId == comment.id && it.authorId == myUid }
        viewModelScope.launch {
            repo.toggleCommentReaction(comment.id, comment.postId, currentlyLiked)
                .onFailure { emitToast(it.localizedMessage ?: "No se pudo actualizar el like") }
        }
    }

    fun deleteCommunityComment(commentId: String) {
        viewModelScope.launch {
            repo.deleteCommunityComment(commentId)
                .onFailure { emitToast("No se pudo eliminar el comentario") }
        }
    }

    // --- Global Chat ---

    fun sendGlobalMessage(
        text: String,
        replyTo: CloudGlobalChatMessage? = null,
        photoUri: Uri? = null,
        sector: String? = null
    ) {
        val clean = text.trim()
        if (clean.isEmpty() && photoUri == null) return
        val user = Firebase.auth.currentUser
        if (user == null) {
            emitToast("Inicia sesión con Google")
            return
        }
        val myProf = myPublicProfile()
        val authorName = myProf?.displayName?.ifBlank { null }
            ?: user.displayName?.ifBlank { null }
            ?: "Vecino"
        val badge = myProf?.badge?.takeIf { it.isNotBlank() }
            ?: levelForScore(contributorScore(user.uid)).takeIf { contributorScore(user.uid) >= 5 }
        val mentions = Regex("@([\\p{L}0-9_]+)").findAll(clean).map { it.groupValues[1] }.toList()
        viewModelScope.launch {
            _isSendingGlobal.value = true
            val photoDataUrl = if (photoUri != null) {
                ImageCompressionHelper.compressUriToDataUrl(getApplication(), photoUri).getOrElse {
                    _isSendingGlobal.value = false
                    emitToast(it.localizedMessage ?: "No se pudo procesar la foto")
                    return@launch
                }
            } else null
            repo.sendGlobalChatMessage(
                authorName = authorName,
                authorPhotoDataUrl = myAvatarDataUrl(),
                authorBadge = badge,
                text = clean,
                replyToId = replyTo?.id,
                replyToAuthor = replyTo?.authorName,
                replyToText = replyTo?.text?.take(120),
                mentions = mentions,
                sector = sector,
                photoDataUrl = photoDataUrl
            ).onFailure { emitToast(it.localizedMessage ?: "No se pudo enviar") }
            _isSendingGlobal.value = false
        }
    }

    fun toggleGlobalReaction(msg: CloudGlobalChatMessage, emoji: String) {
        viewModelScope.launch {
            repo.toggleGlobalChatReaction(msg.id, emoji, msg.reactions.orEmpty())
                .onFailure { emitToast("No se pudo reaccionar") }
        }
    }

    fun toggleGlobalPin(msg: CloudGlobalChatMessage) {
        viewModelScope.launch {
            repo.setGlobalChatPinned(msg.id, !msg.pinned)
                .onSuccess { emitToast(if (!msg.pinned) "Aviso fijado" else "Aviso desfijado") }
                .onFailure { emitToast("Solo el moderador puede fijar avisos") }
        }
    }

    fun deleteGlobalMessage(messageId: String) {
        viewModelScope.launch {
            repo.deleteGlobalChatMessage(messageId)
                .onFailure { emitToast("No se pudo eliminar") }
        }
    }

    // --- Market Favorites & Ratings ---

    fun toggleMarketFavorite(listingId: String) {
        val currentlyFav = listingId in _marketFavoriteIds.value
        viewModelScope.launch {
            repo.toggleMarketFavorite(listingId, currentlyFav)
                .onFailure { emitToast("No se pudo guardar favorito") }
        }
    }

    fun ratingSummaryFor(uid: String?): Pair<Float, Int> {
        if (uid.isNullOrBlank()) return 0f to 0
        val list = _marketRatings.value.filter { it.targetUid == uid }
        if (list.isEmpty()) return 0f to 0
        return (list.sumOf { it.rating }.toFloat() / list.size) to list.size
    }

    fun marketChatForListing(listingId: String): CloudChatThread? {
        val myUid = Firebase.auth.currentUser?.uid ?: return null
        return _chatThreads.value.firstOrNull {
            it.contextType == "MARKET" && it.contextId == listingId && myUid in it.participants
        }
    }

    fun submitMarketRating(chat: CloudChatThread, rating: Int, comment: String) {
        val myUid = Firebase.auth.currentUser?.uid ?: return
        val targetUid = chat.participants.firstOrNull { it != myUid } ?: return
        val raterName = myPublicProfile()?.displayName?.ifBlank { null }
            ?: Firebase.auth.currentUser?.displayName?.ifBlank { null }
            ?: "Vecino"
        viewModelScope.launch {
            repo.submitMarketRating(
                chatId = chat.id,
                listingId = chat.contextId,
                targetUid = targetUid,
                raterName = raterName,
                rating = rating,
                comment = comment
            ).onSuccess { emitToast("¡Calificación publicada!") }
                .onFailure { emitToast(it.localizedMessage ?: "No se pudo calificar") }
        }
    }

    // --- Service History (7-day chart & heatmap) ---

    fun recordServiceHistory(
        sectorId: String,
        sectorName: String,
        waterStatus: String,
        waterNote: String,
        powerStatus: String,
        powerNote: String,
        gasNote: String
    ) {
        viewModelScope.launch {
            repo.recordServiceHistory(sectorId, sectorName, "AGUA", waterStatus, waterNote)
            repo.recordServiceHistory(sectorId, sectorName, "LUZ", powerStatus, powerNote)
            if (gasNote.isNotBlank()) {
                val gasStatus = when {
                    gasNote.contains("sin", ignoreCase = true) || gasNote.contains("corte", ignoreCase = true) -> "CORTE"
                    gasNote.contains("parcial", ignoreCase = true) || gasNote.contains("cola", ignoreCase = true) -> "PARCIAL"
                    else -> "ACTIVO"
                }
                repo.recordServiceHistory(sectorId, sectorName, "GAS", gasStatus, gasNote)
            }
        }
    }

    // --- Mochima Boat Live Reports ---

    fun publishBoatReport(
        routeName: String,
        boatOrOperator: String,
        departureText: String,
        status: String,
        fareRef: String,
        note: String
    ) {
        viewModelScope.launch {
            repo.publishBoatReport(routeName, boatOrOperator, departureText, status, fareRef, note)
                .onSuccess { emitToast("Salida reportada en vivo") }
                .onFailure { emitToast(it.localizedMessage ?: "No se pudo reportar") }
        }
    }

    fun deleteBoatReport(reportId: String) {
        viewModelScope.launch {
            repo.deleteBoatReport(reportId)
                .onFailure { emitToast("No se pudo eliminar") }
        }
    }

    // --- Live Technician Availability ---

    fun myTechnicianAvailability(): CloudTechnicianAvailability? {
        val uid = Firebase.auth.currentUser?.uid ?: return null
        return _technicianAvailability.value.firstOrNull { it.uid == uid }
    }

    fun setTechnicianAvailability(
        availableNow: Boolean,
        tradeCategory: String,
        zone: String,
        whatsapp: String,
        note: String
    ) {
        val myProf = myPublicProfile()
        val displayName = myProf?.displayName?.ifBlank { null }
            ?: Firebase.auth.currentUser?.displayName?.ifBlank { null }
            ?: "Técnico"
        viewModelScope.launch {
            repo.upsertTechnicianAvailability(
                displayName = displayName,
                tradeCategory = tradeCategory,
                zone = zone,
                whatsapp = whatsapp,
                note = note,
                photoDataUrl = myAvatarDataUrl(),
                availableNow = availableNow
            ).onSuccess {
                emitToast(if (availableNow) "Ahora apareces disponible en vivo" else "Estado pausado")
            }.onFailure {
                emitToast(it.localizedMessage ?: "No se pudo actualizar disponibilidad")
            }
        }
    }

    // --- Lost & Found, Pets & Urgent Donations ---

    fun publishLostAndFound(
        category: String,
        title: String,
        description: String,
        zone: String,
        contactWa: String?,
        photoUri: Uri?
    ) {
        val user = Firebase.auth.currentUser ?: run {
            emitToast("Inicia sesión con Google")
            return
        }
        val cleanTitle = title.trim()
        val cleanDesc = description.trim()
        if (cleanTitle.length < 2 || cleanDesc.length < 2) {
            emitToast("Completa título y descripción")
            return
        }
        val authorName = myPublicProfile()?.displayName?.ifBlank { null }
            ?: user.displayName?.ifBlank { null }
            ?: "Vecino"
        viewModelScope.launch {
            _isPublishingLostFound.value = true
            val photoDataUrl = if (photoUri != null) {
                ImageCompressionHelper.compressUriToDataUrl(getApplication(), photoUri).getOrElse {
                    _isPublishingLostFound.value = false
                    emitToast(it.localizedMessage ?: "No se pudo procesar la foto")
                    return@launch
                }
            } else null
            repo.publishLostAndFound(
                authorName = authorName,
                authorPhotoDataUrl = myAvatarDataUrl(),
                category = category,
                title = cleanTitle,
                description = cleanDesc,
                zone = zone,
                contactWa = contactWa,
                photoDataUrl = photoDataUrl
            ).onSuccess { emitToast("Publicado en el muro de ayuda") }
                .onFailure { emitToast(it.localizedMessage ?: "No se pudo publicar") }
            _isPublishingLostFound.value = false
        }
    }

    fun toggleLostAndFoundStatus(item: CloudLostAndFound) {
        val next = if (item.status == "RESUELTO") "ACTIVO" else "RESUELTO"
        viewModelScope.launch {
            repo.updateLostAndFoundStatus(item.id, next)
                .onSuccess { emitToast(if (next == "RESUELTO") "Marcado como resuelto" else "Reactivado") }
                .onFailure { emitToast("No se pudo actualizar") }
        }
    }

    fun deleteLostAndFound(itemId: String) {
        viewModelScope.launch {
            repo.deleteLostAndFound(itemId)
                .onSuccess { emitToast("Publicación eliminada") }
                .onFailure { emitToast("No se pudo eliminar") }
        }
    }

    // --- Live Rain, High Tide & Traffic Alerts ---

    fun publishTrafficAlert(
        alertType: String,
        severity: String,
        sector: String,
        description: String,
        lat: Double,
        lng: Double
    ) {
        val user = Firebase.auth.currentUser ?: run {
            emitToast("Inicia sesión con Google")
            return
        }
        if (description.trim().length < 2) {
            emitToast("Describe brevemente la alerta")
            return
        }
        val authorName = myPublicProfile()?.displayName?.ifBlank { null }
            ?: user.displayName?.ifBlank { null }
            ?: "Vecino"
        viewModelScope.launch {
            repo.publishTrafficAlert(authorName, alertType, severity, sector, description, lat, lng)
                .onSuccess { emitToast("Alerta publicada en el mapa") }
                .onFailure { emitToast(it.localizedMessage ?: "No se pudo publicar la alerta") }
        }
    }

    fun deleteTrafficAlert(alertId: String) {
        viewModelScope.launch {
            repo.deleteTrafficAlert(alertId)
                .onSuccess { emitToast("Alerta eliminada") }
                .onFailure { emitToast("No se pudo eliminar") }
        }
    }

    // --- Neighborhood Polls ---

    fun publishCommunityPoll(question: String, sector: String, options: List<String>) {
        val user = Firebase.auth.currentUser ?: run {
            emitToast("Inicia sesión con Google")
            return
        }
        val cleanQ = question.trim()
        val cleanOpts = options.map { it.trim() }.filter { it.isNotBlank() }.distinct()
        if (cleanQ.length < 5 || cleanOpts.size < 2) {
            emitToast("Escribe una pregunta y al menos 2 opciones")
            return
        }
        val authorName = myPublicProfile()?.displayName?.ifBlank { null }
            ?: user.displayName?.ifBlank { null }
            ?: "Vecino"
        viewModelScope.launch {
            repo.publishCommunityPoll(authorName, cleanQ, sector, cleanOpts)
                .onSuccess { emitToast("Encuesta publicada") }
                .onFailure { emitToast(it.localizedMessage ?: "No se pudo publicar la encuesta") }
        }
    }

    fun voteInPoll(pollId: String, optionIndex: Int) {
        viewModelScope.launch {
            repo.voteInPoll(pollId, optionIndex)
                .onFailure { emitToast(it.localizedMessage ?: "No se pudo registrar tu voto") }
        }
    }

    fun deleteCommunityPoll(pollId: String) {
        viewModelScope.launch {
            repo.deleteCommunityPoll(pollId)
                .onSuccess { emitToast("Encuesta eliminada") }
                .onFailure { emitToast("No se pudo eliminar") }
        }
    }

    // --- Activity Feed ("Mi actividad") ---

    fun buildActivityFeed(
        posts: List<CommunityPostEntity>,
        postReactions: List<CloudCommunityReaction>
    ): List<ActivityFeedItem> {
        val myUid = Firebase.auth.currentUser?.uid ?: return emptyList()
        val profiles = _publicProfiles.value
        val myPostsMap = posts.filter { it.authorId == myUid }.associateBy { it.id }
        val myCommentsMap = _communityComments.value.filter { it.authorUid == myUid }.associateBy { it.id }
        val items = mutableListOf<ActivityFeedItem>()

        // Likes on my posts
        postReactions.filter { it.postId in myPostsMap && it.authorId != myUid }.forEach { r ->
            val post = myPostsMap[r.postId] ?: return@forEach
            val prof = profiles[r.authorId]
            val name = prof?.displayName?.ifBlank { null } ?: "Vecino"
            items += ActivityFeedItem(
                id = "pl_${r.id}",
                type = "POST_LIKE",
                actorUid = r.authorId,
                actorName = name,
                actorPhotoDataUrl = prof?.photoDataUrl,
                title = "A $name le gustó tu publicación",
                subtitle = post.title,
                timestampMillis = r.createdAt?.toDate()?.time ?: 0L,
                postId = post.id
            )
        }

        // Comments on my posts & replies to my comments
        _communityComments.value.filter { it.authorUid != myUid }.forEach { c ->
            val isReplyToMe = c.replyToAuthorUid == myUid ||
                (c.replyToCommentId != null && c.replyToCommentId in myCommentsMap)
            val prof = profiles[c.authorUid]
            val name = prof?.displayName?.ifBlank { null } ?: c.authorName
            if (isReplyToMe) {
                items += ActivityFeedItem(
                    id = "cr_${c.id}",
                    type = "COMMENT_REPLY",
                    actorUid = c.authorUid,
                    actorName = name,
                    actorPhotoDataUrl = prof?.photoDataUrl ?: c.authorPhotoDataUrl,
                    title = "$name respondió tu comentario",
                    subtitle = c.text,
                    timestampMillis = c.createdAt?.toDate()?.time ?: 0L,
                    postId = c.postId
                )
            } else if (c.postId in myPostsMap) {
                items += ActivityFeedItem(
                    id = "pc_${c.id}",
                    type = "POST_COMMENT",
                    actorUid = c.authorUid,
                    actorName = name,
                    actorPhotoDataUrl = prof?.photoDataUrl ?: c.authorPhotoDataUrl,
                    title = "$name comentó tu publicación",
                    subtitle = c.text,
                    timestampMillis = c.createdAt?.toDate()?.time ?: 0L,
                    postId = c.postId
                )
            }
        }

        // Likes on my comments
        _commentReactions.value.filter { it.commentId in myCommentsMap && it.authorId != myUid }.forEach { r ->
            val comment = myCommentsMap[r.commentId] ?: return@forEach
            val prof = profiles[r.authorId]
            val name = prof?.displayName?.ifBlank { null } ?: "Vecino"
            items += ActivityFeedItem(
                id = "cl_${r.id}",
                type = "COMMENT_LIKE",
                actorUid = r.authorId,
                actorName = name,
                actorPhotoDataUrl = prof?.photoDataUrl,
                title = "A $name le gustó tu comentario",
                subtitle = comment.text,
                timestampMillis = r.createdAt?.toDate()?.time ?: 0L,
                postId = comment.postId
            )
        }

        // Mentions in Global Chat
        val token = myFirstMentionToken()
        if (token != null) {
            _globalChatMessages.value.filter { m ->
                m.authorUid != myUid && (
                    m.mentions.orEmpty().any { it.lowercase() == token } ||
                        m.text.lowercase().contains("@$token")
                    )
            }.forEach { m ->
                val prof = profiles[m.authorUid]
                val name = prof?.displayName?.ifBlank { null } ?: m.authorName
                items += ActivityFeedItem(
                    id = "gm_${m.id}",
                    type = "GLOBAL_MENTION",
                    actorUid = m.authorUid,
                    actorName = name,
                    actorPhotoDataUrl = prof?.photoDataUrl ?: m.authorPhotoDataUrl,
                    title = "$name te mencionó en el Chat global",
                    subtitle = m.text,
                    timestampMillis = m.createdAt?.toDate()?.time ?: 0L,
                    isMention = true
                )
            }
        }

        return items.sortedByDescending { it.timestampMillis }.take(80)
    }

    // --- Pharmacy Medicine Stock Reports ---

    fun publishMedicineReport(
        medicineName: String,
        pharmacyName: String,
        sector: String,
        priceUsd: Double,
        stockStatus: String,
        note: String
    ) {
        val user = Firebase.auth.currentUser ?: run {
            emitToast("Inicia sesión con Google")
            return
        }
        if (medicineName.trim().length < 2 || pharmacyName.trim().length < 2) {
            emitToast("Indica medicamento y farmacia")
            return
        }
        val authorName = myPublicProfile()?.displayName?.ifBlank { null }
            ?: user.displayName?.ifBlank { null }
            ?: "Vecino"
        val priceBs = priceUsd * _bcvUsdRate.value
        viewModelScope.launch {
            repo.publishMedicineReport(authorName, medicineName, pharmacyName, sector, priceUsd, priceBs, stockStatus, note)
                .onSuccess { emitToast("Disponibilidad publicada") }
                .onFailure { emitToast(it.localizedMessage ?: "No se pudo publicar") }
        }
    }

    fun deleteMedicineReport(reportId: String) {
        viewModelScope.launch {
            repo.deleteMedicineReport(reportId)
                .onSuccess { emitToast("Reporte eliminado") }
                .onFailure { emitToast("No se pudo eliminar") }
        }
    }

    // --- Beach & Gastronomy Live Reviews ---

    fun publishBeachReport(
        beachId: String,
        beachName: String,
        cleanlinessRating: Int,
        parkingInfo: String,
        toldoPriceUsd: Double,
        lunchPriceUsd: Double,
        note: String
    ) {
        val user = Firebase.auth.currentUser ?: run {
            emitToast("Inicia sesión con Google")
            return
        }
        val authorName = myPublicProfile()?.displayName?.ifBlank { null }
            ?: user.displayName?.ifBlank { null }
            ?: "Vecino"
        viewModelScope.launch {
            repo.publishBeachReport(beachId, beachName, authorName, cleanlinessRating, parkingInfo, toldoPriceUsd, lunchPriceUsd, note)
                .onSuccess { emitToast("Reseña de playa publicada") }
                .onFailure { emitToast(it.localizedMessage ?: "No se pudo publicar la reseña") }
        }
    }

    fun deleteBeachReport(reportId: String) {
        viewModelScope.launch {
            repo.deleteBeachReport(reportId)
                .onSuccess { emitToast("Reseña eliminada") }
                .onFailure { emitToast("No se pudo eliminar") }
        }
    }

    // --- Employer Job Offers ---

    fun publishJobOffer(
        title: String,
        company: String,
        sector: String,
        municipality: String,
        modality: String,
        salaryRef: String,
        description: String,
        requirements: String,
        whatsapp: String?
    ) {
        val user = Firebase.auth.currentUser ?: run {
            emitToast("Inicia sesión con Google para publicar ofertas")
            return
        }
        val cleanTitle = title.trim()
        val cleanCompany = company.trim()
        val cleanDesc = description.trim()
        if (cleanTitle.length < 3 || cleanCompany.length < 2 || cleanDesc.length < 4) {
            emitToast("Completa puesto, empresa y descripción")
            return
        }
        val authorName = myPublicProfile()?.displayName?.ifBlank { null }
            ?: user.displayName?.ifBlank { null }
            ?: "Empleador"
        viewModelScope.launch {
            _isPublishingJobOffer.value = true
            try {
                repo.publishJobOffer(
                    authorName = authorName,
                    authorPhotoDataUrl = myAvatarDataUrl(),
                    title = cleanTitle,
                    company = cleanCompany,
                    sector = sector,
                    municipality = municipality,
                    modality = modality,
                    salaryRef = salaryRef,
                    description = cleanDesc,
                    requirements = requirements,
                    whatsapp = whatsapp
                ).onSuccess {
                    emitToast("Oferta laboral publicada")
                }.onFailure {
                    emitToast(it.localizedMessage ?: "No se pudo publicar la oferta")
                }
            } finally {
                _isPublishingJobOffer.value = false
            }
        }
    }

    fun toggleJobOfferStatus(offer: CloudJobOffer) {
        val next = if (offer.status == "CERRADA") "ACTIVA" else "CERRADA"
        viewModelScope.launch {
            repo.updateJobOfferStatus(offer.id, next)
                .onSuccess {
                    emitToast(if (next == "CERRADA") "Vacante cerrada" else "Vacante reabierta")
                }
                .onFailure {
                    emitToast(it.localizedMessage ?: "No se pudo actualizar la vacante")
                }
        }
    }

    fun deleteJobOffer(offerId: String) {
        viewModelScope.launch {
            repo.deleteJobOffer(offerId)
                .onSuccess { emitToast("Oferta eliminada") }
                .onFailure { emitToast(it.localizedMessage ?: "No se pudo eliminar") }
        }
    }

    private fun processCivicScheduleNotifications(events: List<CloudCulturalEvent>) {
        val myUid = Firebase.auth.currentUser?.uid
        val civicCats = setOf("JORNADA_GAS", "VACUNACION", "OPERATIVO", "CORTE_LUZ", "CORTE_AGUA")
        if (!initialEventsSeeded) {
            seenEventIds.addAll(events.map { it.id })
            initialEventsSeeded = true
            return
        }
        val subscribed = _subscribedSectors.value.map { it.lowercase() }
        events.forEach { ev ->
            if (seenEventIds.add(ev.id) && ev.authorId != myUid && ev.category in civicCats) {
                val matchSector = subscribed.isEmpty() || subscribed.any { ev.sector.lowercase().contains(it) }
                if (matchSector) {
                    val label = when (ev.category) {
                        "JORNADA_GAS" -> "Jornada de gas"
                        "VACUNACION" -> "Vacunación"
                        "OPERATIVO" -> "Operativo"
                        "CORTE_LUZ" -> "Corte eléctrico programado"
                        "CORTE_AGUA" -> "Corte de agua programado"
                        else -> "Agenda"
                    }
                    pushLocalAlert(
                        sector = ev.sector,
                        topic = "AGENDA",
                        title = "$label · ${ev.sector}",
                        body = "${ev.title} (${ev.eventDateText})"
                    )
                }
            }
        }
    }

    override fun onCleared() {
        chatMessagesJob?.cancel()
        typingResetJob?.cancel()
        audioGuide.release()
        super.onCleared()
    }
}
