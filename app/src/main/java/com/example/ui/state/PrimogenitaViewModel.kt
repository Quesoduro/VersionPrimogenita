package com.example.ui.state

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.cloud.CloudBusinessReview
import com.example.data.cloud.CloudCommunityReaction
import com.example.data.cloud.CloudNewsComment
import com.example.data.cloud.CloudNewsReaction
import com.example.data.cloud.PrimogenitaCloudRepository
import com.example.data.local.BeachGuideEntity
import com.example.data.local.BusinessEntity
import com.example.data.local.ClassifiedEntity
import com.example.data.local.CommunityPostEntity
import com.example.data.local.CumanaSeedData
import com.example.data.local.EmergencyEntity
import com.example.data.local.JobEntity
import com.example.data.local.NewsEntity
import com.example.data.local.PrimogenitaDatabase
import com.example.data.local.SectorScheduleEntity
import com.example.data.local.TransitRouteEntity
import com.example.data.local.UserProfileEntity
import com.example.data.local.WeatherCacheEntity
import com.example.data.remote.LiveCumanaApis
import com.example.data.remote.OsmPlaceResult
import com.example.util.CumanaGeo
import com.example.util.DeviceActions
import com.example.util.ImageCompressionHelper
import com.google.android.gms.location.LocationServices
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class MainTab {
    MAP, DIRECTORY, TOURISM, MARKET, NEWS, JOBS, COMMUNITY
}

enum class ServiceHubSection {
    EMERGENCY, WEATHER, MOCHIMA, UTILITIES, TRANSIT, CLASSIFIEDS, CALCULATOR, PRICES, STATIONS, AGENDA, TOUR
}

