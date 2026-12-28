package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.cloud.ActivityFeedItem
import com.example.data.cloud.CloudBloodRequest
import com.example.data.cloud.CloudCommunityComment
import com.example.data.cloud.CloudCommunityPoll
import com.example.data.cloud.CloudCommunityReaction
import com.example.data.cloud.CloudConfirmation
import com.example.data.cloud.CloudGlobalChatMessage
import com.example.data.cloud.CloudGratitudeEntry
import com.example.data.cloud.CloudLostAndFound
import com.example.data.cloud.CloudNeighborhoodGroup
import com.example.data.cloud.CloudNeighborhoodGroupMessage
import com.example.data.cloud.CloudPanicAlert
import com.example.data.cloud.CloudPetAdoption
import com.example.data.cloud.CloudPollVote
import com.example.data.cloud.CloudPublicProfile
import com.example.data.cloud.CloudTrashReport
import com.example.data.cloud.ContributorRankEntry
import com.example.data.local.CommunityPostEntity
import com.example.ui.components.ActivityFeedTab
import com.example.ui.components.BloodBankTab
import com.example.ui.components.CategoryHeaderChip
import com.example.ui.components.CondoGroupsTab
import com.example.ui.components.ContributorRankingTab
import com.example.ui.components.DecodedPhotoImage
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GlobalChatTab
import com.example.ui.components.GratitudeWallTab
import com.example.ui.components.LocalDrawableImage
import com.example.ui.components.LostAndFoundTab
import com.example.ui.components.PetAdoptionsTab
import com.example.ui.components.PollsTab
import com.example.ui.components.SosPanicStrip
import com.example.ui.components.StatusPill
import com.example.ui.components.TrashReportsTab
import com.example.ui.components.UserAvatar
import com.example.ui.components.drawableForKey
import com.example.ui.state.ServiceHubSection
import com.example.ui.theme.ChickYellow
import com.example.ui.theme.ChickYellowSoft
import com.example.ui.theme.CoralDeep
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.CoralSunset
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavySoft
import com.example.ui.theme.NightCoralSoft
import com.example.ui.theme.NightGreenSoft
import com.example.ui.theme.NightYellowSoft
import com.example.ui.theme.OpenGreen
import com.example.ui.theme.OpenGreenSoft
import com.example.ui.theme.PureWhite
import com.example.util.CUMANA_SECTORS
import com.example.util.EmergencyContact

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityScreen(
    posts: List<CommunityPostEntity>,
    communityReactions: List<CloudCommunityReaction>,
    communityComments: List<CloudCommunityComment> = emptyList(),
    globalMessages: List<CloudGlobalChatMessage> = emptyList(),
    publicProfiles: Map<String, CloudPublicProfile> = emptyMap(),
    currentUserId: String?,
    isModerator: Boolean = false,
    isSendingGlobal: Boolean = false,
    onToggleLike: (CommunityPostEntity) -> Unit,
    onDeletePost: (CommunityPostEntity) -> Unit,
    onToggleEventInterest: (CommunityPostEntity) -> Unit,
    onPublishPost: (String, String, String, String, String, String) -> Unit,
    onOpenServiceSection: (ServiceHubSection) -> Unit,
    onReportPost: (CommunityPostEntity) -> Unit = {},
    onOpenComments: (CommunityPostEntity) -> Unit = {},
    onOpenPublicProfile: (String) -> Unit = {},
    onSendGlobalMessage: (String, CloudGlobalChatMessage?, Uri?, String?) -> Unit = { _, _, _, _ -> },
    onToggleGlobalReaction: (CloudGlobalChatMessage, String) -> Unit = { _, _ -> },
    onToggleGlobalPin: (CloudGlobalChatMessage) -> Unit = {},
    onDeleteGlobalMessage: (String) -> Unit = {},
    onReportGlobalMessage: (CloudGlobalChatMessage) -> Unit = {},
    lostAndFoundItems: List<CloudLostAndFound> = emptyList(),
    isPublishingLostFound: Boolean = false,
    onChatLostFoundAuthor: (CloudLostAndFound) -> Unit = {},
    onToggleLostFoundStatus: (CloudLostAndFound) -> Unit = {},
    onDeleteLostFound: (String) -> Unit = {},
    onReportLostFound: (CloudLostAndFound) -> Unit = {},
    onPublishLostFound: (String, String, String, String, String?, Uri?) -> Unit = { _, _, _, _, _, _ -> },
    communityPolls: List<CloudCommunityPoll> = emptyList(),
    pollVotes: List<CloudPollVote> = emptyList(),
    onVotePoll: (String, Int) -> Unit = { _, _ -> },
    onDeletePoll: (String) -> Unit = {},
    onCreatePoll: (String, String, List<String>) -> Unit = { _, _, _ -> },
    activityItems: List<ActivityFeedItem> = emptyList(),
    rankingEntries: List<ContributorRankEntry> = emptyList(),
    onOpenPostById: (String) -> Unit = {},
    confirmations: List<CloudConfirmation> = emptyList(),
    onToggleConfirmation: (String, String) -> Unit = { _, _ -> },
    neighborhoodGroups: List<CloudNeighborhoodGroup> = emptyList(),
    activeNeighborhoodGroup: CloudNeighborhoodGroup? = null,
    neighborhoodGroupMessages: List<CloudNeighborhoodGroupMessage> = emptyList(),
    onSelectNeighborhoodGroup: (CloudNeighborhoodGroup?) -> Unit = {},
    onCreateNeighborhoodGroup: (String, String, String) -> Unit = { _, _, _ -> },
    onJoinNeighborhoodGroup: (String) -> Unit = {},
    onSendNeighborhoodGroupMessage: (String, String, Boolean) -> Unit = { _, _, _ -> },
    panicAlerts: List<CloudPanicAlert> = emptyList(),
    emergencyContacts: List<EmergencyContact> = emptyList(),
    onTriggerPanic: (String, String) -> Unit = { _, _ -> },
    onResolvePanic: (String) -> Unit = {},
    petAdoptions: List<CloudPetAdoption> = emptyList(),
    onPublishPetAdoption: (String, String, String, String, String, String, String, String, Uri?) -> Unit = { _, _, _, _, _, _, _, _, _ -> },
    onTogglePetAdoptionStatus: (CloudPetAdoption) -> Unit = {},
    onDeletePetAdoption: (String) -> Unit = {},
    bloodRequests: List<CloudBloodRequest> = emptyList(),
    onPublishBloodRequest: (String, String, String, Int, String, String, String) -> Unit = { _, _, _, _, _, _, _ -> },
    onToggleBloodRequestStatus: (CloudBloodRequest) -> Unit = {},
    onDeleteBloodRequest: (String) -> Unit = {},
    trashReports: List<CloudTrashReport> = emptyList(),
    onPublishTrashReport: (String, String, String, String) -> Unit = { _, _, _, _ -> },
    onDeleteTrashReport: (String) -> Unit = {},
    gratitudeWall: List<CloudGratitudeEntry> = emptyList(),
    onPublishGratitude: (String, String, String, String) -> Unit = { _, _, _, _ -> },
    onDeleteGratitude: (String) -> Unit = {}
) {
    val cs = MaterialTheme.colorScheme
    val isDark = LocalIsDarkTheme.current
    var selectedSubTab by remember { mutableStateOf(0) } // 0..10
    var filterType by remember { mutableStateOf("TODOS") }
    var selectedSector by remember { mutableStateOf("Toda Cumaná") }
    var showStaleReports by remember { mutableStateOf(false) }
    var showComposer by remember { mutableStateOf(false) }

    val nowMs = System.currentTimeMillis()
    val filtered = remember(posts, filterType, selectedSector, showStaleReports, confirmations) {
        posts.filter { p ->
            val matchType = filterType == "TODOS" || p.postType == filterType
            val matchSector = selectedSector == "Toda Cumaná" || p.sector.equals(selectedSector, ignoreCase = true)
            val isStaleReport = p.postType == "REPORTE" &&
                p.createdAtMillis > 0L &&
                (nowMs - p.createdAtMillis) > 12 * 3600_000L &&
                confirmations.none { it.targetType == "COMMUNITY_POST" && it.targetId == p.id }
            val matchFresh = showStaleReports || !isStaleReport
            matchType && matchSector && matchFresh
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ScrollableTabRow(
            selectedTabIndex = selectedSubTab,
            edgePadding = 8.dp,
            containerColor = cs.surface,
            contentColor = cs.onSurface
        ) {
            Tab(
                selected = selectedSubTab == 0,
                onClick = { selectedSubTab = 0 },
                text = { Text("Posts") },
                modifier = Modifier.testTag("community_tab_posts")
            )
            Tab(
                selected = selectedSubTab == 1,
                onClick = { selectedSubTab = 1 },
                text = { Text("Chat global") },
                modifier = Modifier.testTag("community_tab_global_chat")
            )
            Tab(
                selected = selectedSubTab == 2,
                onClick = { selectedSubTab = 2 },
                text = { Text("Ayuda") },
                modifier = Modifier.testTag("community_tab_lost_found")
            )
            Tab(
                selected = selectedSubTab == 3,
                onClick = { selectedSubTab = 3 },
                text = { Text("Encuestas") },
                modifier = Modifier.testTag("community_tab_polls")
            )
            Tab(
                selected = selectedSubTab == 4,
                onClick = { selectedSubTab = 4 },
                text = { Text(if (activityItems.isNotEmpty()) "Actividad (${activityItems.size})" else "Actividad") },
                modifier = Modifier.testTag("community_tab_activity")
            )
            Tab(
                selected = selectedSubTab == 5,
                onClick = { selectedSubTab = 5 },
                text = { Text("Ranking") },
                modifier = Modifier.testTag("community_tab_ranking")
            )
            Tab(
                selected = selectedSubTab == 6,
                onClick = { selectedSubTab = 6 },
                text = { Text("Condominio") },
                modifier = Modifier.testTag("community_tab_condo")
            )
            Tab(
                selected = selectedSubTab == 7,
                onClick = { selectedSubTab = 7 },
                text = { Text("Adopciones") },
                modifier = Modifier.testTag("community_tab_pets")
            )
            Tab(
                selected = selectedSubTab == 8,
                onClick = { selectedSubTab = 8 },
                text = { Text("Sangre") },
                modifier = Modifier.testTag("community_tab_blood")
            )
            Tab(
                selected = selectedSubTab == 9,
                onClick = { selectedSubTab = 9 },
                text = { Text("Aseo") },
                modifier = Modifier.testTag("community_tab_trash")
            )
            Tab(
                selected = selectedSubTab == 10,
                onClick = { selectedSubTab = 10 },
                text = { Text("Gracias") },
                modifier = Modifier.testTag("community_tab_gratitude")
            )
        }

        when (selectedSubTab) {
            1 -> GlobalChatTab(
                messages = globalMessages,
                publicProfiles = publicProfiles,
                currentUserId = currentUserId,
                isModerator = isModerator,
                isSending = isSendingGlobal,
                onOpenPublicProfile = onOpenPublicProfile,
                onSendMessage = onSendGlobalMessage,
                onToggleReaction = onToggleGlobalReaction,
                onTogglePin = onToggleGlobalPin,
                onDeleteMessage = onDeleteGlobalMessage,
                onReportMessage = onReportGlobalMessage
            )
            2 -> LostAndFoundTab(
                items = lostAndFoundItems,
                publicProfiles = publicProfiles,
                currentUserId = currentUserId,
                isModerator = isModerator,
                isPublishing = isPublishingLostFound,
                onOpenPublicProfile = onOpenPublicProfile,
                onChatAuthor = onChatLostFoundAuthor,
                onToggleStatus = onToggleLostFoundStatus,
                onDeleteItem = onDeleteLostFound,
                onReportItem = onReportLostFound,
                onPublishItem = onPublishLostFound
            )
            3 -> PollsTab(
                polls = communityPolls,
                votes = pollVotes,
                publicProfiles = publicProfiles,
                currentUserId = currentUserId,
                isModerator = isModerator,
                onVote = onVotePoll,
                onDeletePoll = onDeletePoll,
                onCreatePoll = onCreatePoll
            )
            4 -> ActivityFeedTab(
                items = activityItems,
                onOpenPost = onOpenPostById,
                onOpenGlobalChat = { selectedSubTab = 1 },
                onOpenPublicProfile = onOpenPublicProfile
            )
            5 -> ContributorRankingTab(
                entries = rankingEntries,
                currentUserId = currentUserId,
                onOpenPublicProfile = onOpenPublicProfile
            )
            6 -> CondoGroupsTab(
                groups = neighborhoodGroups,
                activeGroup = activeNeighborhoodGroup,
                messages = neighborhoodGroupMessages,
                currentUserId = currentUserId,
                onSelectGroup = onSelectNeighborhoodGroup,
                onCreateGroup = onCreateNeighborhoodGroup,
                onJoinGroup = onJoinNeighborhoodGroup,
                onSendMessage = onSendNeighborhoodGroupMessage
            )
            7 -> PetAdoptionsTab(
                items = petAdoptions,
                currentUserId = currentUserId,
                isModerator = isModerator,
                onPublish = onPublishPetAdoption,
                onToggleStatus = onTogglePetAdoptionStatus,
                onDelete = onDeletePetAdoption
            )
            8 -> BloodBankTab(
                items = bloodRequests,
                currentUserId = currentUserId,
                isModerator = isModerator,
                onPublish = onPublishBloodRequest,
                onToggleStatus = onToggleBloodRequestStatus,
                onDelete = onDeleteBloodRequest
            )
            9 -> TrashReportsTab(
                items = trashReports,
                currentUserId = currentUserId,
                isModerator = isModerator,
                onPublish = onPublishTrashReport,
                onDelete = onDeleteTrashReport
            )
            10 -> GratitudeWallTab(
                items = gratitudeWall,
                currentUserId = currentUserId,
                isModerator = isModerator,
                onPublish = onPublishGratitude,
                onDelete = onDeleteGratitude
            )
            else -> Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Atajos", style = MaterialTheme.typography.titleMedium, color = cs.onBackground)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ServiceShortcutTile("SOS", Icons.Rounded.LocalHospital, CoralSunset, PureWhite, Modifier.weight(1f)) {
                                    onOpenServiceSection(ServiceHubSection.EMERGENCY)
                                }
                                ServiceShortcutTile("Rutas", Icons.Rounded.DirectionsBus, NavyDeep, ChickYellow, Modifier.weight(1f)) {
                                    onOpenServiceSection(ServiceHubSection.TRANSIT)
                                }
                                ServiceShortcutTile("Técnicos", Icons.Rounded.Build, ChickYellow, NavyDeep, Modifier.weight(1f)) {
                                    onOpenServiceSection(ServiceHubSection.EMERGENCY)
                                }
                                ServiceShortcutTile(
                                    "Tasa",
                                    Icons.Rounded.Calculate,
                                    if (isDark) cs.surfaceVariant else NavySoft,
                                    cs.onSurface,
                                    Modifier.weight(1f)
                                ) {
                                    onOpenServiceSection(ServiceHubSection.CALCULATOR)
                                }
                            }
                        }
                    }

                    item {
                        SosPanicStrip(
                            activeAlerts = panicAlerts,
                            emergencyContacts = emergencyContacts,
                            currentUserId = currentUserId,
                            onTriggerPanic = onTriggerPanic,
                            onResolvePanic = onResolvePanic
                        )
                    }

                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                "TODOS" to "Todo",
                                "RECOMENDACION" to "Recomienda",
                                "PREGUNTA" to "Preguntas",
                                "FOTO" to "Fotos",
                                "REPORTE" to "Reportes",
                                "EVENTO" to "Eventos"
                            ).forEach { (code, label) ->
                                CategoryHeaderChip(label, filterType == code, { filterType = code })
                            }
                            CategoryHeaderChip(
                                label = "Ver >12h",
                                selected = showStaleReports,
                                onClick = { showStaleReports = !showStaleReports },
                                accentSelected = NavyDeep
                            )
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            (listOf("Toda Cumaná") + CUMANA_SECTORS.drop(1)).forEach { sec ->
                                CategoryHeaderChip(
                                    label = sec,
                                    selected = selectedSector == sec,
                                    onClick = { selectedSector = sec },
                                    accentSelected = ChickYellow,
                                    contentSelected = NavyDeep
                                )
                            }
                        }
                    }

                    if (filtered.isEmpty()) {
                        item {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                EmptyStateCard(
                                    icon = Icons.Rounded.Forum,
                                    title = "Sin publicaciones",
                                    subtitle = ""
                                )
                                Button(
                                    onClick = { showComposer = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = CoralSunset, contentColor = PureWhite),
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("community_empty_publish_button")
                                ) {
                                    Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Publicar")
                                }
                            }
                        }
                    } else {
                        items(filtered, key = { it.id }) { post ->
                            val postReactions = communityReactions.filter { it.postId == post.id }
                            val realLikeCount = postReactions.size
                            val commentCount = communityComments.count { it.postId == post.id }
                            val isLiked = currentUserId != null && postReactions.any { it.authorId == currentUserId }
                            val canDelete = currentUserId != null && post.authorId == currentUserId
                            val prof = publicProfiles[post.authorId]
                            val displayName = prof?.displayName?.ifBlank { null } ?: post.authorName
                            val avatar = prof?.photoDataUrl?.ifBlank { null } ?: post.authorPhotoDataUrl
                            val postConfirmations = confirmations.filter { it.targetType == "COMMUNITY_POST" && it.targetId == post.id }
                            val hasConfirmed = currentUserId != null && postConfirmations.any { it.authorUid == currentUserId }
                            val isAgedReport = post.postType == "REPORTE" &&
                                post.createdAtMillis > 0L &&
                                (nowMs - post.createdAtMillis) > 12 * 3600_000L
                            CommunityPostCard(
                                post = post,
                                authorName = displayName,
                                authorAvatar = avatar,
                                likeCount = realLikeCount,
                                commentCount = commentCount,
                                isLiked = isLiked,
                                canDelete = canDelete,
                                confirmationCount = postConfirmations.size,
                                hasConfirmed = hasConfirmed,
                                isAgedReport = isAgedReport,
                                onConfirmReport = { onToggleConfirmation("COMMUNITY_POST", post.id) },
                                onOpenAuthor = { onOpenPublicProfile(post.authorId) },
                                onToggleLike = { onToggleLike(post) },
                                onOpenComments = { onOpenComments(post) },
                                onDelete = { onDeletePost(post) },
                                onReport = { onReportPost(post) },
                                onToggleEventInterest = { onToggleEventInterest(post) }
                            )
                        }
                    }
                }

                FloatingActionButton(
                    onClick = { showComposer = true },
                    containerColor = CoralSunset,
                    contentColor = PureWhite,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp)
                        .testTag("community_publish_fab")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Publicar en la comunidad")
                }
            }
        }
    }

    if (showComposer) {
        PublishPostSheet(
            onDismiss = { showComposer = false },
            onPublish = { type, sector, title, body, eventDate, photoUri ->
                onPublishPost(type, sector, title, body, eventDate, photoUri)
                showComposer = false
            }
        )
    }
}

