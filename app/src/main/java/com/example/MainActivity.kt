package com.example

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.cloud.attemptAutoSignIn
import com.example.data.local.CumanaTourData
import com.example.ui.components.AlertsSheet
import com.example.ui.components.BusinessDetailSheet
import com.example.ui.components.BusinessEditorSheet
import com.example.ui.components.ChatInboxSheet
import com.example.ui.components.CommunityCommentsSheet
import com.example.ui.components.ModerationSheet
import com.example.ui.components.PrimogenitaTopBar
import com.example.ui.components.ProfileSheet
import com.example.ui.components.PublicProfileSheet
import com.example.ui.components.ReportContentDialog
import com.example.ui.components.ServicesExpansionState
import com.example.ui.components.ServicesHubSheet
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CommunityScreen
import com.example.ui.screens.DirectoryScreen
import com.example.ui.screens.JobsScreen
import com.example.ui.screens.MapScreen
import com.example.ui.screens.MarketScreen
import com.example.ui.screens.NewsScreen
import com.example.ui.screens.TourismScreen
import com.example.ui.state.ExpansionViewModel
import com.example.ui.state.MainTab
import com.example.ui.state.PrimogenitaViewModel
import com.example.ui.state.ServiceHubSection
import com.example.ui.theme.ChickYellow
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.PrimogenitaTheme
import com.example.util.AlertNotificationHelper
import com.example.util.AppPreferences
import com.example.util.DeviceActions
import com.example.util.configureAppCheck
import com.example.ui.state.FeatureViewModel
import com.example.ui.state.SocialViewModel
import com.example.ui.components.AppUpdateDialog
import com.example.ui.components.FirstLaunchLanguageDialog
import com.example.ui.components.FriendsAndWallSheet
import com.example.ui.components.GlobalSearchSheet
import com.example.ui.components.AiTouristGuideSheet
import com.example.ui.components.ReelsSheet
import com.example.util.AppUiStrings
import com.example.util.AppUpdateHelper
import com.example.util.ImageCompressionHelper
import com.example.widget.PrimogenitaWidgetProvider
import kotlinx.coroutines.launch
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import androidx.compose.material3.MaterialTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        AppPreferences.init(this)
        com.example.util.BackgroundAlertsWorker.schedule(this)
        enableEdgeToEdge()
        setContent {
            val themeMode by AppPreferences.themeMode.collectAsStateWithLifecycle()
            val dataSaverEnabled by AppPreferences.dataSaverEnabled.collectAsStateWithLifecycle()
            val ultraLightModeEnabled by AppPreferences.ultraLightModeEnabled.collectAsStateWithLifecycle()
            val seniorModeEnabled by AppPreferences.seniorModeEnabled.collectAsStateWithLifecycle()
            PrimogenitaTheme(
                themeMode = themeMode,
                dataSaverEnabled = dataSaverEnabled,
                ultraLightModeEnabled = ultraLightModeEnabled,
                seniorModeEnabled = seniorModeEnabled
            ) {
                PrimogenitaRoot()
            }
        }
    }
}

@Composable
private fun PrimogenitaRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var authUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var authError by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            authUser = firebaseAuth.currentUser
            if (firebaseAuth.currentUser != null) {
                authError = null
            }
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (Firebase.auth.currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    authUser = Firebase.auth.currentUser
                    authError = null
                },
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    val signedInUser = authUser
    if (signedInUser == null) {
        AuthScreen(
            errorMessage = authError,
            onAuthSuccess = {
                authError = null
                authUser = Firebase.auth.currentUser
            },
            onAuthError = { msg -> authError = msg }
        )
    } else {
        key(signedInUser.uid) {
            val vm: PrimogenitaViewModel = viewModel(key = signedInUser.uid)
            val expVm: ExpansionViewModel = viewModel(key = "${signedInUser.uid}_exp")
            val featVm: FeatureViewModel = viewModel(key = "${signedInUser.uid}_feat")
            val socialVm: SocialViewModel = viewModel(key = "${signedInUser.uid}_social")
            PrimogenitaApp(viewModel = vm, expViewModel = expVm, featureViewModel = featVm, socialViewModel = socialVm)
        }
    }
}