class PrimogenitaViewModel @JvmOverloads constructor(
    application: Application
) : AndroidViewModel(application) {

    private val dao = PrimogenitaDatabase.getInstance(application).dao()
    private val cloudRepo = PrimogenitaCloudRepository(application)
    private val auth = Firebase.auth

    private val _currentTab = MutableStateFlow(MainTab.MAP)
    val currentTab: StateFlow<MainTab> = _currentTab.asStateFlow()

    private val _isOnline = MutableStateFlow(checkOnline(application))
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private val _currentUser = MutableStateFlow<FirebaseUser?>(auth.currentUser)
    val currentUser: StateFlow<FirebaseUser?> = _currentUser.asStateFlow()

    private val _userLat = MutableStateFlow(CumanaGeo.DEFAULT_LAT)
    val userLat: StateFlow<Double> = _userLat.asStateFlow()

    private val _userLng = MutableStateFlow(CumanaGeo.DEFAULT_LNG)
    val userLng: StateFlow<Double> = _userLng.asStateFlow()

    private val _usingGps = MutableStateFlow(false)
    val usingGps: StateFlow<Boolean> = _usingGps.asStateFlow()

    private val _cloudReviews = MutableStateFlow<List<CloudBusinessReview>>(emptyList())
    val cloudReviews: StateFlow<List<CloudBusinessReview>> = _cloudReviews.asStateFlow()

    private val _newsReactions = MutableStateFlow<List<CloudNewsReaction>>(emptyList())
    val newsReactions: StateFlow<List<CloudNewsReaction>> = _newsReactions.asStateFlow()

    private val _newsComments = MutableStateFlow<List<CloudNewsComment>>(emptyList())
    val newsComments: StateFlow<List<CloudNewsComment>> = _newsComments.asStateFlow()

    private val _communityReactions = MutableStateFlow<List<CloudCommunityReaction>>(emptyList())
    val communityReactions: StateFlow<List<CloudCommunityReaction>> = _communityReactions.asStateFlow()

    private val _heroPhotoUrl = MutableStateFlow("")
    val heroPhotoUrl: StateFlow<String> = _heroPhotoUrl.asStateFlow()

    private val _selectedBusiness = MutableStateFlow<BusinessEntity?>(null)
    val selectedBusiness: StateFlow<BusinessEntity?> = _selectedBusiness.asStateFlow()

    private val _mapFocusCoords = MutableStateFlow<Triple<Double, Double, String>?>(null)
    val mapFocusCoords: StateFlow<Triple<Double, Double, String>?> = _mapFocusCoords.asStateFlow()

    // Business creation & editing state
    private val _showBusinessEditor = MutableStateFlow(false)
    val showBusinessEditor: StateFlow<Boolean> = _showBusinessEditor.asStateFlow()

    private val _editingBusiness = MutableStateFlow<BusinessEntity?>(null)
    val editingBusiness: StateFlow<BusinessEntity?> = _editingBusiness.asStateFlow()

    private val _prefillOsmPlace = MutableStateFlow<OsmPlaceResult?>(null)
    val prefillOsmPlace: StateFlow<OsmPlaceResult?> = _prefillOsmPlace.asStateFlow()

    // Live OpenStreetMap Nominatim search state
    private val _osmSearchResults = MutableStateFlow<List<OsmPlaceResult>>(emptyList())
    val osmSearchResults: StateFlow<List<OsmPlaceResult>> = _osmSearchResults.asStateFlow()

    private val _isSearchingOsm = MutableStateFlow(false)
    val isSearchingOsm: StateFlow<Boolean> = _isSearchingOsm.asStateFlow()

    // Live RSS, Jobs & Weather refresh indicators
    private val _isRefreshingNews = MutableStateFlow(false)
    val isRefreshingNews: StateFlow<Boolean> = _isRefreshingNews.asStateFlow()

    private val _isRefreshingJobs = MutableStateFlow(false)
    val isRefreshingJobs: StateFlow<Boolean> = _isRefreshingJobs.asStateFlow()

    private val _isRefreshingWeather = MutableStateFlow(false)
    val isRefreshingWeather: StateFlow<Boolean> = _isRefreshingWeather.asStateFlow()

    private val _showServicesHub = MutableStateFlow(false)
    val showServicesHub: StateFlow<Boolean> = _showServicesHub.asStateFlow()

    private val _servicesSection = MutableStateFlow(ServiceHubSection.EMERGENCY)
    val servicesSection: StateFlow<ServiceHubSection> = _servicesSection.asStateFlow()

    private val _showProfileSheet = MutableStateFlow(false)
    val showProfileSheet: StateFlow<Boolean> = _showProfileSheet.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _cloudError = MutableStateFlow<String?>(null)
    val cloudError: StateFlow<String?> = _cloudError.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>()
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    // Reactive offline-first Room flows
    val businesses: StateFlow<List<BusinessEntity>> = dao.observeBusinesses()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val newsItems: StateFlow<List<NewsEntity>> = dao.observeNews()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val jobs: StateFlow<List<JobEntity>> = dao.observeJobs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val communityPosts: StateFlow<List<CommunityPostEntity>> = dao.observeCommunityPosts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val emergencies: StateFlow<List<EmergencyEntity>> = dao.observeEmergencies()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val transitRoutes: StateFlow<List<TransitRouteEntity>> = dao.observeTransitRoutes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val classifieds: StateFlow<List<ClassifiedEntity>> = dao.observeClassifieds()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val weather: StateFlow<WeatherCacheEntity> = dao.observeWeather()
        .map { it ?: CumanaSeedData.defaultWeather() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CumanaSeedData.defaultWeather())

    val beaches: StateFlow<List<BeachGuideEntity>> = dao.observeBeaches()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sectorSchedules: StateFlow<List<SectorScheduleEntity>> = dao.observeSectorSchedules()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val profile: StateFlow<UserProfileEntity> = dao.observeProfile()
        .map { it ?: CumanaSeedData.defaultProfile() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CumanaSeedData.defaultProfile())

    private var cloudListenersJob: Job? = null
    private var connectivityCallback: ConnectivityManager.NetworkCallback? = null

    private val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        val user = firebaseAuth.currentUser
        _currentUser.value = user
        if (user != null && user.uid.isNotBlank()) {
            startCloudListeners()
        } else {
            stopCloudListeners()
        }
    }

    init {
        seedDatabaseIfNeeded()
        registerNetworkCallback(application)
        auth.addAuthStateListener(authListener)
        if (auth.currentUser != null) {
            startCloudListeners()
        }
        if (_isOnline.value) {
            refreshWeatherAndSea(silent = true)
            refreshLiveNews(customQuery = "", silent = true)
            refreshRealJobs(customQuery = "", silent = true)
            fetchRealLandmarkPhotos()
        }
    }

    override fun onCleared() {
        auth.removeAuthStateListener(authListener)
        stopCloudListeners()
        val cm = getApplication<Application>().getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        connectivityCallback?.let { runCatching { cm?.unregisterNetworkCallback(it) } }
        super.onCleared()
    }

    private fun seedDatabaseIfNeeded() {
        viewModelScope.launch {
            val prefs = getApplication<Application>().getSharedPreferences("primogenita_seed_prefs", Context.MODE_PRIVATE)
            val seededVersion = prefs.getInt("seed_catalog_version", 1)
            if (dao.countBusinesses() == 0) {
                dao.insertBusinesses(CumanaSeedData.businesses())
                dao.insertNews(CumanaSeedData.news())
                dao.insertJobs(CumanaSeedData.jobs())
                dao.insertCommunityPosts(CumanaSeedData.communityPosts())
                dao.insertEmergencies(CumanaSeedData.emergencies())
                dao.insertTransitRoutes(CumanaSeedData.transitRoutes())
                dao.insertClassifieds(CumanaSeedData.classifieds())
                dao.saveProfile(CumanaSeedData.defaultProfile())
                prefs.edit().putInt("seed_catalog_version", 4).apply()
            } else if (seededVersion < 4) {
                // Upsert the expanded Cumaná landmark catalog, verified SOS numbers and credited news without deleting user businesses
                dao.insertBusinesses(CumanaSeedData.businesses())
                dao.insertBeaches(CumanaSeedData.beaches())
                dao.insertEmergencies(CumanaSeedData.emergencies())
                dao.insertNews(CumanaSeedData.news())
                prefs.edit().putInt("seed_catalog_version", 4).apply()
            }
            if (dao.observeWeather().firstOrNull() == null) {
                dao.saveWeather(CumanaSeedData.defaultWeather())
            }
            if (dao.observeBeaches().firstOrNull().isNullOrEmpty()) {
                dao.insertBeaches(CumanaSeedData.beaches())
            }
            if (dao.observeSectorSchedules().firstOrNull().isNullOrEmpty()) {
                dao.insertSectorSchedules(CumanaSeedData.sectorSchedules())
            }
            // Purge any legacy fake seeded community posts from older installs
            dao.deleteLegacySeedCommunityPosts()
        }
    }

    private fun registerNetworkCallback(context: Context) {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                val wasOffline = !_isOnline.value
                _isOnline.value = true
                if (wasOffline && _heroPhotoUrl.value.isBlank()) {
                    fetchRealLandmarkPhotos()
                }
            }

            override fun onLost(network: Network) {
                _isOnline.value = checkOnline(context)
            }
        }
        connectivityCallback = callback
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        runCatching { cm.registerNetworkCallback(request, callback) }
    }

    private fun checkOnline(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val active = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(active) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun startCloudListeners() {
        cloudListenersJob?.cancel()
        _cloudError.value = null
        cloudListenersJob = viewModelScope.launch {
            launch {
                cloudRepo.observeBusinesses()
                    .catch { error ->
                        val fsErr = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (fsErr == null && error is CancellationException) throw error
                    }
                    .collect { cloudBiz ->
                        if (cloudBiz.isNotEmpty()) {
                            val localById = businesses.value.associateBy { it.id }
                            val mapped = cloudBiz.map { cb ->
                                val existing = localById[cb.id]
                                BusinessEntity(
                                    id = cb.id,
                                    ownerId = cb.ownerId,
                                    name = cb.name,
                                    category = cb.category,
                                    sector = cb.sector,
                                    address = cb.address,
                                    lat = cb.lat,
                                    lng = cb.lng,
                                    hoursSummary = cb.hoursSummary,
                                    weeklyHours = cb.weeklyHours,
                                    openNow = cb.openNow,
                                    onDuty = cb.onDuty,
                                    whatsapp = cb.whatsapp,
                                    phone = cb.phone,
                                    paymentMethods = cb.paymentMethods,
                                    pagoMovilData = cb.pagoMovilData.orEmpty(),
                                    catalogPreview = cb.catalogPreview.orEmpty(),
                                    description = cb.description,
                                    rating = existing?.rating ?: 5.0f,
                                    reviewCount = existing?.reviewCount ?: 0,
                                    featured = existing?.featured ?: false,
                                    favorite = existing?.favorite ?: false,
                                    imageKey = existing?.imageKey ?: "",
                                    photoUrl = cb.photoUrl.orEmpty().ifBlank { existing?.photoUrl.orEmpty() }
                                )
                            }
                            dao.insertBusinesses(mapped)
                        }
                    }
            }
            launch {
                cloudRepo.observeSectorSchedules()
                    .catch { error ->
                        val fsErr = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (fsErr == null && error is CancellationException) throw error
                    }
                    .collect { cloudSchedules ->
                        if (cloudSchedules.isNotEmpty()) {
                            val entities = cloudSchedules.map { cs ->
                                SectorScheduleEntity(
                                    sectorId = cs.id,
                                    sectorName = cs.sectorName,
                                    waterStatus = cs.waterStatus,
                                    waterNote = cs.waterNote,
                                    powerStatus = cs.powerStatus,
                                    powerNote = cs.powerNote,
                                    gasNote = cs.gasNote,
                                    reporterName = cs.reporterName,
                                    updatedLabel = formatRelative(cs.updatedAt?.toDate()?.time ?: System.currentTimeMillis())
                                )
                            }
                            dao.insertSectorSchedules(entities)
                        }
                    }
            }
            launch {
                cloudRepo.observeCommunityPosts()
                    .catch { error ->
                        val fsErr = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (fsErr == null && error is CancellationException) throw error
                        _cloudError.value = fsErr?.localizedMessage ?: error.localizedMessage
                    }
                    .collect { cloudPosts ->
                        val entities = cloudPosts.map { p ->
                            CommunityPostEntity(
                                id = p.id,
                                authorId = p.authorId,
                                authorName = p.authorName,
                                postType = p.postType,
                                sector = p.sector,
                                title = p.title,
                                body = p.body,
                                timeLabel = formatRelative(p.createdAt?.toDate()?.time ?: System.currentTimeMillis()),
                                likesCount = 0,
                                commentsCount = 0,
                                liked = false,
                                eventDate = p.eventDate.orEmpty(),
                                interested = false,
                                photoUri = "",
                                imageKey = "",
                                synced = true,
                                createdAtMillis = p.createdAt?.toDate()?.time ?: System.currentTimeMillis(),
                                photoDataUrl = p.photoDataUrl.orEmpty(),
                                authorPhotoDataUrl = p.authorPhotoDataUrl.orEmpty()
                            )
                        }
                        dao.clearCommunityPosts()
                        if (entities.isNotEmpty()) {
                            dao.insertCommunityPosts(entities)
                        }
                    }
            }
            launch {
                cloudRepo.observeReviews()
                    .catch { error ->
                        val fsErr = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (fsErr == null && error is CancellationException) throw error
                    }
                    .collect { reviews ->
                        _cloudReviews.value = reviews
                    }
            }
            launch {
                cloudRepo.observeClassifieds()
                    .catch { error ->
                        val fsErr = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (fsErr == null && error is CancellationException) throw error
                    }
                    .collect { ads ->
                        if (ads.isNotEmpty()) {
                            val entities = ads.map { ad ->
                                ClassifiedEntity(
                                    id = ad.id,
                                    ownerId = ad.ownerId,
                                    ownerName = ad.ownerName,
                                    category = ad.category,
                                    title = ad.title,
                                    description = ad.description,
                                    priceRef = ad.priceRef,
                                    sector = ad.sector,
                                    whatsapp = ad.whatsapp,
                                    synced = true,
                                    createdAtMillis = ad.createdAt?.toDate()?.time ?: System.currentTimeMillis()
                                )
                            }
                            dao.insertClassifieds(entities)
                        }
                    }
            }
            launch {
                cloudRepo.observeNewsReactions()
                    .catch { error ->
                        val fsErr = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (fsErr == null && error is CancellationException) throw error
                    }
                    .collect { reactions ->
                        _newsReactions.value = reactions
                    }
            }
            launch {
                cloudRepo.observeNewsComments()
                    .catch { error ->
                        val fsErr = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (fsErr == null && error is CancellationException) throw error
                    }
                    .collect { comments ->
                        _newsComments.value = comments
                    }
            }
            launch {
                cloudRepo.observeCommunityReactions()
                    .catch { error ->
                        val fsErr = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (fsErr == null && error is CancellationException) throw error
                    }
                    .collect { reactions ->
                        _communityReactions.value = reactions
                    }
            }
        }
    }

    private fun stopCloudListeners() {
        cloudListenersJob?.cancel()
        cloudListenersJob = null
        _cloudReviews.value = emptyList()
        _newsReactions.value = emptyList()
        _newsComments.value = emptyList()
        _communityReactions.value = emptyList()
    }

    // --- Live Internet API Actions (No API key) ---

    fun searchOsmPlaces(query: String) {
        val clean = query.trim()
        if (clean.length < 2) {
            _osmSearchResults.value = emptyList()
            return
        }
        viewModelScope.launch {
            _isSearchingOsm.value = true
            val result = LiveCumanaApis.searchOsmPlaces(clean)
            result.onSuccess { list ->
                _osmSearchResults.value = list
                if (list.isEmpty()) {
                    notify("Sin nuevos lugares en OpenStreetMap para \"$clean\"")
                } else {
                    notify("${list.size} lugares encontrados en Cumaná")
                }
            }.onFailure {
                notify("Sin conexión · Resultados locales")
            }
            _isSearchingOsm.value = false
        }
    }

    fun clearOsmSearch() {
        _osmSearchResults.value = emptyList()
    }

    fun refreshLiveNews(customQuery: String = "", silent: Boolean = false) {
        viewModelScope.launch {
            _isRefreshingNews.value = true
            val result = LiveCumanaApis.fetchCumanaNewsRss(customQuery)
            result.onSuccess { list ->
                if (list.isNotEmpty()) {
                    if (customQuery.isBlank()) {
                        dao.clearRssNews()
                    }
                    val entities = list.mapIndexed { index, item ->
                        NewsEntity(
                            id = item.id,
                            title = item.title,
                            summary = item.summary,
                            body = "${item.summary}\n\nFuente: ${item.source}",
                            category = item.category,
                            sector = "Cumaná · Sucre",
                            timeLabel = item.publishedLabel,
                            urgent = item.urgent,
                            imageKey = if (index == 0) "hero" else if (item.category == "CULTURA") "historic" else "",
                            sortOrder = -100 + index,
                            source = item.source,
                            linkUrl = item.linkUrl,
                            videoUrl = item.videoUrl,
                            imageUrl = item.imageUrl
                        )
                    }
                    dao.insertNews(entities)
                    if (!silent) {
                        val videoCount = entities.count { it.videoUrl.isNotBlank() }
                        val extra = if (videoCount > 0) " ($videoCount con video)" else ""
                        notify("${entities.size} noticias reales guardadas$extra")
                    }
                } else if (!silent) {
                    notify("No se encontraron noticias recientes para esa búsqueda")
                }
            }.onFailure {
                if (!silent) {
                    notify("Sin conexión · Caché activo")
                }
            }
            _isRefreshingNews.value = false
        }
    }

    fun refreshRealJobs(customQuery: String = "", silent: Boolean = false) {
        viewModelScope.launch {
            _isRefreshingJobs.value = true
            val result = LiveCumanaApis.fetchRealJobsRss(customQuery)
            result.onSuccess { list ->
                if (list.isNotEmpty()) {
                    if (customQuery.isBlank()) {
                        dao.clearWebJobs()
                    }
                    val entities = list.mapIndexed { index, wj ->
                        JobEntity(
                            id = wj.id,
                            title = wj.title,
                            company = wj.company,
                            sector = wj.sector,
                            neighborhood = "Cumaná · Sucre",
                            modality = "Portal web",
                            salaryRef = "Ver oferta",
                            description = wj.description,
                            requirements = "Publicado en ${wj.sourcePortal} (${wj.publishedLabel}). Toca \"Ver oferta real\" para postularte.",
                            whatsapp = "",
                            featured = wj.sourcePortal.equals("Computrabajo", ignoreCase = true),
                            applied = false,
                            sortOrder = -100 + index,
                            sourcePortal = wj.sourcePortal,
                            applyUrl = wj.applyUrl,
                            publishedLabel = wj.publishedLabel,
                            isWebListing = true
                        )
                    }
                    dao.insertJobs(entities)
                    if (!silent) {
                        notify("${entities.size} ofertas reales encontradas en portales")
                    }
                } else if (!silent) {
                    notify("No aparecieron nuevas ofertas en RSS · Usa los accesos directos a Computrabajo y más")
                }
            }.onFailure {
                if (!silent) {
                    notify("Sin conexión · Caché activo")
                }
            }
            _isRefreshingJobs.value = false
        }
    }

    fun toggleNewsLike(news: NewsEntity) {
        val uid = _currentUser.value?.uid
        if (uid == null) {
            val nextLiked = !news.liked
            val nextCount = (news.likesCount + if (nextLiked) 1 else -1).coerceAtLeast(0)
            viewModelScope.launch {
                dao.updateNewsLikeLocal(news.id, nextLiked, nextCount)
                notify("Like guardado localmente · Inicia sesión con Google para sincronizar")
            }
            return
        }
        val alreadyLiked = _newsReactions.value.any { it.newsId == news.id && it.authorId == uid }
        val nextLiked = !alreadyLiked
        viewModelScope.launch {
            val res = cloudRepo.toggleNewsLike(news.id, nextLiked)
            if (res.isFailure) {
                notify("No se pudo actualizar el like. Revisa tu conexión.")
            }
        }
    }

    fun submitNewsComment(newsId: String, comment: String) {
        val clean = comment.trim()
        if (clean.length < 2) {
            notify("Escribe un comentario de al menos 2 caracteres")
            return
        }
        if (_currentUser.value == null) {
            notify("Inicia sesión con Google para comentar en tiempo real")
            return
        }
        val authorName = _currentUser.value?.displayName ?: profile.value.displayName
        viewModelScope.launch {
            val res = cloudRepo.publishNewsComment(newsId, authorName, clean)
            if (res.isSuccess) {
                notify("Comentario publicado en la noticia")
            } else {
                notify("No se pudo publicar el comentario. Revisa tu conexión.")
            }
        }
    }

    fun deleteNewsComment(commentId: String) {
        viewModelScope.launch {
            val res = cloudRepo.deleteNewsComment(commentId)
            if (res.isSuccess) {
                notify("Comentario eliminado")
            } else {
                notify("No se pudo eliminar el comentario")
            }
        }
    }

    fun refreshWeatherAndSea(silent: Boolean = false) {
        viewModelScope.launch {
            _isRefreshingWeather.value = true
            val res = LiveCumanaApis.fetchWeatherAndSea()
            res.onSuccess { w ->
                dao.saveWeather(
                    WeatherCacheEntity(
                        id = 1,
                        tempC = w.tempC,
                        feelsLikeC = w.feelsLikeC,
                        humidityPct = w.humidityPct,
                        windKmh = w.windKmh,
                        uvIndex = w.uvIndex,
                        rainChancePct = w.rainChancePct,
                        maxTempC = w.maxTempC,
                        minTempC = w.minTempC,
                        conditionLabel = w.conditionLabel,
                        waveHeightM = w.waveHeightM,
                        seaTempC = w.seaTempC,
                        seaConditionLabel = w.seaConditionLabel,
                        updatedLabel = "Actualizado ${currentTimeLabel()}"
                    )
                )
                if (!silent) notify("Clima y mar de Cumaná actualizados")
            }.onFailure {
                if (!silent) notify("Sin conexión · Caché activo")
            }
            _isRefreshingWeather.value = false
        }
    }

    private fun fetchRealLandmarkPhotos() {
        viewModelScope.launch {
            val heroUrl = LiveCumanaApis.fetchWikimediaPhotoUrl(CumanaSeedData.heroPhotoQuery())
            if (!heroUrl.isNullOrBlank()) {
                _heroPhotoUrl.value = heroUrl
                dao.updateNewsImage("news_1", heroUrl)
            }
            CumanaSeedData.landmarkPhotoQueries().forEach { (id, term) ->
                val url = LiveCumanaApis.fetchWikimediaPhotoUrl(term)
                if (!url.isNullOrBlank()) {
                    dao.updateBusinessPhoto(id, url)
                    if (id == "biz_santa_ines") dao.updateNewsImage("news_2", url)
                    if (id == "biz_playa_san_luis") dao.updateNewsImage("news_4", url)
                }
            }
            CumanaSeedData.beachPhotoQueries().forEach { (id, term) ->
                val url = LiveCumanaApis.fetchWikimediaPhotoUrl(term)
                if (!url.isNullOrBlank()) {
                    dao.updateBeachPhoto(id, url)
                }
            }
        }
    }

    // --- Navigation & Sheet Controls ---

    fun selectTab(tab: MainTab) {
        _currentTab.value = tab
    }

    fun focusLocationOnMap(lat: Double, lng: Double, businessId: String = "") {
        val (safeLat, safeLng) = CumanaGeo.clampToSucre(lat, lng)
        _mapFocusCoords.value = Triple(safeLat, safeLng, businessId)
        _currentTab.value = MainTab.MAP
    }

    fun consumeMapFocus() {
        _mapFocusCoords.value = null
    }

    fun openBusinessDetail(business: BusinessEntity?) {
        _selectedBusiness.value = business
    }

    fun openBusinessEditor(existing: BusinessEntity? = null, prefillOsm: OsmPlaceResult? = null) {
        _editingBusiness.value = existing
        _prefillOsmPlace.value = prefillOsm
        _showBusinessEditor.value = true
    }

    fun closeBusinessEditor() {
        _showBusinessEditor.value = false
        _editingBusiness.value = null
        _prefillOsmPlace.value = null
    }

    fun openServicesHub(section: ServiceHubSection = ServiceHubSection.EMERGENCY) {
        _servicesSection.value = section
        _showServicesHub.value = true
    }

    fun closeServicesHub() {
        _showServicesHub.value = false
    }

    fun setServicesSection(section: ServiceHubSection) {
        _servicesSection.value = section
    }

    fun setShowProfileSheet(show: Boolean) {
        _showProfileSheet.value = show
    }

    fun notify(message: String) {
        viewModelScope.launch { _snackbarEvents.emit(message) }
    }

    fun distanceTo(lat: Double, lng: Double): Double {
        return DeviceActions.distanceKm(_userLat.value, _userLng.value, lat, lng)
    }

    // --- Business CRUD (Local Room + Cloud Firestore) ---

    fun saveBusiness(
        existingId: String?,
        name: String,
        category: String,
        sector: String,
        address: String,
        lat: Double,
        lng: Double,
        hoursSummary: String,
        weeklyHours: String,
        openNow: Boolean,
        onDuty: Boolean,
        whatsapp: String,
        phone: String,
        paymentMethods: String,
        pagoMovilData: String,
        catalogPreview: String,
        description: String,
        photoUrl: String
    ) {
        val cleanName = name.trim()
        val cleanAddress = address.trim()
        val cleanDesc = description.trim().ifBlank { "Comercio registrado en Primogénita, Cumaná." }
        if (cleanName.length < 2 || cleanAddress.length < 2) {
            notify("Ingresa nombre y dirección del negocio")
            return
        }
        val uid = _currentUser.value?.uid ?: "local_owner"
        val id = existingId?.takeIf { it.isNotBlank() } ?: "biz_${System.currentTimeMillis()}"
        val isCreating = existingId.isNullOrBlank()
        val prev = businesses.value.firstOrNull { it.id == id }
        val ownerId = if (isCreating || prev?.ownerId == "local_owner" || prev?.ownerId == "seed") uid else (prev?.ownerId ?: uid)

        val (safeLat, safeLng) = CumanaGeo.clampToSucre(lat, lng)
        val entity = BusinessEntity(
            id = id,
            ownerId = ownerId,
            name = cleanName,
            category = category,
            sector = sector.trim().ifBlank { "Centro" },
            address = cleanAddress,
            lat = safeLat,
            lng = safeLng,
            hoursSummary = hoursSummary.trim().ifBlank { "Abierto hoy" },
            weeklyHours = weeklyHours.trim().ifBlank { "Lun–Sáb: 8:00 a. m. – 6:00 p. m." },
            openNow = openNow,
            onDuty = onDuty,
            whatsapp = whatsapp.trim(),
            phone = phone.trim(),
            paymentMethods = paymentMethods.trim().ifBlank { "Pago Móvil,Efectivo" },
            pagoMovilData = pagoMovilData.trim(),
            catalogPreview = catalogPreview.trim(),
            description = cleanDesc,
            rating = prev?.rating ?: 5.0f,
            reviewCount = prev?.reviewCount ?: 0,
            featured = prev?.featured ?: false,
            favorite = prev?.favorite ?: false,
            imageKey = prev?.imageKey ?: "",
            photoUrl = photoUrl.trim()
        )

        viewModelScope.launch {
            dao.upsertBusiness(entity)
            _selectedBusiness.value = entity
            var synced = false
            if (_currentUser.value != null && ownerId == _currentUser.value?.uid) {
                val res = cloudRepo.upsertBusiness(
                    businessId = entity.id,
                    isNew = isCreating || prev?.ownerId == "local_owner",
                    name = entity.name,
                    category = entity.category,
                    sector = entity.sector,
                    address = entity.address,
                    lat = entity.lat,
                    lng = entity.lng,
                    hoursSummary = entity.hoursSummary,
                    weeklyHours = entity.weeklyHours,
                    openNow = entity.openNow,
                    onDuty = entity.onDuty,
                    whatsapp = entity.whatsapp,
                    phone = entity.phone,
                    paymentMethods = entity.paymentMethods,
                    pagoMovilData = entity.pagoMovilData,
                    catalogPreview = entity.catalogPreview,
                    description = entity.description,
                    photoUrl = entity.photoUrl.takeIf { it.startsWith("https://") }
                )
                synced = res.isSuccess
            }
            closeBusinessEditor()
            notify(
                if (synced) "Negocio guardado y publicado en Cumaná"
                else "Negocio guardado en el dispositivo (inicia sesión para sincronizar)"
            )
        }
    }

    fun deleteBusiness(business: BusinessEntity) {
        viewModelScope.launch {
            dao.deleteBusinessById(business.id)
            if (_selectedBusiness.value?.id == business.id) {
                _selectedBusiness.value = null
            }
            if (_currentUser.value != null && business.ownerId == _currentUser.value?.uid) {
                cloudRepo.deleteBusiness(business.id)
            }
            closeBusinessEditor()
            notify("Negocio eliminado")
        }
    }

    fun canEditBusiness(business: BusinessEntity): Boolean {
        val uid = _currentUser.value?.uid
        return business.ownerId == "local_owner" || (uid != null && business.ownerId == uid)
    }

    // --- Sector Utility Schedules (Water, Power, Gas) ---

    fun updateSectorSchedule(
        sectorId: String,
        sectorName: String,
        waterStatus: String,
        waterNote: String,
        powerStatus: String,
        powerNote: String,
        gasNote: String
    ) {
        val reporterName = _currentUser.value?.displayName ?: profile.value.displayName
        val local = SectorScheduleEntity(
            sectorId = sectorId,
            sectorName = sectorName,
            waterStatus = waterStatus,
            waterNote = waterNote.trim(),
            powerStatus = powerStatus,
            powerNote = powerNote.trim(),
            gasNote = gasNote.trim(),
            reporterName = reporterName,
            updatedLabel = "Hoy · ${currentTimeLabel()}"
        )
        viewModelScope.launch {
            dao.upsertSectorSchedule(local)
            if (_currentUser.value != null) {
                val res = cloudRepo.updateSectorSchedule(
                    sectorId = sectorId,
                    sectorName = sectorName,
                    waterStatus = waterStatus,
                    waterNote = waterNote,
                    powerStatus = powerStatus,
                    powerNote = powerNote,
                    gasNote = gasNote,
                    reporterName = reporterName
                )
                if (res.isSuccess) {
                    notify("Reporte de $sectorName publicado para toda la comunidad")
                } else {
                    notify("Reporte guardado localmente")
                }
            } else {
                notify("Reporte guardado en modo offline · Inicia sesión para compartir")
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun fetchCurrentLocation() {
        val context = getApplication<Application>()
        val client = LocationServices.getFusedLocationProviderClient(context)
        client.lastLocation
            .addOnSuccessListener { location ->
                if (location != null) {
                    if (CumanaGeo.isInsideSucre(location.latitude, location.longitude)) {
                        _userLat.value = location.latitude
                        _userLng.value = location.longitude
                        _usingGps.value = true
                        notify("Distancias actualizadas con tu GPS")
                    } else {
                        _userLat.value = CumanaGeo.DEFAULT_LAT
                        _userLng.value = CumanaGeo.DEFAULT_LNG
                        _usingGps.value = false
                        notify("Tu GPS está fuera del estado Sucre · Usando Cumaná")
                    }
                } else {
                    _usingGps.value = false
                    notify("GPS sin fijación reciente · Usando Plaza Bolívar")
                }
            }
            .addOnFailureListener {
                _usingGps.value = false
                notify("Usando Plaza Bolívar de Cumaná como referencia")
            }
    }

    fun toggleBusinessFavorite(business: BusinessEntity) {
        val next = !business.favorite
        viewModelScope.launch {
            dao.setBusinessFavorite(business.id, next)
            _selectedBusiness.value = _selectedBusiness.value?.let {
                if (it.id == business.id) it.copy(favorite = next) else it
            }
            if (_currentUser.value != null) {
                cloudRepo.setFavorite(business.id, "BUSINESS", next)
            }
            notify(if (next) "Guardado para consulta offline" else "Quitado de favoritos")
        }
    }

    fun applyQuickToJob(job: JobEntity) {
        val p = profile.value
        val applicantName = _currentUser.value?.displayName ?: p.displayName
        viewModelScope.launch {
            dao.setJobApplied(job.id, true)
            if (_currentUser.value != null) {
                val result = cloudRepo.submitJobApplication(
                    jobId = job.id,
                    jobTitle = job.title,
                    companyName = job.company,
                    applicantName = applicantName,
                    applicantPhone = p.phone.ifBlank { "Por confirmar" },
                    summary = p.bio.ifBlank { "Interesado en ${job.title} en Cumaná." }
                )
                if (result.isSuccess) {
                    notify("Postulación guardada y sincronizada")
                } else {
                    notify("Postulación guardada en modo offline")
                }
            } else {
                notify("Postulación registrada localmente (inicia sesión para sincronizar)")
            }
        }
    }

    fun togglePostLike(post: CommunityPostEntity) {
        val uid = _currentUser.value?.uid
        if (uid == null) {
            notify("Inicia sesión con Google para dar me gusta en la comunidad")
            return
        }
        val alreadyLiked = _communityReactions.value.any { it.postId == post.id && it.authorId == uid }
        val nextLiked = !alreadyLiked
        viewModelScope.launch {
            val res = cloudRepo.toggleCommunityLike(post.id, nextLiked)
            if (res.isFailure) {
                notify("No se pudo actualizar el me gusta. Revisa tu conexión.")
            }
        }
    }

    fun deleteCommunityPost(post: CommunityPostEntity) {
        val uid = _currentUser.value?.uid
        if (uid == null || post.authorId != uid) {
            notify("Solo el autor puede eliminar esta publicación")
            return
        }
        viewModelScope.launch {
            val res = cloudRepo.deleteCommunityPost(post.id)
            if (res.isSuccess) {
                dao.deleteCommunityPostById(post.id)
                notify("Publicación eliminada para toda la comunidad")
            } else {
                notify("No se pudo eliminar la publicación. Revisa tu conexión.")
            }
        }
    }

    fun toggleEventInterest(post: CommunityPostEntity) {
        val next = !post.interested
        viewModelScope.launch {
            dao.updateEventInterest(post.id, next)
            if (_currentUser.value != null) {
                cloudRepo.setFavorite(post.id, "EVENT", next)
            }
            notify(if (next) "Evento guardado en tu agenda offline" else "Quitado de tu agenda")
        }
    }

    fun publishCommunityPost(
        postType: String,
        sector: String,
        title: String,
        body: String,
        eventDate: String,
        photoUri: String,
        authorPhotoDataUrl: String? = null
    ) {
        val cleanTitle = title.trim()
        val cleanBody = body.trim()
        if (cleanTitle.length < 3 || cleanBody.length < 3) {
            notify("Escribe un título y mensaje de al menos 3 caracteres")
            return
        }
        val user = _currentUser.value
        if (user == null) {
            notify("Inicia sesión con Google para publicar en la comunidad")
            return
        }
        val authorName = user.displayName?.takeIf { it.isNotBlank() } ?: profile.value.displayName
        val postId = "post_${System.currentTimeMillis()}"
        viewModelScope.launch {
            val photoDataUrl = if (photoUri.isNotBlank()) {
                ImageCompressionHelper.compressUriToDataUrl(getApplication(), Uri.parse(photoUri)).getOrElse {
                    notify(it.localizedMessage ?: "No se pudo procesar la imagen")
                    return@launch
                }
            } else {
                null
            }
            val res = cloudRepo.publishCommunityPost(
                postId = postId,
                authorName = authorName,
                postType = postType,
                sector = sector,
                title = cleanTitle,
                body = cleanBody,
                eventDate = eventDate.ifBlank { null },
                photoDataUrl = photoDataUrl,
                authorPhotoDataUrl = authorPhotoDataUrl
            )
            if (res.isSuccess) {
                dao.upsertCommunityPost(
                    CommunityPostEntity(
                        id = postId,
                        authorId = user.uid,
                        authorName = authorName,
                        postType = postType,
                        sector = sector,
                        title = cleanTitle,
                        body = cleanBody,
                        timeLabel = "Ahora",
                        likesCount = 0,
                        commentsCount = 0,
                        liked = false,
                        eventDate = eventDate,
                        interested = postType == "EVENTO",
                        photoUri = photoUri,
                        imageKey = "",
                        synced = true,
                        createdAtMillis = System.currentTimeMillis(),
                        photoDataUrl = photoDataUrl.orEmpty(),
                        authorPhotoDataUrl = authorPhotoDataUrl.orEmpty()
                    )
                )
                notify("Publicación guardada en la nube y visible para todos")
            } else {
                notify("No se pudo publicar en la base de datos. Revisa tu conexión.")
            }
        }
    }

    fun submitReview(businessId: String, rating: Int, comment: String) {
        val clean = comment.trim()
        if (clean.length < 3) {
            notify("Escribe un comentario de al menos 3 caracteres")
            return
        }
        if (_currentUser.value == null) {
            notify("Inicia sesión con Google para enviar reseñas")
            return
        }
        val authorName = _currentUser.value?.displayName ?: profile.value.displayName
        viewModelScope.launch {
            val res = cloudRepo.publishBusinessReview(businessId, authorName, rating, clean)
            if (res.isSuccess) {
                notify("Reseña publicada en la nube")
            } else {
                notify("No se pudo publicar la reseña. Revisa tu conexión.")
            }
        }
    }

    fun publishClassifiedAd(
        category: String,
        title: String,
        description: String,
        priceRef: String,
        sector: String,
        whatsapp: String
    ) {
        if (title.trim().length < 3 || description.trim().length < 3 || whatsapp.filter { it.isDigit() }.length < 7) {
            notify("Completa título, descripción y WhatsApp válido")
            return
        }
        val uid = _currentUser.value?.uid ?: "local_user"
        val ownerName = _currentUser.value?.displayName ?: profile.value.displayName
        val adId = "ad_${System.currentTimeMillis()}"
        viewModelScope.launch {
            var synced = false
            if (_currentUser.value != null) {
                val res = cloudRepo.publishClassifiedAd(
                    adId = adId,
                    ownerName = ownerName,
                    category = category,
                    title = title.trim(),
                    description = description.trim(),
                    priceRef = priceRef.trim().ifBlank { "Consultar" },
                    sector = sector.trim().ifBlank { "Centro" },
                    whatsapp = whatsapp.trim()
                )
                synced = res.isSuccess
            }
            dao.upsertClassified(
                ClassifiedEntity(
                    id = adId,
                    ownerId = uid,
                    ownerName = ownerName,
                    category = category,
                    title = title.trim(),
                    description = description.trim(),
                    priceRef = priceRef.trim().ifBlank { "Consultar" },
                    sector = sector.trim().ifBlank { "Centro" },
                    whatsapp = whatsapp.trim(),
                    synced = synced,
                    createdAtMillis = System.currentTimeMillis()
                )
            )
            notify(if (synced) "Clasificado publicado en la nube" else "Clasificado guardado localmente")
        }
    }

    fun saveProfile(
        displayName: String,
        trade: String,
        phone: String,
        bio: String,
        exchangeRate: Double,
        euroRate: Double
    ) {
        val current = profile.value
        val updated = current.copy(
            displayName = displayName.trim().ifBlank { "Vecino Cumanés" },
            trade = trade.trim(),
            phone = phone.trim(),
            bio = bio.trim(),
            exchangeRate = exchangeRate.coerceIn(0.1, 99999.0),
            euroRate = euroRate.coerceIn(0.1, 99999.0),
            lastSyncLabel = currentTimeLabel()
        )
        viewModelScope.launch {
            dao.saveProfile(updated)
            if (_currentUser.value != null) {
                cloudRepo.saveUserProfile(
                    displayName = updated.displayName,
                    trade = updated.trade,
                    phone = updated.phone,
                    bio = updated.bio,
                    exchangeRate = updated.exchangeRate
                )
            }
            notify("Perfil y CV rápido guardados")
        }
    }

    fun updateExchangeRates(usdRate: Double, eurRate: Double) {
        val current = profile.value
        viewModelScope.launch {
            dao.saveProfile(
                current.copy(
                    exchangeRate = usdRate.coerceIn(0.1, 99999.0),
                    euroRate = eurRate.coerceIn(0.1, 99999.0)
                )
            )
            notify("Tasa referencial actualizada en modo offline")
        }
    }

    fun updateAlertPreference(category: String, enabled: Boolean) {
        val current = profile.value
        val updated = when (category) {
            "SERVICIOS" -> current.copy(alertsServicios = enabled)
            "TRAFICO" -> current.copy(alertsTrafico = enabled)
            "CULTURA" -> current.copy(alertsCultura = enabled)
            "COMUNIDAD" -> current.copy(alertsComunidad = enabled)
            else -> current
        }
        viewModelScope.launch { dao.saveProfile(updated) }
    }

    fun syncNow() {
        viewModelScope.launch {
            _isSyncing.value = true
            val current = profile.value
            if (_isOnline.value) {
                refreshWeatherAndSea(silent = true)
                refreshLiveNews(customQuery = "", silent = true)
                refreshRealJobs(customQuery = "", silent = true)
                fetchRealLandmarkPhotos()
            }
            if (_currentUser.value != null && _isOnline.value) {
                startCloudListeners()
                dao.saveProfile(current.copy(lastSyncLabel = "Sincronizado ${currentTimeLabel()}"))
                notify("Datos y noticias sincronizados")
            } else {
                dao.saveProfile(current.copy(lastSyncLabel = "Caché local ${currentTimeLabel()}"))
                notify(
                    if (_isOnline.value) "Clima, fotos y noticias actualizados"
                    else "Sin conexión · Mostrando datos offline guardados"
                )
            }
            _isSyncing.value = false
        }
    }

    private fun currentTimeLabel(): String {
        return SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
    }

    private fun formatRelative(millis: Long): String {
        val diffMin = ((System.currentTimeMillis() - millis) / 60_000L).coerceAtLeast(0L)
        return when {
            diffMin < 2 -> "Ahora"
            diffMin < 60 -> "Hace $diffMin min"
            diffMin < 1440 -> "Hace ${diffMin / 60} h"
            else -> "Hace ${diffMin / 1440} d"
        }
    }
}