@Composable
private fun ServiceShortcutTile(
    label: String,
    icon: ImageVector,
    bg: Color,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = tint, maxLines = 1)
    }
}

@Composable
private fun CommunityPostCard(
    post: CommunityPostEntity,
    authorName: String,
    authorAvatar: String?,
    likeCount: Int,
    commentCount: Int,
    isLiked: Boolean,
    canDelete: Boolean,
    confirmationCount: Int = 0,
    hasConfirmed: Boolean = false,
    isAgedReport: Boolean = false,
    onConfirmReport: () -> Unit = {},
    onOpenAuthor: () -> Unit,
    onToggleLike: () -> Unit,
    onOpenComments: () -> Unit,
    onDelete: () -> Unit,
    onReport: () -> Unit,
    onToggleEventInterest: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val isDark = LocalIsDarkTheme.current
    val badge = when (post.postType) {
        "REPORTE" -> Triple(
            "Reporte urbano",
            if (isDark) NightCoralSoft else CoralSoft,
            if (isDark) Color(0xFFFFB2A6) else CoralDeep
        )
        "EVENTO" -> Triple("Evento", ChickYellow, NavyDeep)
        "PREGUNTA" -> Triple(
            "Pregunta",
            if (isDark) cs.surfaceVariant else NavySoft,
            cs.onSurface
        )
        "FOTO" -> Triple(
            "Foto Cumaná",
            if (isDark) NightYellowSoft else ChickYellowSoft,
            if (isDark) ChickYellow else NavyDeep
        )
        else -> Triple(
            "Recomendación",
            if (isDark) NightGreenSoft else OpenGreenSoft,
            if (isDark) Color(0xFF8BE2C3) else OpenGreen
        )
    }

    val photoSrc = post.photoDataUrl.ifBlank { post.photoUri }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(cs.surface)
            .border(1.dp, cs.outline, RoundedCornerShape(20.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onOpenAuthor),
                verticalAlignment = Alignment.CenterVertically
            ) {
                UserAvatar(
                    name = authorName,
                    photoDataUrl = authorAvatar,
                    size = 36.dp
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(authorName, style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                    Text("${post.sector} · ${post.timeLabel}", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                }
            }
            StatusPill(
                text = badge.first,
                backgroundColor = badge.second,
                contentColor = badge.third,
                icon = when (post.postType) {
                    "REPORTE" -> Icons.Rounded.ReportProblem
                    "EVENTO" -> Icons.Rounded.Event
                    else -> null
                }
            )
        }

        Text(post.title, style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
        Text(post.body, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)

        if (photoSrc.isNotBlank()) {
            DecodedPhotoImage(
                photoSource = photoSrc,
                contentDescription = post.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(14.dp))
            )
        } else {
            val drawable = drawableForKey(post.imageKey)
            if (drawable != null) {
                LocalDrawableImage(
                    drawableRes = drawable,
                    contentDescription = post.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(14.dp))
                )
            }
        }

        if (post.postType == "EVENTO" && post.eventDate.isNotBlank()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isDark) NightYellowSoft else ChickYellowSoft)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Event, null, tint = if (isDark) ChickYellow else NavyDeep, modifier = Modifier.size(18.dp))
                    Text(post.eventDate, style = MaterialTheme.typography.labelLarge, color = if (isDark) ChickYellow else NavyDeep)
                }
                OutlinedButton(
                    onClick = onToggleEventInterest,
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(if (post.interested) "Guardado" else "Me interesa", color = if (isDark) ChickYellow else NavyDeep)
                }
            }
        }

        if (post.postType == "REPORTE") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onConfirmReport,
                    modifier = Modifier.height(48.dp).testTag("confirm_post_${post.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ThumbUp,
                        contentDescription = null,
                        tint = if (hasConfirmed) OpenGreen else cs.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (hasConfirmed) "Confirmado ($confirmationCount)" else "Yo también lo confirmo ($confirmationCount)",
                        color = if (hasConfirmed) OpenGreen else cs.primary
                    )
                }
                if (isAgedReport) {
                    StatusPill("Reporte >12h", ChickYellowSoft, NavyDeep)
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onToggleLike, modifier = Modifier.testTag("community_like_${post.id}")) {
                Icon(
                    imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = if (isLiked) "Quitar me gusta" else "Marcar como útil",
                    tint = if (isLiked) CoralSunset else cs.onSurfaceVariant
                )
            }
            Text("$likeCount", style = MaterialTheme.typography.labelMedium, color = cs.onSurface)
            Spacer(Modifier.width(8.dp))
            IconButton(onClick = onOpenComments, modifier = Modifier.testTag("community_comment_${post.id}")) {
                Icon(
                    imageVector = Icons.Rounded.ChatBubbleOutline,
                    contentDescription = "Comentarios",
                    tint = cs.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text("$commentCount", style = MaterialTheme.typography.labelMedium, color = cs.onSurface)
            Spacer(Modifier.weight(1f))
            if (canDelete) {
                IconButton(onClick = onDelete, modifier = Modifier.testTag("community_delete_${post.id}")) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = "Eliminar publicación",
                        tint = CoralSunset,
                        modifier = Modifier.size(18.dp)
                    )
                }
            } else {
                IconButton(onClick = onReport) {
                    Icon(
                        imageVector = Icons.Rounded.Flag,
                        contentDescription = "Reportar publicación",
                        tint = cs.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PublishPostSheet(
    onDismiss: () -> Unit,
    onPublish: (String, String, String, String, String, String) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var postType by remember { mutableStateOf("RECOMENDACION") }
    var sector by remember { mutableStateOf("Centro") }
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var eventDate by remember { mutableStateOf("") }
    var photoUri by remember { mutableStateOf("") }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) photoUri = uri.toString()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = cs.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Publicar", style = MaterialTheme.typography.headlineSmall, color = cs.onSurface)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, stringResource(R.string.cd_close), tint = cs.onSurfaceVariant)
                }
            }
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    "RECOMENDACION" to "Recomienda",
                    "PREGUNTA" to "Pregunta",
                    "FOTO" to "Foto",
                    "REPORTE" to "Reporte",
                    "EVENTO" to "Evento"
                ).forEach { (code, label) ->
                    CategoryHeaderChip(label, postType == code, { postType = code }, accentSelected = NavyDeep)
                }
            }
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CUMANA_SECTORS.drop(1).forEach { s ->
                    CategoryHeaderChip(s, sector == s, { sector = s }, accentSelected = ChickYellow, contentSelected = NavyDeep)
                }
            }
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Título") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("post_title_input")
            )
            OutlinedTextField(
                value = body,
                onValueChange = { body = it },
                label = { Text("Detalles") },
                maxLines = 4,
                modifier = Modifier.fillMaxWidth().testTag("post_body_input")
            )
            if (postType == "EVENTO") {
                OutlinedTextField(
                    value = eventDate,
                    onValueChange = { eventDate = it },
                    label = { Text("Fecha y hora") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (photoUri.isNotBlank()) {
                DecodedPhotoImage(
                    photoSource = photoUri,
                    contentDescription = "Vista previa",
                    bypassDataSaver = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(12.dp))
                )
            }
            OutlinedButton(
                onClick = {
                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Rounded.AddPhotoAlternate, null, tint = cs.primary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (photoUri.isNotBlank()) "Cambiar foto" else "Adjuntar foto", color = cs.primary)
            }
            Button(
                onClick = { onPublish(postType, sector, title, body, eventDate, photoUri) },
                colors = ButtonDefaults.buttonColors(containerColor = CoralSunset, contentColor = PureWhite),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("submit_community_post_button")
            ) {
                Text("Publicar")
            }
        }
    }
}