private data class NavDestination(
    val tab: MainTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val MAIN_DESTINATIONS = listOf(
    NavDestination(MainTab.MAP, R.string.nav_map, Icons.Rounded.Map, Icons.Outlined.Map, "nav_map"),
    NavDestination(MainTab.DIRECTORY, R.string.nav_directory, Icons.Rounded.Storefront, Icons.Outlined.Storefront, "nav_directory"),
    NavDestination(MainTab.TOURISM, R.string.nav_tourism, Icons.Rounded.Explore, Icons.Outlined.Explore, "nav_tourism"),
    NavDestination(MainTab.MARKET, R.string.nav_market, Icons.Rounded.ShoppingBag, Icons.Outlined.ShoppingBag, "nav_market"),
    NavDestination(MainTab.NEWS, R.string.nav_news, Icons.Rounded.Newspaper, Icons.Outlined.Newspaper, "nav_news"),
    NavDestination(MainTab.JOBS, R.string.nav_jobs, Icons.Rounded.Work, Icons.Outlined.WorkOutline, "nav_jobs"),
    NavDestination(MainTab.COMMUNITY, R.string.nav_community, Icons.Rounded.Forum, Icons.Outlined.Forum, "nav_community")
)

@Composable
fun PrimogenitaApp(
    viewModel: PrimogenitaViewModel = viewModel(),
    expViewModel: ExpansionViewModel = viewModel(),
    featureViewModel: FeatureViewModel = viewModel(),
    socialViewModel: SocialViewModel = viewModel()
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val appScope = rememberCoroutineScope()

    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val businesses by viewModel.businesses.collectAsStateWithLifecycle()
    val newsItems by viewModel.newsItems.collectAsStateWithLifecycle()
    val jobs by viewModel.jobs.collectAsStateWithLifecycle()
    val communityPosts by viewModel.communityPosts.collectAsStateWithLifecycle()
    val communityReactions by viewModel.communityReactions.collectAsStateWithLifecycle()
    val emergencies by viewModel.emergencies.collectAsStateWithLifecycle()
    val transitRoutes by viewModel.transitRoutes.collectAsStateWithLifecycle()
    val classifieds by viewModel.classifieds.collectAsStateWithLifecycle()
    val weather by viewModel.weather.collectAsStateWithLifecycle()
    val beaches by viewModel.beaches.collectAsStateWithLifecycle()
    val sectorSchedules by viewModel.sectorSchedules.collectAsStateWithLifecycle()
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val cloudReviews by viewModel.cloudReviews.collectAsStateWithLifecycle()
    val newsReactions by viewModel.newsReactions.collectAsStateWithLifecycle()
    val newsComments by viewModel.newsComments.collectAsStateWithLifecycle()
    val heroPhotoUrl by viewModel.heroPhotoUrl.collectAsStateWithLifecycle()
    val selectedBusiness by viewModel.selectedBusiness.collectAsStateWithLifecycle()
    val showBusinessEditor by viewModel.showBusinessEditor.collectAsStateWithLifecycle()
    val editingBusiness by viewModel.editingBusiness.collectAsStateWithLifecycle()
    val prefillOsmPlace by viewModel.prefillOsmPlace.collectAsStateWithLifecycle()
    val osmSearchResults by viewModel.osmSearchResults.collectAsStateWithLifecycle()
    val isSearchingOsm by viewModel.isSearchingOsm.collectAsStateWithLifecycle()
    val isRefreshingNews by viewModel.isRefreshingNews.collectAsStateWithLifecycle()
    val isRefreshingJobs by viewModel.isRefreshingJobs.collectAsStateWithLifecycle()
    val isRefreshingWeather by viewModel.isRefreshingWeather.collectAsStateWithLifecycle()
    val showServicesHub by viewModel.showServicesHub.collectAsStateWithLifecycle()
    val servicesSection by viewModel.servicesSection.collectAsStateWithLifecycle()
    val showProfileSheet by viewModel.showProfileSheet.collectAsStateWithLifecycle()
    val isSyncing by viewModel.isSyncing.collectAsStateWithLifecycle()
    val userLat by viewModel.userLat.collectAsStateWithLifecycle()
    val userLng by viewModel.userLng.collectAsStateWithLifecycle()
    val usingGps by viewModel.usingGps.collectAsStateWithLifecycle()

    // Expansion states
    val bcvUsdRate by expViewModel.bcvUsdRate.collectAsStateWithLifecycle()
    val bcvEurRate by expViewModel.bcvEurRate.collectAsStateWithLifecycle()
    val bcvUpdatedLabel by expViewModel.bcvUpdatedLabel.collectAsStateWithLifecycle()
    val isRefreshingBcv by expViewModel.isRefreshingBcv.collectAsStateWithLifecycle()
    val priceReports by expViewModel.priceReports.collectAsStateWithLifecycle()
    val transitReports by expViewModel.transitReports.collectAsStateWithLifecycle()
    val stationReports by expViewModel.stationReports.collectAsStateWithLifecycle()
    val culturalEvents by expViewModel.culturalEvents.collectAsStateWithLifecycle()
    val businessPromotions by expViewModel.businessPromotions.collectAsStateWithLifecycle()
    val verifiedBusinessIds by expViewModel.verifiedBusinessIds.collectAsStateWithLifecycle()
    val chatThreads by expViewModel.chatThreads.collectAsStateWithLifecycle()
    val activeChat by expViewModel.activeChat.collectAsStateWithLifecycle()
    val activeMessages by expViewModel.activeMessages.collectAsStateWithLifecycle()
    val moderationReports by expViewModel.moderationReports.collectAsStateWithLifecycle()
    val visitedSpots by expViewModel.visitedSpots.collectAsStateWithLifecycle()
    val subscribedSectors by expViewModel.subscribedSectors.collectAsStateWithLifecycle()
    val alertTopics by expViewModel.alertTopics.collectAsStateWithLifecycle()
    val savedEventIds by expViewModel.savedEventIds.collectAsStateWithLifecycle()
    val alertFeed by expViewModel.alertFeed.collectAsStateWithLifecycle()
    val unreadAlertCount by expViewModel.unreadAlertCount.collectAsStateWithLifecycle()
    val showAlertsSheet by expViewModel.showAlertsSheet.collectAsStateWithLifecycle()
    val showInboxSheet by expViewModel.showInboxSheet.collectAsStateWithLifecycle()
    val showModerationSheet by expViewModel.showModerationSheet.collectAsStateWithLifecycle()
    val reportTarget by expViewModel.reportTarget.collectAsStateWithLifecycle()
    val activeTourStopIndex by expViewModel.activeTourStopIndex.collectAsStateWithLifecycle()
    val audioLanguage by expViewModel.audioLanguage.collectAsStateWithLifecycle()
    val mapFocusCoords by viewModel.mapFocusCoords.collectAsStateWithLifecycle()
    val isTourSpeaking by expViewModel.audioGuide.isSpeaking.collectAsStateWithLifecycle()
    val audioError by expViewModel.audioGuide.error.collectAsStateWithLifecycle()
    val publicProfiles by expViewModel.publicProfiles.collectAsStateWithLifecycle()
    val marketListings by expViewModel.marketListings.collectAsStateWithLifecycle()
    val communityComments by expViewModel.communityComments.collectAsStateWithLifecycle()
    val commentReactions by expViewModel.commentReactions.collectAsStateWithLifecycle()
    val globalChatMessages by expViewModel.globalChatMessages.collectAsStateWithLifecycle()
    val selectedPublicProfileUid by expViewModel.selectedPublicProfileUid.collectAsStateWithLifecycle()
    val activeCommentPost by expViewModel.activeCommentPost.collectAsStateWithLifecycle()
    val isUploadingAvatar by expViewModel.isUploadingAvatar.collectAsStateWithLifecycle()
    val isPublishingMarket by expViewModel.isPublishingMarket.collectAsStateWithLifecycle()
    val unreadChatCount by expViewModel.unreadChatCount.collectAsStateWithLifecycle()
    val isSendingGlobal by expViewModel.isSendingGlobal.collectAsStateWithLifecycle()
    val marketFavoriteIds by expViewModel.marketFavoriteIds.collectAsStateWithLifecycle()
    val marketRatings by expViewModel.marketRatings.collectAsStateWithLifecycle()
    val serviceHistory by expViewModel.serviceHistory.collectAsStateWithLifecycle()
    val boatReports by expViewModel.boatReports.collectAsStateWithLifecycle()
    val technicianAvailability by expViewModel.technicianAvailability.collectAsStateWithLifecycle()
    val isSendingChatMedia by expViewModel.isSendingChatMedia.collectAsStateWithLifecycle()
    val lostAndFoundItems by expViewModel.lostAndFound.collectAsStateWithLifecycle()
    val isPublishingLostFound by expViewModel.isPublishingLostFound.collectAsStateWithLifecycle()
    val trafficAlerts by expViewModel.trafficAlerts.collectAsStateWithLifecycle()
    val communityPolls by expViewModel.communityPolls.collectAsStateWithLifecycle()
    val pollVotes by expViewModel.pollVotes.collectAsStateWithLifecycle()
    val medicineReports by expViewModel.medicineReports.collectAsStateWithLifecycle()
    val beachReports by expViewModel.beachReports.collectAsStateWithLifecycle()
    val jobOffers by expViewModel.jobOffers.collectAsStateWithLifecycle()
    val isPublishingJobOffer by expViewModel.isPublishingJobOffer.collectAsStateWithLifecycle()

    val tourBookings by featureViewModel.tourBookings.collectAsStateWithLifecycle()
    val aiGuideTurns by featureViewModel.aiGuideTurns.collectAsStateWithLifecycle()
    val aiGuideState by featureViewModel.aiGuideState.collectAsStateWithLifecycle()
    val latestRelease by featureViewModel.latestRelease.collectAsStateWithLifecycle()
    val isCheckingUpdate by featureViewModel.isCheckingUpdate.collectAsStateWithLifecycle()
    val updateStatusMessage by featureViewModel.updateStatusMessage.collectAsStateWithLifecycle()
    val updateStatusIsError by featureViewModel.updateStatusIsError.collectAsStateWithLifecycle()
    val showUpdateDialog by featureViewModel.showUpdateDialog.collectAsStateWithLifecycle()
    val verificationRequests by featureViewModel.verificationRequests.collectAsStateWithLifecycle()
    val confirmations by featureViewModel.confirmations.collectAsStateWithLifecycle()
    val neighborhoodGroups by featureViewModel.neighborhoodGroups.collectAsStateWithLifecycle()
    val activeNeighborhoodGroup by featureViewModel.activeGroup.collectAsStateWithLifecycle()
    val neighborhoodGroupMessages by featureViewModel.activeGroupMessages.collectAsStateWithLifecycle()
    val panicAlerts by featureViewModel.panicAlerts.collectAsStateWithLifecycle()
    val petAdoptions by featureViewModel.petAdoptions.collectAsStateWithLifecycle()
    val bloodRequests by featureViewModel.bloodRequests.collectAsStateWithLifecycle()
    val trashReports by featureViewModel.trashReports.collectAsStateWithLifecycle()
    val gratitudeWall by featureViewModel.gratitudeWall.collectAsStateWithLifecycle()
    val shoppingLists by featureViewModel.shoppingLists.collectAsStateWithLifecycle()
    val tradeRequests by featureViewModel.tradeRequests.collectAsStateWithLifecycle()
    val tradeQuotes by featureViewModel.tradeQuotes.collectAsStateWithLifecycle()
    val incomingFriendReqs by socialViewModel.incomingRequests.collectAsStateWithLifecycle()
    val outgoingFriendReqs by socialViewModel.outgoingRequests.collectAsStateWithLifecycle()
    val friendships by socialViewModel.friendships.collectAsStateWithLifecycle()
    val profilePosts by socialViewModel.profilePosts.collectAsStateWithLifecycle()
    val profilePostLikes by socialViewModel.profilePostLikes.collectAsStateWithLifecycle()
    val profilePostComments by socialViewModel.profilePostComments.collectAsStateWithLifecycle()
    val reels by socialViewModel.reels.collectAsStateWithLifecycle()
    val reelLikes by socialViewModel.reelLikes.collectAsStateWithLifecycle()
    val reelUploadProgress by socialViewModel.reelUploadProgress.collectAsStateWithLifecycle()
    val isUploadingReel by socialViewModel.isUploadingReel.collectAsStateWithLifecycle()
    val hasChosenLanguage by AppPreferences.hasChosenLanguage.collectAsStateWithLifecycle()
    val appLanguage by AppPreferences.appLanguage.collectAsStateWithLifecycle()
    val favoriteWidgetSector by AppPreferences.favoriteWidgetSector.collectAsStateWithLifecycle()
    val themeMode by AppPreferences.themeMode.collectAsStateWithLifecycle()
    val dataSaverEnabled by AppPreferences.dataSaverEnabled.collectAsStateWithLifecycle()
    val ultraLightModeEnabled by AppPreferences.ultraLightModeEnabled.collectAsStateWithLifecycle()
    val seniorModeEnabled by AppPreferences.seniorModeEnabled.collectAsStateWithLifecycle()
    val autoAudioGpsEnabled by AppPreferences.autoAudioGpsEnabled.collectAsStateWithLifecycle()
    val autoArchiveSoldChats by AppPreferences.autoArchiveSoldChats.collectAsStateWithLifecycle()
    val emergencyContacts by AppPreferences.emergencyContacts.collectAsStateWithLifecycle()
    val blockedUserIds by AppPreferences.blockedUserIds.collectAsStateWithLifecycle()
    val mutedTargetIds by AppPreferences.mutedTargetIds.collectAsStateWithLifecycle()

    var showLanguagePicker by remember { mutableStateOf(false) }
    var showGlobalSearch by remember { mutableStateOf(false) }
    var showAiGuideSheet by remember { mutableStateOf(false) }
    var showSocialSheet by remember { mutableStateOf(false) }
    var socialInitialTab by remember { mutableStateOf(0) }
    var showReelsSheet by remember { mutableStateOf(false) }
    var dismissedUpdateKey by remember { mutableStateOf<String?>(null) }

    val updateAvailable = remember(latestRelease) { AppUpdateHelper.isUpdateAvailable(latestRelease) }
    val updateMandatory = remember(latestRelease) { AppUpdateHelper.isUpdateMandatory(latestRelease) }
    LaunchedEffect(latestRelease, updateAvailable, updateMandatory) {
        val rel = latestRelease ?: return@LaunchedEffect
        val key = "${rel.latestVersionName}_${rel.latestVersionCode}"
        if (updateAvailable && (updateMandatory || dismissedUpdateKey != key)) {
            featureViewModel.showUpdatePrompt()
        }
    }

    val uiStrings = remember(appLanguage) { AppUiStrings.forLanguage(appLanguage) }

    LaunchedEffect(appLanguage) {
        expViewModel.setAudioLanguage(appLanguage)
    }

    LaunchedEffect(bcvUsdRate, weather.tempC, favoriteWidgetSector, sectorSchedules) {
        val waterSt = sectorSchedules.firstOrNull { it.sectorName.equals(favoriteWidgetSector, true) }?.waterStatus ?: "ACTIVO"
        val powerSt = sectorSchedules.firstOrNull { it.sectorName.equals(favoriteWidgetSector, true) }?.powerStatus ?: "ACTIVO"
        PrimogenitaWidgetProvider.updateAllWidgets(context, bcvUsdRate, weather.tempC, favoriteWidgetSector, waterSt, powerSt)
    }

    val notificationPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    LaunchedEffect(Unit) {
        AlertNotificationHelper.ensureChannel(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !AlertNotificationHelper.hasNotificationPermission(context)
        ) {
            notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
    val hasModalOpen by rememberUpdatedState(
        showProfileSheet || showInboxSheet || showAlertsSheet || showModerationSheet ||
            showServicesHub || showBusinessEditor || selectedBusiness != null ||
            activeCommentPost != null || selectedPublicProfileUid != null ||
            showLanguagePicker || showGlobalSearch || showAiGuideSheet
    )
    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { msg ->
            if (hasModalOpen) {
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            } else {
                snackbarHostState.showSnackbar(msg)
            }
        }
    }
    LaunchedEffect(Unit) {
        expViewModel.toastEvents.collect { msg ->
            if (hasModalOpen) {
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            } else {
                snackbarHostState.showSnackbar(msg)
            }
        }
    }
    LaunchedEffect(Unit) {
        featureViewModel.toastEvents.collect { msg ->
            if (hasModalOpen) {
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            } else {
                snackbarHostState.showSnackbar(msg)
            }
        }
    }
    LaunchedEffect(sectorSchedules) {
        expViewModel.processSectorSchedulesUpdate(sectorSchedules)
    }
    LaunchedEffect(communityPosts) {
        expViewModel.processCommunityPostsUpdate(communityPosts)
    }
    LaunchedEffect(communityReactions) {
        expViewModel.processPostReactionsUpdate(communityReactions)
    }
    val activityItems = remember(
        communityPosts,
        communityReactions,
        communityComments,
        commentReactions,
        globalChatMessages,
        publicProfiles
    ) {
        expViewModel.buildActivityFeed(communityPosts, communityReactions)
    }
    val rankingEntries = remember(
        publicProfiles,
        medicineReports,
        trafficAlerts,
        lostAndFoundItems,
        priceReports,
        transitReports,
        stationReports,
        boatReports,
        beachReports,
        culturalEvents,
        communityPolls,
        businessPromotions,
        marketListings,
        communityComments
    ) {
        expViewModel.buildContributorRanking()
    }

    // Custom back handling to return to Map tab before exiting
    BackHandler(
        enabled = currentTab != MainTab.MAP &&
            selectedBusiness == null &&
            !showBusinessEditor &&
            !showServicesHub &&
            !showProfileSheet &&
            !showAlertsSheet &&
            !showInboxSheet &&
            !showModerationSheet &&
            selectedPublicProfileUid == null &&
            activeCommentPost == null &&
            !showLanguagePicker &&
            !showGlobalSearch &&
            !showAiGuideSheet
    ) {
        viewModel.selectTab(MainTab.MAP)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        val cs = MaterialTheme.colorScheme
        Scaffold(
            containerColor = cs.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                PrimogenitaTopBar(
                    isOnline = isOnline,
                    isSignedIn = currentUser != null,
                    unreadAlerts = unreadAlertCount,
                    unreadChats = unreadChatCount,
                    onOpenAlerts = { expViewModel.setShowAlertsSheet(true) },
                    onOpenInbox = { expViewModel.setShowInboxSheet(true) },
                    onOpenServices = { viewModel.openServicesHub(ServiceHubSection.STATIONS) },
                    onOpenSos = { viewModel.openServicesHub(ServiceHubSection.EMERGENCY) },
                    onOpenProfile = { viewModel.setShowProfileSheet(true) },
                    onOpenGlobalSearch = { showGlobalSearch = true },
                    uiStrings = uiStrings
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = cs.surface,
                        contentColor = cs.onSurface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        MAIN_DESTINATIONS.forEach { dest ->
                            val selected = currentTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Clip,
                                        fontSize = 9.sp
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = NavyDeep,
                                    selectedTextColor = cs.onSurface,
                                    indicatorColor = ChickYellow,
                                    unselectedIconColor = cs.onSurfaceVariant,
                                    unselectedTextColor = cs.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = cs.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        MAIN_DESTINATIONS.forEach { dest ->
                            val selected = currentTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes), maxLines = 1) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = NavyDeep,
                                    selectedTextColor = cs.onSurface,
                                    indicatorColor = ChickYellow,
                                    unselectedIconColor = cs.onSurfaceVariant,
                                    unselectedTextColor = cs.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (currentTab) {
                        MainTab.MAP -> MapScreen(
                            businesses = businesses,
                            osmSearchResults = osmSearchResults,
                            isSearchingOsm = isSearchingOsm,
                            userLat = userLat,
                            userLng = userLng,
                            usingGps = usingGps,
                            distanceFn = { lat, lng -> viewModel.distanceTo(lat, lng) },
                            canEditFn = { viewModel.canEditBusiness(it) },
                            onRequestLocation = { viewModel.fetchCurrentLocation() },
                            onLocationDenied = { viewModel.notify(context.getString(R.string.msg_gps_fallback)) },
                            onSearchOsm = { viewModel.searchOsmPlaces(it) },
                            onClearOsmSearch = { viewModel.clearOsmSearch() },
                            onOpenBusiness = { viewModel.openBusinessDetail(it) },
                            onAddBusiness = { viewModel.openBusinessEditor() },
                            onEditBusiness = { viewModel.openBusinessEditor(existing = it) },
                            onRegisterOsmPlace = { osm -> viewModel.openBusinessEditor(prefillOsm = osm) },
                            stationReports = stationReports,
                            tourStopIndex = activeTourStopIndex,
                            audioLanguage = audioLanguage,
                            isTourSpeaking = isTourSpeaking,
                            onSelectTourStop = { expViewModel.setActiveTourStop(it) },
                            onToggleTourPlay = {
                                if (isTourSpeaking) {
                                    expViewModel.audioGuide.stop()
                                } else {
                                    expViewModel.speakTourStop(activeTourStopIndex)
                                }
                            },
                            onOpenFullTourGuide = { viewModel.selectTab(MainTab.TOURISM) },
                            onOpenStationsBoard = { viewModel.openServicesHub(ServiceHubSection.STATIONS) },
                            sectorSchedules = sectorSchedules,
                            serviceHistory = serviceHistory,
                            onOpenUtilitiesBoard = { viewModel.openServicesHub(ServiceHubSection.UTILITIES) },
                            trafficAlerts = trafficAlerts,
                            currentUserId = currentUser?.uid,
                            isModerator = expViewModel.isModerator,
                            onPublishTrafficAlert = { type, severity, sector, desc, lat, lng ->
                                expViewModel.publishTrafficAlert(type, severity, sector, desc, lat, lng)
                            },
                            onDeleteTrafficAlert = { expViewModel.deleteTrafficAlert(it) },
                            confirmCountFn = { t, id -> featureViewModel.confirmationCount(t, id) },
                            hasConfirmedFn = { t, id -> featureViewModel.hasConfirmed(t, id) },
                            onToggleConfirm = { t, id -> featureViewModel.toggleConfirmation(t, id) },
                            onEnableUltraLight = {
                                AppPreferences.setUltraLightModeEnabled(context, true)
                                viewModel.notify("Modo ultra ligero activado")
                            },
                            mapFocusCoords = mapFocusCoords,
                            onConsumeMapFocus = { viewModel.consumeMapFocus() }
                        )
                        MainTab.DIRECTORY -> DirectoryScreen(
                            businesses = businesses,
                            heroPhotoUrl = heroPhotoUrl,
                            distanceFn = { lat, lng -> viewModel.distanceTo(lat, lng) },
                            onOpenBusiness = { viewModel.openBusinessDetail(it) },
                            onToggleFavorite = { viewModel.toggleBusinessFavorite(it) },
                            onOpenServiceSection = { viewModel.openServicesHub(it) },
                            onAddBusiness = { viewModel.openBusinessEditor() }
                        )
                        MainTab.TOURISM -> TourismScreen(
                            businesses = businesses,
                            beaches = beaches,
                            boatReports = boatReports,
                            beachReports = beachReports,
                            weather = weather,
                            activeStopIndex = activeTourStopIndex,
                            audioLanguage = audioLanguage,
                            isAudioSpeaking = isTourSpeaking,
                            audioError = audioError,
                            visitedSpots = visitedSpots,
                            currentUserId = currentUser?.uid,
                            isModerator = expViewModel.isModerator,
                            distanceFn = { lat, lng -> viewModel.distanceTo(lat, lng) },
                            onOpenBusiness = { viewModel.openBusinessDetail(it) },
                            onFocusOnMap = { lat, lng, bizId ->
                                viewModel.focusLocationOnMap(lat, lng, bizId)
                            },
                            onSelectTourStop = { expViewModel.setActiveTourStop(it) },
                            onSelectAudioLanguage = { expViewModel.setAudioLanguage(it) },
                            onPlayTourStop = { expViewModel.speakTourStop(it) },
                            onStopTourAudio = { expViewModel.audioGuide.stop() },
                            onToggleSpotVisited = { expViewModel.toggleSpotVisited(it) },
                            onPublishBoatReport = { r, b, d, st, f, n ->
                                expViewModel.publishBoatReport(r, b, d, st, f, n)
                            },
                            onDeleteBoatReport = { expViewModel.deleteBoatReport(it) },
                            onPublishBeachReport = { bId, bName, rating, parking, toldo, lunch, note ->
                                expViewModel.publishBeachReport(bId, bName, rating, parking, toldo, lunch, note)
                            },
                            onDeleteBeachReport = { expViewModel.deleteBeachReport(it) },
                            onOpenLanguagePicker = { showLanguagePicker = true },
                            onOpenAiGuide = { showAiGuideSheet = true },
                            tourBookings = tourBookings,
                            onCreateTourBooking = { target, type, date, people, wa, note ->
                                featureViewModel.createTourBooking(target, type, date, people, wa, note)
                            }
                        )
                        MainTab.NEWS -> NewsScreen(
                            newsItems = newsItems,
                            newsReactions = newsReactions,
                            newsComments = newsComments,
                            isSignedIn = currentUser != null,
                            currentUserId = currentUser?.uid,
                            isRefreshing = isRefreshingNews,
                            onRefreshNews = { q -> viewModel.refreshLiveNews(q) },
                            onToggleLike = { viewModel.toggleNewsLike(it) },
                            onSubmitComment = { newsId, text -> viewModel.submitNewsComment(newsId, text) },
                            onDeleteComment = { viewModel.deleteNewsComment(it) },
                            onOpenAlertsSettings = { viewModel.setShowProfileSheet(true) },
                            onAuthSuccess = { viewModel.notify("Sesión iniciada con Google") },
                            onAuthError = { msg -> viewModel.notify(msg) }
                        )
                        MainTab.JOBS -> JobsScreen(
                            jobs = jobs,
                            jobOffers = jobOffers,
                            publicProfiles = publicProfiles,
                            profile = profile,
                            currentUserId = currentUser?.uid,
                            isModerator = expViewModel.isModerator,
                            isRefreshingJobs = isRefreshingJobs,
                            isPublishingOffer = isPublishingJobOffer,
                            onRefreshJobs = { q -> viewModel.refreshRealJobs(q) },
                            onApplyQuick = { viewModel.applyQuickToJob(it) },
                            onOpenProfileCv = { viewModel.setShowProfileSheet(true) },
                            onPublishJobOffer = { title, company, sector, municipality, modality, salaryRef, desc, reqs, wa ->
                                expViewModel.publishJobOffer(title, company, sector, municipality, modality, salaryRef, desc, reqs, wa)
                            },
                            onToggleJobOfferStatus = { expViewModel.toggleJobOfferStatus(it) },
                            onDeleteJobOffer = { expViewModel.deleteJobOffer(it) },
                            onChatEmployer = { offer ->
                                val cvLine = if (profile.trade.isNotBlank()) " (${profile.trade})" else ""
                                expViewModel.startChatWithOffer(
                                    peerUserId = offer.authorUid,
                                    peerName = publicProfiles[offer.authorUid]?.displayName?.ifBlank { null } ?: offer.authorName,
                                    contextType = "JOB_OFFER",
                                    contextId = offer.id,
                                    contextTitle = "${offer.title} · ${offer.company}",
                                    initialMessage = "Hola, me postulo a '${offer.title}' en ${offer.company}. Soy ${profile.displayName}$cvLine."
                                )
                            },
                            onOpenPublicProfile = { expViewModel.openPublicProfile(it) },
                            onReportJobOffer = { offer ->
                                expViewModel.openReportDialog("JOB_OFFER", offer.id, "${offer.title} · ${offer.company}")
                            }
                        )
                        MainTab.MARKET -> MarketScreen(
                            listings = marketListings,
                            publicProfiles = publicProfiles,
                            bcvUsdRate = bcvUsdRate,
                            appLanguage = appLanguage,
                            currentUserId = currentUser?.uid,
                            isPublishing = isPublishingMarket,
                            favoriteIds = marketFavoriteIds,
                            userLat = userLat,
                            userLng = userLng,
                            ratingSummaryFn = { uid ->
                                val list = marketRatings.filter { it.targetUid == uid }
                                if (list.isEmpty()) 0f to 0 else (list.sumOf { it.rating }.toFloat() / list.size) to list.size
                            },
                            marketChatForListingFn = { id -> expViewModel.marketChatForListing(id) },
                            onToggleFavorite = { expViewModel.toggleMarketFavorite(it) },
                            onSubmitMarketRating = { chat, stars, comment ->
                                expViewModel.submitMarketRating(chat, stars, comment)
                            },
                            onOpenPublicProfile = { expViewModel.openPublicProfile(it) },
                            onChatSeller = { item ->
                                expViewModel.startChatWithOffer(
                                    peerUserId = item.authorUid,
                                    peerName = publicProfiles[item.authorUid]?.displayName?.ifBlank { null } ?: item.authorName,
                                    contextType = "MARKET",
                                    contextId = item.id,
                                    contextTitle = item.title,
                                    initialMessage = "Hola, me interesa '${item.title}'."
                                )
                            },
                            onToggleStatus = { expViewModel.toggleMarketStatus(it) },
                            onDeleteListing = { expViewModel.deleteMarketListing(it) },
                            onReportListing = { item ->
                                expViewModel.openReportDialog("MARKET_LISTING", item.id, item.title)
                            },
                            shoppingLists = shoppingLists,
                            priceReports = priceReports,
                            tradeRequests = tradeRequests,
                            tradeQuotes = tradeQuotes,
                            onCreateShoppingList = { title, items ->
                                featureViewModel.createShoppingList(title, items)
                            },
                            onToggleShoppingItem = { list, item ->
                                featureViewModel.toggleShoppingListItem(list, item)
                            },
                            onJoinShoppingList = { code ->
                                featureViewModel.joinShoppingListByCode(code)
                            },
                            onPublishTradeRequest = { cat, title, sector, desc ->
                                featureViewModel.publishTradeRequest(cat, title, sector, desc)
                            },
                            onSubmitTradeQuote = { req, usd, note, wa ->
                                featureViewModel.submitTradeQuote(req, usd, note, wa)
                            },
                            onDeleteTradeRequest = { featureViewModel.deleteTradeRequest(it) },
                            onPublishListing = { type, title, desc, priceUsd, zone, wa, uris, acceptsSwap ->
                                val mainUri = uris.firstOrNull()
                                val extraUris = uris.drop(1)
                                expViewModel.publishMarketListing(type, title, desc, priceUsd, zone, wa, mainUri, acceptsSwap, extraUris)
                            }
                        )
                        MainTab.COMMUNITY -> CommunityScreen(
                            posts = communityPosts,
                            communityReactions = communityReactions,
                            communityComments = communityComments,
                            globalMessages = globalChatMessages,
                            publicProfiles = publicProfiles,
                            currentUserId = currentUser?.uid,
                            isModerator = expViewModel.isModerator,
                            isSendingGlobal = isSendingGlobal,
                            onToggleLike = { viewModel.togglePostLike(it) },
                            onDeletePost = { viewModel.deleteCommunityPost(it) },
                            onToggleEventInterest = { viewModel.toggleEventInterest(it) },
                            onPublishPost = { type, sector, title, body, eventDate, photoUri ->
                                viewModel.publishCommunityPost(
                                    type,
                                    sector,
                                    title,
                                    body,
                                    eventDate,
                                    photoUri,
                                    expViewModel.myAvatarDataUrl()
                                )
                            },
                            onOpenServiceSection = { viewModel.openServicesHub(it) },
                            onReportPost = { post ->
                                expViewModel.openReportDialog("COMMUNITY_POST", post.id, post.title)
                            },
                            onOpenComments = { expViewModel.openCommentsForPost(it) },
                            onOpenPublicProfile = { expViewModel.openPublicProfile(it) },
                            onSendGlobalMessage = { text, replyTo, photoUri, sector ->
                                expViewModel.sendGlobalMessage(text, replyTo, photoUri, sector)
                            },
                            onToggleGlobalReaction = { msg, emoji ->
                                expViewModel.toggleGlobalReaction(msg, emoji)
                            },
                            onToggleGlobalPin = { msg ->
                                expViewModel.toggleGlobalPin(msg)
                            },
                            onDeleteGlobalMessage = { expViewModel.deleteGlobalMessage(it) },
                            onReportGlobalMessage = { msg ->
                                expViewModel.openReportDialog("GLOBAL_CHAT", msg.id, msg.text.take(80))
                            },
                            lostAndFoundItems = lostAndFoundItems,
                            isPublishingLostFound = isPublishingLostFound,
                            onChatLostFoundAuthor = { item ->
                                expViewModel.startChatWithOffer(
                                    peerUserId = item.authorUid,
                                    peerName = publicProfiles[item.authorUid]?.displayName?.ifBlank { null } ?: item.authorName,
                                    contextType = "DIRECT",
                                    contextId = "direct_${item.authorUid.take(16)}",
                                    contextTitle = item.title,
                                    initialMessage = "Hola, te escribo por '${item.title}' en Ayuda."
                                )
                            },
                            onToggleLostFoundStatus = { expViewModel.toggleLostAndFoundStatus(it) },
                            onDeleteLostFound = { expViewModel.deleteLostAndFound(it) },
                            onReportLostFound = { item ->
                                expViewModel.openReportDialog("LOST_AND_FOUND", item.id, item.title)
                            },
                            onPublishLostFound = { cat, title, desc, zone, wa, uri ->
                                expViewModel.publishLostAndFound(cat, title, desc, zone, wa, uri)
                            },
                            communityPolls = communityPolls,
                            pollVotes = pollVotes,
                            onVotePoll = { pollId, idx -> expViewModel.voteInPoll(pollId, idx) },
                            onDeletePoll = { expViewModel.deleteCommunityPoll(it) },
                            onCreatePoll = { q, sector, opts ->
                                expViewModel.publishCommunityPoll(q, sector, opts)
                            },
                            activityItems = activityItems,
                            rankingEntries = rankingEntries,
                            onOpenPostById = { postId ->
                                communityPosts.firstOrNull { it.id == postId }?.let {
                                    expViewModel.openCommentsForPost(it)
                                }
                            },
                            confirmations = confirmations,
                            onToggleConfirmation = { t, id -> featureViewModel.toggleConfirmation(t, id) },
                            neighborhoodGroups = neighborhoodGroups,
                            activeNeighborhoodGroup = activeNeighborhoodGroup,
                            neighborhoodGroupMessages = neighborhoodGroupMessages,
                            onSelectNeighborhoodGroup = { grp -> featureViewModel.openNeighborhoodGroup(grp) },
                            onCreateNeighborhoodGroup = { gName, gSector, gDesc ->
                                featureViewModel.createNeighborhoodGroup(gName, gSector, gDesc)
                            },
                            onJoinNeighborhoodGroup = { code -> featureViewModel.joinNeighborhoodGroup(code) },
                            onSendNeighborhoodGroupMessage = { gId, txt, urgent ->
                                featureViewModel.sendNeighborhoodGroupMessage(gId, txt, urgent)
                            },
                            panicAlerts = panicAlerts,
                            emergencyContacts = emergencyContacts,
                            onTriggerPanic = { sec, note ->
                                featureViewModel.triggerPanicAlert(sec, note, userLat, userLng)
                            },
                            onResolvePanic = { featureViewModel.resolvePanicAlert(it) },
                            petAdoptions = petAdoptions,
                            onPublishPetAdoption = { pName, sp, age, sec, vac, sh, wa, desc, uri ->
                                appScope.launch {
                                    val encoded = uri?.let { ImageCompressionHelper.compressUriToDataUrl(context, it).getOrNull() }
                                    featureViewModel.publishPetAdoption(pName, sp, age, sec, vac, sh, wa, desc, encoded)
                                }
                            },
                            onTogglePetAdoptionStatus = { featureViewModel.togglePetAdoptionStatus(it) },
                            onDeletePetAdoption = { featureViewModel.deletePetAdoption(it) },
                            bloodRequests = bloodRequests,
                            onPublishBloodRequest = { bType, pName, hosp, units, urg, wa, note ->
                                featureViewModel.publishBloodRequest(bType, pName, hosp, units, urg, wa, note)
                            },
                            onToggleBloodRequestStatus = { featureViewModel.toggleBloodRequestStatus(it) },
                            onDeleteBloodRequest = { featureViewModel.deleteBloodRequest(it) },
                            trashReports = trashReports,
                            onPublishTrashReport = { sec, day, st, note ->
                                featureViewModel.publishTrashReport(sec, day, st, note)
                            },
                            onDeleteTrashReport = { featureViewModel.deleteTrashReport(it) },
                            gratitudeWall = gratitudeWall,
                            onPublishGratitude = { rec, sec, cat, msg ->
                                featureViewModel.publishGratitude(rec, sec, cat, msg)
                            },
                            onDeleteGratitude = { featureViewModel.deleteGratitude(it) }
                        )
                    }
                }
            }
        }
    }

    // Business Profile Detail Sheet
    val bizDetail = selectedBusiness
    if (bizDetail != null && !showBusinessEditor) {
        BusinessDetailSheet(
            business = bizDetail,
            distanceKm = viewModel.distanceTo(bizDetail.lat, bizDetail.lng),
            reviews = cloudReviews.filter { it.businessId == bizDetail.id },
            isSignedIn = currentUser != null,
            canEdit = viewModel.canEditBusiness(bizDetail),
            isVerified = bizDetail.id in verifiedBusinessIds,
            promos = businessPromotions.filter { it.businessId == bizDetail.id },
            currentUserId = currentUser?.uid,
            onEdit = { viewModel.openBusinessEditor(existing = bizDetail) },
            onDismiss = { viewModel.openBusinessDetail(null) },
            onToggleFavorite = { viewModel.toggleBusinessFavorite(bizDetail) },
            onSubmitReview = { stars, comment -> viewModel.submitReview(bizDetail.id, stars, comment) },
            onCopyPagoMovil = { text ->
                DeviceActions.copyToClipboard(context, "Pago Móvil", text)
                viewModel.notify(context.getString(R.string.msg_pago_movil_copied))
            },
            onPublishPromo = { title, desc, priceRef, photoUri ->
                expViewModel.publishBusinessPromo(bizDetail.id, title, desc, priceRef, photoUri)
            },
            onDeletePromo = { expViewModel.deleteBusinessPromo(it) },
            onOpenDirectChat = {
                val ownerUid = bizDetail.ownerId.ifBlank { "" }
                if (ownerUid.isBlank() || ownerUid == "seed") {
                    viewModel.notify("Este lugar de referencia no tiene chat interno; usa WhatsApp o Teléfono.")
                } else {
                    expViewModel.startChatWithOffer(
                        peerUserId = ownerUid,
                        peerName = bizDetail.name,
                        contextType = "BUSINESS",
                        contextId = bizDetail.id,
                        contextTitle = bizDetail.name,
                        initialMessage = "Hola ${bizDetail.name}, quiero consultar sobre sus productos/horarios."
                    )
                }
            },
            onReportBusiness = {
                expViewModel.openReportDialog("BUSINESS", bizDetail.id, bizDetail.name)
            },
            onAuthSuccess = { viewModel.notify("Sesión iniciada con Google") },
            onAuthError = { msg -> viewModel.notify(msg) }
        )
    }

    // Add / Edit Business Sheet with mini OpenStreetMap pin picker
    if (showBusinessEditor) {
        BusinessEditorSheet(
            existing = editingBusiness,
            prefillOsm = prefillOsmPlace,
            userLat = userLat,
            userLng = userLng,
            onSave = { id, name, cat, sector, addr, lat, lng, hSum, wHours, open, duty, wa, ph, pay, pm, catalog, desc, photo ->
                viewModel.saveBusiness(id, name, cat, sector, addr, lat, lng, hSum, wHours, open, duty, wa, ph, pay, pm, catalog, desc, photo)
            },
            onDelete = { viewModel.deleteBusiness(it) },
            onDismiss = { viewModel.closeBusinessEditor() }
        )
    }

    // Extra Services Hub Sheet (SOS, Weather & Sea, Mochima, Water/Power/Gas, Transit, Classifieds, Calculator)
    if (showServicesHub) {
        ServicesHubSheet(
            section = servicesSection,
            emergencies = emergencies,
            weather = weather,
            isRefreshingWeather = isRefreshingWeather,
            beaches = beaches,
            sectorSchedules = sectorSchedules,
            transitRoutes = transitRoutes,
            classifieds = classifieds,
            profile = profile,
            onSelectSection = { viewModel.setServicesSection(it) },
            onRefreshWeather = { viewModel.refreshWeatherAndSea() },
            onUpdateSectorSchedule = { secId, secName, wSt, wNote, pSt, pNote, gNote ->
                viewModel.updateSectorSchedule(secId, secName, wSt, wNote, pSt, pNote, gNote)
                expViewModel.recordServiceHistory(secId, secName, wSt, wNote, pSt, pNote, gNote)
            },
            onPublishClassified = { cat, title, desc, price, sector, wa ->
                viewModel.publishClassifiedAd(cat, title, desc, price, sector, wa)
            },
            onUpdateRates = { usd, eur -> viewModel.updateExchangeRates(usd, eur) },
            onCopyResult = { result ->
                DeviceActions.copyToClipboard(context, "Monto Primogénita", result)
                viewModel.notify("Monto copiado: $result")
            },
            expansion = ServicesExpansionState(
                currentUserId = currentUser?.uid,
                isModerator = expViewModel.isModerator,
                bcvUsdRate = bcvUsdRate,
                bcvEurRate = bcvEurRate,
                bcvLabel = bcvUpdatedLabel,
                isRefreshingBcv = isRefreshingBcv,
                prices = priceReports,
                transitReports = transitReports,
                stationReports = stationReports,
                events = culturalEvents,
                savedEventIds = savedEventIds,
                serviceHistory = serviceHistory,
                boatReports = boatReports,
                beachReports = beachReports,
                medicineReports = medicineReports,
                technicianAvailability = technicianAvailability,
                myTechAvailability = technicianAvailability.firstOrNull { it.uid == currentUser?.uid },
                activeTourStopIndex = activeTourStopIndex,
                audioLanguage = audioLanguage,
                isAudioSpeaking = isTourSpeaking,
                audioError = audioError,
                visitedSpots = visitedSpots,
                onSelectAudioLanguage = { expViewModel.setAudioLanguage(it) },
                onPublishBoatReport = { r, b, d, st, f, n ->
                    expViewModel.publishBoatReport(r, b, d, st, f, n)
                },
                onDeleteBoatReport = { expViewModel.deleteBoatReport(it) },
                onSetTechAvailability = { avail, tradeCat, zone, wa, note ->
                    expViewModel.setTechnicianAvailability(avail, tradeCat, zone, wa, note)
                },
                onRefreshBcv = { expViewModel.refreshBcvRates(forceOverrideOff = true) },
                onManualBcv = { u, e -> expViewModel.setManualBcvRates(u, e) },
                onPublishPrice = { cat, prod, store, sec, usd, note ->
                    expViewModel.publishPrice(cat, prod, store, sec, usd, note)
                },
                onDeletePrice = { expViewModel.deletePrice(it) },
                onReportPrice = { pr ->
                    expViewModel.openReportDialog("PRICE_REPORT", pr.id, "${pr.productName} - ${pr.storeName}")
                },
                onPublishTransitReport = { route, rType, repType, fare, note ->
                    expViewModel.publishTransitReport(route, rType, repType, fare, note)
                },
                onUpdateStation = { anchor, status, note ->
                    expViewModel.updateStationStatus(
                        anchor.id,
                        anchor.name,
                        anchor.stationType,
                        anchor.sector,
                        anchor.lat,
                        anchor.lng,
                        status,
                        note
                    )
                },
                onReportStation = { st ->
                    expViewModel.openReportDialog("STATION_REPORT", st.id, st.stationName)
                },
                onPublishMedicine = { med, pharm, sec, usd, status, note ->
                    expViewModel.publishMedicineReport(med, pharm, sec, usd, status, note)
                },
                onDeleteMedicine = { expViewModel.deleteMedicineReport(it) },
                onReportMedicine = { mr ->
                    expViewModel.openReportDialog("MEDICINE_REPORT", mr.id, "${mr.medicineName} - ${mr.pharmacyName}")
                },
                onPublishBeachReport = { bId, bName, rating, parking, toldo, lunch, note ->
                    expViewModel.publishBeachReport(bId, bName, rating, parking, toldo, lunch, note)
                },
                onDeleteBeachReport = { expViewModel.deleteBeachReport(it) },
                onPublishEvent = { cat, title, venue, sec, dateText, millis, desc ->
                    expViewModel.publishCulturalEvent(cat, title, venue, sec, dateText, millis, desc)
                },
                onDeleteEvent = { expViewModel.deleteCulturalEvent(it) },
                onToggleReminder = { expViewModel.toggleEventReminder(it) },
                onSelectTourStop = { expViewModel.setActiveTourStop(it) },
                onPlayTourStop = { idx ->
                    expViewModel.speakTourStop(idx)
                },
                onStopTourAudio = { expViewModel.audioGuide.stop() },
                onToggleSpotVisited = { expViewModel.toggleSpotVisited(it) },
                onOfferClassified = { ad ->
                    if (ad.ownerId.isBlank() || ad.ownerId.startsWith("seed")) {
                        viewModel.notify("Usa el botón de WhatsApp para contactar este anuncio de referencia.")
                    } else {
                        expViewModel.startChatWithOffer(
                            peerUserId = ad.ownerId,
                            peerName = ad.ownerName,
                            contextType = "CLASSIFIED",
                            contextId = ad.id,
                            contextTitle = ad.title,
                            initialMessage = "Hola ${ad.ownerName}, te escribo por '${ad.title}' (${ad.priceRef})."
                        )
                    }
                },
                onReportClassified = { ad ->
                    expViewModel.openReportDialog("CLASSIFIED", ad.id, ad.title)
                }
            ),
            onDismiss = { viewModel.closeServicesHub() }
        )
    }

    // Profile, Google Sign-In, Quick CV, Favorites & Alerts Sheet
    if (showProfileSheet) {
        val myUid = currentUser?.uid
        val myStats = remember(myUid, communityPosts, visitedSpots, cloudReviews, lostAndFoundItems, priceReports, trafficAlerts) {
            if (myUid == null) com.example.ui.components.PersonalStatsSummary()
            else com.example.ui.components.PersonalStatsSummary(
                reportsCount = priceReports.count { it.authorId == myUid } + trafficAlerts.count { it.authorUid == myUid },
                visitedSpotsCount = visitedSpots.size,
                reviewsCount = cloudReviews.count { it.authorId == myUid },
                helpersCount = lostAndFoundItems.count { it.authorUid == myUid } + communityPosts.count { it.authorId == myUid }
            )
        }
        ProfileSheet(
            user = currentUser,
            profile = profile,
            favoriteBusinesses = businesses.filter { it.favorite },
            isSyncing = isSyncing,
            themeMode = themeMode,
            dataSaverEnabled = dataSaverEnabled,
            ultraLightModeEnabled = ultraLightModeEnabled,
            seniorModeEnabled = seniorModeEnabled,
            autoAudioGpsEnabled = autoAudioGpsEnabled,
            autoArchiveSoldChats = autoArchiveSoldChats,
            favoriteWidgetSector = favoriteWidgetSector,
            appLanguage = appLanguage,
            emergencyContacts = emergencyContacts,
            blockedUserIds = blockedUserIds,
            publicProfiles = publicProfiles,
            personalStats = myStats,
            myVerificationRequests = verificationRequests.filter { it.applicantUid == myUid },
            onChangeThemeMode = { AppPreferences.setThemeMode(context, it) },
            onToggleDataSaver = { AppPreferences.setDataSaverEnabled(context, it) },
            onToggleUltraLightMode = {
                AppPreferences.setUltraLightModeEnabled(context, it)
                viewModel.notify(if (it) "Modo ultra ligero activado" else "Modo ultra ligero desactivado")
            },
            onToggleSeniorMode = {
                AppPreferences.setSeniorModeEnabled(context, it)
                viewModel.notify(if (it) "Modo adulto mayor / alto contraste activado" else "Modo adulto mayor desactivado")
            },
            onToggleAutoAudioGps = {
                AppPreferences.setAutoAudioGpsEnabled(context, it)
                viewModel.notify(if (it) "Audioguía automática por GPS activada" else "Audioguía automática desactivada")
            },
            onToggleAutoArchiveSoldChats = {
                AppPreferences.setAutoArchiveSoldChats(context, it)
            },
            onSelectFavoriteWidgetSector = { sec ->
                AppPreferences.setFavoriteWidgetSector(context, sec)
                viewModel.notify("Widget configurado en sector $sec")
            },
            onOpenLanguageSelector = {
                viewModel.setShowProfileSheet(false)
                showLanguagePicker = true
            },
            onAddEmergencyContact = { cname, cphone ->
                AppPreferences.addEmergencyContact(context, cname, cphone)
                viewModel.notify("Contacto de emergencia guardado")
            },
            onRemoveEmergencyContact = { cid ->
                AppPreferences.removeEmergencyContact(context, cid)
            },
            onUnblockUser = { uid ->
                AppPreferences.toggleBlockedUser(context, uid)
                viewModel.notify("Usuario desbloqueado")
            },
            onSubmitVerificationRequest = { type, bizId, bizName, docRef, wa ->
                featureViewModel.submitVerificationRequest(type, bizId, bizName, docRef, wa)
            },
            myTechAvailability = technicianAvailability.firstOrNull { it.uid == currentUser?.uid },
            onSetTechAvailability = { avail, tradeCat, zone, wa, note ->
                expViewModel.setTechnicianAvailability(avail, tradeCat, zone, wa, note)
            },
            onSaveProfile = { name, trade, phone, bio, usd, eur ->
                viewModel.saveProfile(name, trade, phone, bio, usd, eur)
                expViewModel.syncPublicProfile(name, trade, bio)
            },
            onToggleAlert = { cat, enabled -> viewModel.updateAlertPreference(cat, enabled) },
            onSyncNow = { viewModel.syncNow() },
            onOpenFavorite = { viewModel.openBusinessDetail(it) },
            onAuthSuccess = { viewModel.notify("Sesión iniciada con Google") },
            onAuthError = { msg -> viewModel.notify(msg) },
            contributorScore = expViewModel.contributorScore(currentUser?.uid),
            isModerator = expViewModel.isModerator,
            onOpenAlerts = { expViewModel.setShowAlertsSheet(true) },
            onOpenInbox = { expViewModel.setShowInboxSheet(true) },
            onOpenModeration = { expViewModel.setShowModerationSheet(true) },
            avatarDataUrl = currentUser?.uid?.let { publicProfiles[it]?.photoDataUrl },
            isUploadingAvatar = isUploadingAvatar,
            onPickAvatar = { expViewModel.updateMyAvatar(it) },
            latestRelease = latestRelease,
            isCheckingUpdate = isCheckingUpdate,
            updateStatusMessage = updateStatusMessage,
            updateStatusIsError = updateStatusIsError,
            onCheckUpdates = { featureViewModel.checkForUpdatesManually() },
            onInstallUpdate = { url ->
                val opened = AppUpdateHelper.openUpdateLink(context, url)
                if (!opened) {
                    viewModel.notify("No se pudo abrir el enlace de descarga.")
                }
            },
            onOpenSocialWall = { initialTab ->
                viewModel.setShowProfileSheet(false)
                socialInitialTab = initialTab
                showSocialSheet = true
            },
            onOpenReels = {
                viewModel.setShowProfileSheet(false)
                showReelsSheet = true
            },
            onDismiss = { viewModel.setShowProfileSheet(false) }
        )
    }

    if (showSocialSheet) {
        val myUid = currentUser?.uid
        val myName = profile.displayName.ifBlank { currentUser?.displayName ?: "Vecino Cumanés" }
        val myAvatar = myUid?.let { publicProfiles[it]?.photoDataUrl }.orEmpty()
        val friendUidSet = remember(friendships, myUid) {
            if (myUid.isNullOrBlank()) emptySet()
            else friendships.flatMap { it.users }.filter { it != myUid }.toSet()
        }
        FriendsAndWallSheet(
            currentUid = myUid,
            currentName = myName,
            currentAvatarDataUrl = myAvatar,
            publicProfiles = publicProfiles,
            friendUids = friendUidSet,
            incomingRequests = incomingFriendReqs,
            outgoingRequests = outgoingFriendReqs,
            profilePosts = profilePosts,
            profilePostLikes = profilePostLikes,
            profilePostComments = profilePostComments,
            initialTab = socialInitialTab,
            onSendFriendRequest = { toUid, toName ->
                socialViewModel.sendFriendRequest(myName, myAvatar, toUid, toName) { viewModel.notify(it) }
            },
            onRespondRequest = { req, accept ->
                socialViewModel.respondFriendRequest(req, accept) { viewModel.notify(it) }
            },
            onRemoveFriend = { fUid ->
                socialViewModel.removeFriend(fUid) { viewModel.notify(it) }
            },
            onPublishPost = { text, photo, sector, audience ->
                socialViewModel.publishProfilePost(myName, myAvatar, text, photo, sector, audience) { viewModel.notify(it) }
            },
            onDeletePost = { pid ->
                socialViewModel.deleteProfilePost(pid) { viewModel.notify(it) }
            },
            onToggleLike = { pid -> socialViewModel.toggleProfilePostLike(pid) },
            onAddComment = { pid, ctext ->
                socialViewModel.addProfilePostComment(pid, myName, ctext) { viewModel.notify(it) }
            },
            onDismiss = { showSocialSheet = false }
        )
    }

    if (showReelsSheet) {
        val myUid = currentUser?.uid
        val myName = profile.displayName.ifBlank { currentUser?.displayName ?: "Vecino Cumanés" }
        val myAvatar = myUid?.let { publicProfiles[it]?.photoDataUrl }.orEmpty()
        ReelsSheet(
            currentUid = myUid,
            reels = reels,
            reelLikes = reelLikes,
            uploadProgress = reelUploadProgress,
            isUploading = isUploadingReel,
            onGetVideoSizeBytes = { uri -> socialViewModel.getVideoSizeBytes(context, uri) },
            onUploadReel = { uri, cap, sector, onComplete ->
                socialViewModel.uploadDirectReel(context, uri, myName, myAvatar, cap, sector) { ok, msg ->
                    viewModel.notify(msg)
                    onComplete(ok)
                }
            },
            onResolveReelFile = { reel -> socialViewModel.resolveReelVideoFile(context, reel) },
            onToggleLike = { rid -> socialViewModel.toggleReelLike(rid) },
            onDeleteReel = { rid -> socialViewModel.deleteReel(rid) { viewModel.notify(it) } },
            onDismiss = { showReelsSheet = false }
        )
    }

    // Alerts Center & Sector Subscriptions Sheet
    if (showAlertsSheet) {
        AlertsSheet(
            subscribedSectors = subscribedSectors,
            alertTopics = alertTopics,
            alertFeed = alertFeed,
            onSaveSubscriptions = { sectors, topics ->
                expViewModel.saveAlertSubscriptions(sectors, topics)
            },
            onDismiss = { expViewModel.setShowAlertsSheet(false) }
        )
    }

    // Private 1-to-1 Direct Chat & Classified Offers Inbox
    if (showInboxSheet) {
        ChatInboxSheet(
            threads = chatThreads,
            activeThread = activeChat,
            messages = activeMessages,
            currentUserId = currentUser?.uid,
            isSendingMedia = isSendingChatMedia,
            blockedUserIds = blockedUserIds,
            mutedThreadIds = mutedTargetIds,
            userLat = userLat,
            userLng = userLng,
            onSelectThread = { expViewModel.openChatThread(it) },
            onSendMessage = { text, offer, photoUri, audioUrl, audioSec, lat, lng, latLabel ->
                expViewModel.sendMessage(text, offer, photoUri, audioUrl, audioSec, lat, lng, latLabel)
            },
            onTypingChanged = { expViewModel.onChatTypingChanged(it) },
            onSubmitMarketRating = { chat, stars, comment ->
                expViewModel.submitMarketRating(chat, stars, comment)
            },
            onToggleMute = { tid ->
                AppPreferences.toggleMutedTarget(context, tid)
            },
            onOpenPinOnMap = { lat, lng ->
                expViewModel.setShowInboxSheet(false)
                viewModel.focusLocationOnMap(lat, lng, "")
            },
            onDismiss = { expViewModel.setShowInboxSheet(false) }
        )
    }

    // Moderation & My Reports Sheet
    if (showModerationSheet) {
        ModerationSheet(
            isModerator = expViewModel.isModerator,
            reports = moderationReports,
            businesses = businesses,
            verifiedIds = verifiedBusinessIds,
            verificationRequests = verificationRequests,
            onResolveReport = { id, status, note -> expViewModel.resolveReport(id, status, note) },
            onToggleBusinessVerified = { bizId, v -> expViewModel.toggleBusinessVerified(bizId, v) },
            onResolveVerificationRequest = { reqId, approved, note ->
                featureViewModel.resolveVerificationRequest(reqId, approved, note)
            },
            latestRelease = latestRelease,
            onPublishRelease = { verName, verCode, minCode, url, notes, mandatory ->
                featureViewModel.publishAppRelease(verName, verCode, minCode, url, notes, mandatory)
            },
            onDismiss = { expViewModel.setShowModerationSheet(false) }
        )
    }

    // Report Content Dialog
    val activeReport = reportTarget
    if (activeReport != null) {
        ReportContentDialog(
            target = activeReport,
            onSubmit = { reason, details -> expViewModel.submitReport(reason, details) },
            onDismiss = { expViewModel.dismissReportDialog() }
        )
    }

    // Public User Profile Sheet (with direct private message action)
    val targetProfileUid = selectedPublicProfileUid
    if (targetProfileUid != null) {
        val publicProf = publicProfiles[targetProfileUid]
        val fallbackName = publicProf?.displayName
            ?: communityPosts.firstOrNull { it.authorId == targetProfileUid }?.authorName
            ?: marketListings.firstOrNull { it.authorUid == targetProfileUid }?.authorName
            ?: globalChatMessages.firstOrNull { it.authorUid == targetProfileUid }?.authorName
            ?: communityComments.firstOrNull { it.authorUid == targetProfileUid }?.authorName
            ?: "Vecino"
        val fallbackPhoto = publicProf?.photoDataUrl
            ?: communityPosts.firstOrNull { it.authorId == targetProfileUid }?.authorPhotoDataUrl?.ifBlank { null }
            ?: marketListings.firstOrNull { it.authorUid == targetProfileUid }?.authorPhotoDataUrl
            ?: globalChatMessages.firstOrNull { it.authorUid == targetProfileUid }?.authorPhotoDataUrl
            ?: communityComments.firstOrNull { it.authorUid == targetProfileUid }?.authorPhotoDataUrl
        val (rAvg, rCount) = remember(marketRatings, targetProfileUid) {
            val list = marketRatings.filter { it.targetUid == targetProfileUid }
            if (list.isEmpty()) 0f to 0 else (list.sumOf { it.rating }.toFloat() / list.size) to list.size
        }
        val profileScore = expViewModel.contributorScore(targetProfileUid)
        PublicProfileSheet(
            targetUid = targetProfileUid,
            profile = publicProf,
            fallbackName = fallbackName,
            fallbackPhoto = fallbackPhoto,
            contributorScore = profileScore,
            levelTitle = expViewModel.levelForScore(profileScore),
            marketRatingAvg = rAvg,
            marketRatingCount = rCount,
            currentUserId = currentUser?.uid,
            isModerator = expViewModel.isModerator,
            onSendPrivateMessage = { peerUid, peerName ->
                expViewModel.startChatWithOffer(
                    peerUserId = peerUid,
                    peerName = peerName,
                    contextType = "DIRECT",
                    contextId = "direct_${peerUid.take(16)}",
                    contextTitle = "Chat con $peerName",
                    initialMessage = "Hola $peerName"
                )
            },
            onSetBadge = { uid, badge -> expViewModel.setUserBadge(uid, badge) },
            onDismiss = { expViewModel.openPublicProfile(null) }
        )
    }

    // Community Post Comments Sheet
    val commentPost = activeCommentPost
    if (commentPost != null) {
        CommunityCommentsSheet(
            post = commentPost,
            comments = communityComments.filter { it.postId == commentPost.id },
            commentReactions = commentReactions.filter { it.postId == commentPost.id },
            publicProfiles = publicProfiles,
            currentUserId = currentUser?.uid,
            onOpenPublicProfile = { expViewModel.openPublicProfile(it) },
            onSubmitComment = { text, replyTo ->
                expViewModel.publishCommunityComment(commentPost.id, text, replyTo)
            },
            onToggleCommentLike = { expViewModel.toggleCommentLike(it) },
            onDeleteComment = { expViewModel.deleteCommunityComment(it) },
            onReportComment = { c ->
                expViewModel.openReportDialog("COMMUNITY_COMMENT", c.id, c.text.take(80))
            },
            onDismiss = { expViewModel.openCommentsForPost(null) }
        )
    }

    // First Launch 20-Language Selector Dialog
    if (!hasChosenLanguage || showLanguagePicker) {
        FirstLaunchLanguageDialog(
            currentLanguage = appLanguage,
            onSelectLanguage = { lang ->
                AppPreferences.setAppLanguage(context, lang)
                showLanguagePicker = false
            },
            onDismiss = {
                if (hasChosenLanguage) showLanguagePicker = false
            }
        )
    }

    // Global Search Sheet (#44)
    if (showGlobalSearch) {
        GlobalSearchSheet(
            businesses = businesses,
            medicineReports = medicineReports,
            marketListings = marketListings,
            jobOffers = jobOffers,
            newsItems = newsItems,
            publicProfiles = publicProfiles,
            language = appLanguage,
            uiStrings = uiStrings,
            onOpenBusiness = { biz -> viewModel.openBusinessDetail(biz) },
            onOpenMedicineBoard = { viewModel.openServicesHub(ServiceHubSection.STATIONS) },
            onOpenMarket = { viewModel.selectTab(MainTab.MARKET) },
            onOpenJobs = { viewModel.selectTab(MainTab.JOBS) },
            onOpenNews = { viewModel.selectTab(MainTab.NEWS) },
            onOpenTourStop = { idx -> expViewModel.setActiveTourStop(idx); viewModel.selectTab(MainTab.TOURISM) },
            onOpenPublicProfile = { uid -> expViewModel.openPublicProfile(uid) },
            onDismiss = { showGlobalSearch = false }
        )
    }

    // AI Tourist Guide Sheet
    if (showAiGuideSheet) {
        AiTouristGuideSheet(
            turns = aiGuideTurns,
            uiState = aiGuideState,
            language = appLanguage,
            activeStop = CumanaTourData.HISTORIC_STOPS.getOrNull(activeTourStopIndex),
            onAskQuestion = { q ->
                featureViewModel.askAiTouristGuide(q, appLanguage, CumanaTourData.HISTORIC_STOPS.getOrNull(activeTourStopIndex), weather)
            },
            onReadAloud = { text ->
                expViewModel.audioGuide.speak("ai_guide_${System.currentTimeMillis()}", uiStrings.aiGuideTitle, text, appLanguage)
            },
            onClearHistory = { featureViewModel.clearAiGuideHistory() },
            onOpenLanguagePicker = { showLanguagePicker = true },
            onDismiss = { showAiGuideSheet = false }
        )
    }

    // Automatic & Manual App Update Dialog (v0.1 Beta+)
    val pendingRelease = latestRelease
    if (showUpdateDialog && pendingRelease != null && updateAvailable) {
        AppUpdateDialog(
            release = pendingRelease,
            isMandatory = updateMandatory,
            onInstallUpdate = { url ->
                val opened = AppUpdateHelper.openUpdateLink(context, url)
                if (!opened) {
                    viewModel.notify("No se pudo abrir el enlace de descarga HTTPS")
                }
            },
            onDismiss = {
                if (!updateMandatory) {
                    dismissedUpdateKey = "${pendingRelease.latestVersionName}_${pendingRelease.latestVersionCode}"
                    featureViewModel.dismissUpdateDialog()
                }
            }
        )
    }
}
