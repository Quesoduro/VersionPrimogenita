package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.cloud.CloudAppRelease
import com.example.data.cloud.CloudPublicProfile
import com.example.data.cloud.CloudTechnicianAvailability
import com.example.data.cloud.CloudVerificationRequest
import com.example.data.cloud.GoogleSignInButton
import com.example.data.cloud.signOutUser
import com.example.data.local.BusinessEntity
import com.example.data.local.UserProfileEntity
import com.example.ui.theme.ChickYellow
import com.example.ui.theme.ChickYellowSoft
import com.example.ui.theme.CoralDeep
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.CoralSunset
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavySoft
import com.example.ui.theme.NightCoralSoft
import com.example.ui.theme.NightYellowSoft
import com.example.ui.theme.OpenGreen
import com.example.ui.theme.PureWhite
import com.example.ui.theme.ThemeMode
import com.example.util.AppUpdateHelper
import com.example.util.AudioGuideLanguage
import com.example.util.CUMANA_SECTORS
import com.example.util.EmergencyContact
import com.google.firebase.auth.FirebaseUser

data class PersonalStatsSummary(
    val reportsCount: Int = 0,
    val visitedSpotsCount: Int = 0,
    val reviewsCount: Int = 0,
    val helpersCount: Int = 0
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSheet(
    user: FirebaseUser?,
    profile: UserProfileEntity,
    favoriteBusinesses: List<BusinessEntity>,
    isSyncing: Boolean,
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    dataSaverEnabled: Boolean = false,
    ultraLightModeEnabled: Boolean = false,
    seniorModeEnabled: Boolean = false,
    autoAudioGpsEnabled: Boolean = false,
    autoArchiveSoldChats: Boolean = true,
    favoriteWidgetSector: String = "Centro",
    appLanguage: AudioGuideLanguage = AudioGuideLanguage.ES,
    emergencyContacts: List<EmergencyContact> = emptyList(),
    blockedUserIds: Set<String> = emptySet(),
    publicProfiles: Map<String, CloudPublicProfile> = emptyMap(),
    personalStats: PersonalStatsSummary = PersonalStatsSummary(),
    myVerificationRequests: List<CloudVerificationRequest> = emptyList(),
    onChangeThemeMode: (ThemeMode) -> Unit = {},
    onToggleDataSaver: (Boolean) -> Unit = {},
    onToggleUltraLightMode: (Boolean) -> Unit = {},
    onToggleSeniorMode: (Boolean) -> Unit = {},
    onToggleAutoAudioGps: (Boolean) -> Unit = {},
    onToggleAutoArchiveSoldChats: (Boolean) -> Unit = {},
    onSelectFavoriteWidgetSector: (String) -> Unit = {},
    onOpenLanguageSelector: () -> Unit = {},
    onAddEmergencyContact: (String, String) -> Unit = { _, _ -> },
    onRemoveEmergencyContact: (String) -> Unit = {},
    onUnblockUser: (String) -> Unit = {},
    onSubmitVerificationRequest: (String, String, String, String, String) -> Unit = { _, _, _, _, _ -> },
    myTechAvailability: CloudTechnicianAvailability? = null,
    onSetTechAvailability: (Boolean, String, String, String, String) -> Unit = { _, _, _, _, _ -> },
    onSaveProfile: (String, String, String, String, Double, Double) -> Unit,
    onToggleAlert: (String, Boolean) -> Unit,
    onSyncNow: () -> Unit,
    onOpenFavorite: (BusinessEntity) -> Unit,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    contributorScore: Int = 0,
    isModerator: Boolean = false,
    onOpenAlerts: () -> Unit = {},
    onOpenInbox: () -> Unit = {},
    onOpenModeration: () -> Unit = {},
    avatarDataUrl: String? = null,
    isUploadingAvatar: Boolean = false,
    onPickAvatar: (Uri) -> Unit = {},
    latestRelease: CloudAppRelease? = null,
    isCheckingUpdate: Boolean = false,
    updateStatusMessage: String? = null,
    updateStatusIsError: Boolean = false,
    onCheckUpdates: () -> Unit = {},
    onInstallUpdate: (String) -> Unit = {},
    onOpenSocialWall: (Int) -> Unit = {},
    onOpenReels: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val isDark = LocalIsDarkTheme.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var localAvatarPreviewUri by remember { mutableStateOf<Uri?>(null) }
    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            localAvatarPreviewUri = uri
            onPickAvatar(uri)
        }
    }

    val initialName = remember(profile.displayName, user?.displayName) {
        val saved = profile.displayName.trim()
        if (saved.isNotBlank() && !saved.equals("Vecino", ignoreCase = true)) saved
        else user?.displayName?.trim().takeUnless { it.isNullOrBlank() } ?: saved
    }
    var name by remember(initialName) { mutableStateOf(initialName) }
    var trade by remember(profile.trade) { mutableStateOf(profile.trade) }
    var phone by remember(profile.phone) { mutableStateOf(profile.phone) }
    var bio by remember(profile.bio) { mutableStateOf(profile.bio) }
    var techAvailNow by remember(myTechAvailability) { mutableStateOf(myTechAvailability?.availableNow ?: false) }
    var techCategory by remember(myTechAvailability) { mutableStateOf(myTechAvailability?.tradeCategory ?: "ELECTRICISTA") }
    var techZone by remember(myTechAvailability) { mutableStateOf(myTechAvailability?.zone ?: "Centro") }
    var showVerifyForm by remember { mutableStateOf(false) }
    var verifType by remember { mutableStateOf("COMERCIO") }
    var verifBizName by remember { mutableStateOf("") }
    var verifDocRef by remember { mutableStateOf("") }
    var verifWa by remember(phone) { mutableStateOf(phone) }
    var sosContactName by remember { mutableStateOf("") }
    var sosContactPhone by remember { mutableStateOf("") }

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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                UserAvatar(
                    name = name,
                    photoDataUrl = localAvatarPreviewUri?.toString() ?: avatarDataUrl,
                    size = 56.dp,
                    onClick = if (user != null) {
                        { avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
                    } else null
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Mi perfil", style = MaterialTheme.typography.headlineSmall, color = cs.onSurface)
                    Text(
                        text = user?.email ?: "Offline",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, stringResource(R.string.cd_close), tint = cs.onSurfaceVariant)
                }
            }

            if (user != null) {
                OutlinedButton(
                    onClick = {
                        avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    enabled = !isUploadingAvatar,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isUploadingAvatar) "Subiendo foto..." else "Cambiar foto de perfil")
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onOpenSocialWall(0) },
                        colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = PureWhite),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("Mi Muro / Amigos", maxLines = 1)
                    }
                    Button(
                        onClick = { onOpenReels() },
                        colors = ButtonDefaults.buttonColors(containerColor = CoralSunset, contentColor = PureWhite),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("Reels", maxLines = 1)
                    }
                }
            }

            // Google Sign-In / Sync status box
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (user != null) {
                            if (isDark) cs.surfaceVariant else NavySoft
                        } else {
                            if (isDark) NightYellowSoft else ChickYellowSoft
                        }
                    )
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (user != null) {
                    Text("Conectado", style = MaterialTheme.typography.labelLarge, color = cs.onSurface)
                    Text(profile.lastSyncLabel, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onSyncNow,
                            enabled = !isSyncing,
                            colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = PureWhite),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Sync, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isSyncing) "Sincronizando..." else "Sincronizar")
                        }
                        OutlinedButton(
                            onClick = {
                                signOutUser(credentialManager, scope) {
                                    onAuthError("Sesión cerrada · Modo offline activo")
                                }
                            },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Logout, null, tint = CoralSunset, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Salir", color = CoralSunset)
                        }
                    }
                } else {
                    Text("Inicia sesión", style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                    GoogleSignInButton(
                        onAuthSuccess = onAuthSuccess,
                        onAuthError = onAuthError,
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    )
                }
            }

            // Appearance, Language, Accessibility & Data Saver
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(cs.surfaceVariant)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Idioma, accesibilidad y datos", style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                OutlinedButton(
                    onClick = onOpenLanguageSelector,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("${appLanguage.flagEmoji} ${appLanguage.nativeLabel} · Cambiar idioma (20)")
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ThemeMode.entries.forEach { mode ->
                        CategoryHeaderChip(
                            label = mode.label,
                            selected = themeMode == mode,
                            onClick = { onChangeThemeMode(mode) },
                            accentSelected = ChickYellow,
                            contentSelected = NavyDeep
                        )
                    }
                }
                AlertSwitchRow("Ahorro de datos (no cargar fotos auto.)", dataSaverEnabled, onToggleDataSaver)
                AlertSwitchRow("Modo ultra ligero (solo texto / baja señal)", ultraLightModeEnabled, onToggleUltraLightMode)
                AlertSwitchRow("Modo adulto mayor / alto contraste", seniorModeEnabled, onToggleSeniorMode)
                AlertSwitchRow("Audioguía automática por GPS (<80 m)", autoAudioGpsEnabled, onToggleAutoAudioGps)
                AlertSwitchRow("Archivar chats de artículos vendidos", autoArchiveSoldChats, onToggleAutoArchiveSoldChats)
                Text("Sector favorito (Widget inicio)", style = MaterialTheme.typography.labelLarge, color = cs.onSurface)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CUMANA_SECTORS.drop(1).forEach { sec ->
                        CategoryHeaderChip(
                            label = sec,
                            selected = favoriteWidgetSector == sec,
                            onClick = { onSelectFavoriteWidgetSector(sec) },
                            accentSelected = NavyDeep
                        )
                    }
                }
            }

            // Technician live availability toggle
            if (user != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(cs.surfaceVariant)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Estoy disponible ahora", style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                            Text("Aparecer en Técnicas/SOS en vivo", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                        }
                        Switch(
                            checked = techAvailNow,
                            onCheckedChange = { checked ->
                                techAvailNow = checked
                                onSetTechAvailability(checked, techCategory, techZone, phone, bio.take(80))
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = OpenGreen)
                        )
                    }
                    if (techAvailNow) {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("ELECTRICISTA", "MECANICO", "PLOMERO", "GRUA", "REFRIGERACION", "TECNICO").forEach { cat ->
                                CategoryHeaderChip(
                                    label = cat.lowercase().replaceFirstChar { it.uppercase() },
                                    selected = techCategory == cat,
                                    onClick = {
                                        techCategory = cat
                                        onSetTechAvailability(true, cat, techZone, phone, bio.take(80))
                                    },
                                    accentSelected = NavyDeep
                                )
                            }
                        }
                    }
                }
            }

            if (contributorScore > 0) {
                ContributorBadge(score = contributorScore)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { onDismiss(); onOpenAlerts() },
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f).height(58.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Rounded.Notifications, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text("Alertas", style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false)
                    }
                }
                OutlinedButton(
                    onClick = { onDismiss(); onOpenInbox() },
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f).height(58.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text("Mensajes", style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false)
                    }
                }
                OutlinedButton(
                    onClick = { onDismiss(); onOpenModeration() },
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f).height(58.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text(if (isModerator) "Moderar" else "Reportes", style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false)
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(cs.surfaceVariant)
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LocalDrawableImage(
                    drawableRes = R.drawable.ic_flor_cumana,
                    contentDescription = stringResource(R.string.cd_logo_flor_cumana),
                    modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp))
                )
                Text(
                    text = "Logo JPG",
                    style = MaterialTheme.typography.titleSmall,
                    color = cs.onSurface,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = {
                        val saved = com.example.util.DeviceActions.saveLogoJpg(context)
                        val msg = if (saved) "Logo guardado en Imágenes/Primogenita" else "No se pudo guardar el logo"
                        android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Descargar")
                }
            }

            Text("Mi CV", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = trade, onValueChange = { trade = it }, label = { Text("Oficio") }, modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Teléfono / WhatsApp") }, modifier = Modifier.weight(1f), singleLine = true)
            }
            OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Experiencia") }, modifier = Modifier.fillMaxWidth(), maxLines = 3)
            Button(
                onClick = { onSaveProfile(name, trade, phone, bio, profile.exchangeRate, profile.euroRate) },
                colors = ButtonDefaults.buttonColors(containerColor = CoralSunset, contentColor = PureWhite),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Guardar perfil")
            }

            HorizontalDivider(color = cs.outlineVariant)

            Text("Favoritos (${favoriteBusinesses.size})", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
            if (favoriteBusinesses.isEmpty()) {
                Text("Sin favoritos.", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
            } else {
                favoriteBusinesses.forEach { fav ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(cs.surfaceVariant)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Bookmark, null, tint = CoralSunset, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(fav.name, style = MaterialTheme.typography.labelLarge, color = cs.onSurface)
                            Text("${fav.sector} · ${fav.hoursSummary}", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                        }
                        OutlinedButton(onClick = { onDismiss(); onOpenFavorite(fav) }, modifier = Modifier.height(48.dp)) {
                            Text("Ver")
                        }
                    }
                }
            }

            HorizontalDivider(color = cs.outlineVariant)

            // #50 Personal Yearly Stats Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isDark) NightYellowSoft else ChickYellowSoft)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Tu año en Primogénita", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatMiniPill("Reportes", "${personalStats.reportsCount}", Modifier.weight(1f))
                    StatMiniPill("Turismo", "${personalStats.visitedSpotsCount}", Modifier.weight(1f))
                    StatMiniPill("Reseñas", "${personalStats.reviewsCount}", Modifier.weight(1f))
                    StatMiniPill("Ayudas", "${personalStats.helpersCount}", Modifier.weight(1f))
                }
            }

            // #47 Official Verification Request (Merchant / Employer)
            if (user != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(cs.surfaceVariant)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Verificación oficial", style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                            Text("Para comercios y empleadores de Sucre", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                        }
                        OutlinedButton(
                            onClick = { showVerifyForm = !showVerifyForm },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(if (showVerifyForm) "Ocultar" else "Solicitar")
                        }
                    }
                    if (myVerificationRequests.isNotEmpty()) {
                        myVerificationRequests.take(2).forEach { req ->
                            Text(
                                "• ${req.businessName} (${req.accountType}): ${req.status}" +
                                    if (req.reviewNote.isNotBlank()) " — ${req.reviewNote}" else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant
                            )
                        }
                    }
                    if (showVerifyForm) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CategoryHeaderChip("Comercio", verifType == "COMERCIO", { verifType = "COMERCIO" }, accentSelected = NavyDeep)
                            CategoryHeaderChip("Empleador", verifType == "EMPLEADOR", { verifType = "EMPLEADOR" }, accentSelected = NavyDeep)
                        }
                        OutlinedTextField(
                            value = verifBizName,
                            onValueChange = { verifBizName = it },
                            label = { Text("Nombre del local o empresa") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = verifDocRef,
                            onValueChange = { verifDocRef = it },
                            label = { Text("RIF, cédula o registro comercial") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = verifWa,
                            onValueChange = { verifWa = it },
                            label = { Text("WhatsApp de confirmación") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                onSubmitVerificationRequest(verifType, "", verifBizName, verifDocRef, verifWa)
                                verifBizName = ""
                                verifDocRef = ""
                                showVerifyForm = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = PureWhite),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("Enviar al moderador")
                        }
                    }
                }
            }

            // #15 SOS Trusted Emergency Contacts
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isDark) NightCoralSoft else CoralSoft)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Contactos de emergencia SOS (${emergencyContacts.size}/5)", style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                emergencyContacts.forEach { contact ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${contact.name} · ${contact.phone}", style = MaterialTheme.typography.bodySmall, color = cs.onSurface, modifier = Modifier.weight(1f))
                        IconButton(onClick = { onRemoveEmergencyContact(contact.id) }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Quitar contacto", tint = CoralDeep, modifier = Modifier.size(18.dp))
                        }
                    }
                }
                if (emergencyContacts.size < 5) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = sosContactName,
                            onValueChange = { sosContactName = it },
                            label = { Text("Nombre") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = sosContactPhone,
                            onValueChange = { sosContactPhone = it },
                            label = { Text("WhatsApp") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            onAddEmergencyContact(sosContactName, sosContactPhone)
                            sosContactName = ""
                            sosContactPhone = ""
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Agregar contacto de confianza")
                    }
                }
            }

            // #46 Blocked Users Management
            if (blockedUserIds.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(cs.surfaceVariant)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Usuarios bloqueados (${blockedUserIds.size})", style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                    blockedUserIds.forEach { bUid ->
                        val bName = publicProfiles[bUid]?.displayName?.ifBlank { null } ?: "Vecino (${bUid.take(6)})"
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(bName, style = MaterialTheme.typography.bodySmall, color = cs.onSurface, modifier = Modifier.weight(1f))
                            OutlinedButton(onClick = { onUnblockUser(bUid) }, modifier = Modifier.height(48.dp)) {
                                Text("Desbloquear")
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = cs.outlineVariant)

            Text("Alertas", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
            AlertSwitchRow("Servicios (luz/agua)", profile.alertsServicios) { onToggleAlert("SERVICIOS", it) }
            AlertSwitchRow("Tráfico", profile.alertsTrafico) { onToggleAlert("TRAFICO", it) }
            AlertSwitchRow("Cultura", profile.alertsCultura) { onToggleAlert("CULTURA", it) }
            AlertSwitchRow("Comunidad", profile.alertsComunidad) { onToggleAlert("COMUNIDAD", it) }

            HorizontalDivider(color = cs.outlineVariant)

            // App Version & One-Tap Update Card
            val hasNewVersion = AppUpdateHelper.isUpdateAvailable(latestRelease)
            val hasValidUrl = latestRelease != null && AppUpdateHelper.isSafeHttpsUrl(latestRelease.downloadUrl)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (hasNewVersion) (if (isDark) NightYellowSoft else ChickYellowSoft) else cs.surfaceVariant)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        tint = if (hasNewVersion) NavyDeep else cs.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Actualizaciones",
                            style = MaterialTheme.typography.titleSmall,
                            color = cs.onSurface
                        )
                        Text(
                            text = "Versión v${AppUpdateHelper.currentVersionName} (${AppUpdateHelper.currentVersionCode})",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                }
                if (hasNewVersion && latestRelease != null) {
                    Text(
                        text = "Nueva: v${latestRelease.latestVersionName} (${latestRelease.latestVersionCode})",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isDark) ChickYellow else NavyDeep
                    )
                }
                if (!updateStatusMessage.isNullOrBlank()) {
                    Text(
                        text = updateStatusMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (updateStatusIsError) CoralDeep else cs.onSurface,
                        modifier = Modifier.testTag("update_status_text")
                    )
                }
                Button(
                    onClick = {
                        if (hasNewVersion && hasValidUrl && latestRelease != null) {
                            onInstallUpdate(latestRelease.downloadUrl)
                        } else {
                            onCheckUpdates()
                        }
                    },
                    enabled = !isCheckingUpdate,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (hasNewVersion) CoralSunset else NavyDeep,
                        contentColor = PureWhite
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("check_updates_button")
                ) {
                    if (isCheckingUpdate) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = PureWhite,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Buscando...")
                    } else {
                        Icon(Icons.Rounded.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (hasNewVersion && hasValidUrl) "Actualizar ahora" else "Buscar actualizaciones")
                    }
                }
                if (hasNewVersion && hasValidUrl) {
                    TextButton(
                        onClick = onCheckUpdates,
                        enabled = !isCheckingUpdate,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .height(48.dp)
                    ) {
                        Text("Comprobar de nuevo")
                    }
                }
            }
        }
    }
}

@Composable
private fun StatMiniPill(label: String, value: String, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(cs.surface)
            .padding(vertical = 8.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
        Text(label, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant, maxLines = 1)
    }
}

@Composable
private fun AlertSwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = NavyDeep,
                checkedTrackColor = ChickYellow
            )
        )
    }
}
