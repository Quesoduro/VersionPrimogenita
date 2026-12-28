package com.example.ui.components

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Bloodtype
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.cloud.CloudBloodRequest
import com.example.data.cloud.CloudGratitudeEntry
import com.example.data.cloud.CloudNeighborhoodGroup
import com.example.data.cloud.CloudNeighborhoodGroupMessage
import com.example.data.cloud.CloudPanicAlert
import com.example.data.cloud.CloudPetAdoption
import com.example.data.cloud.CloudTrashReport
import com.example.ui.theme.ChickYellow
import com.example.ui.theme.ChickYellowSoft
import com.example.ui.theme.CoralDeep
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.CoralSunset
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NightCoralSoft
import com.example.ui.theme.NightGreenSoft
import com.example.ui.theme.NightYellowSoft
import com.example.ui.theme.OpenGreen
import com.example.ui.theme.OpenGreenSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WhatsAppGreen
import com.example.util.CUMANA_SECTORS
import com.example.util.DeviceActions
import com.example.util.EmergencyContact

// #15 Emergency Panic Alert Bar & Trigger Dialog
@Composable
fun SosPanicStrip(
    activeAlerts: List<CloudPanicAlert>,
    emergencyContacts: List<EmergencyContact>,
    currentUserId: String?,
    onTriggerPanic: (sector: String, note: String) -> Unit,
    onResolvePanic: (String) -> Unit
) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val isDark = LocalIsDarkTheme.current
    var showDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(if (isDark) NightCoralSoft else CoralSoft)
            .border(1.5.dp, CoralDeep, RoundedCornerShape(18.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Botón de pánico vecinal", style = MaterialTheme.typography.titleSmall, color = cs.onSurface, fontWeight = FontWeight.Bold)
                Text(
                    "Alerta en vivo a vecinos cercanos y ${emergencyContacts.size} contacto(s) de confianza.",
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant
                )
            }
            Button(
                onClick = { showDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = CoralDeep, contentColor = PureWhite),
                modifier = Modifier.height(48.dp).testTag("community_sos_panic_button")
            ) {
                Icon(Icons.Rounded.Warning, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("SOS")
            }
        }

        activeAlerts.filter { it.active }.take(2).forEach { alert ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(cs.surface)
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("⚠️ ${alert.authorName} · ${alert.sector}", style = MaterialTheme.typography.labelLarge, color = CoralDeep, fontWeight = FontWeight.Bold)
                    Text(alert.note, style = MaterialTheme.typography.bodySmall, color = cs.onSurface)
                }
                if (alert.authorUid == currentUserId) {
                    OutlinedButton(onClick = { onResolvePanic(alert.id) }, modifier = Modifier.height(48.dp)) {
                        Text("Ya estoy bien")
                    }
                } else {
                    OutlinedButton(
                        onClick = { DeviceActions.openExternalMap(context, alert.lat, alert.lng, "SOS ${alert.authorName}") },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Mapa")
                    }
                }
            }
        }
    }

    if (showDialog) {
        var sector by remember { mutableStateOf(CUMANA_SECTORS.drop(1).firstOrNull() ?: "Centro") }
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Activar alerta SOS vecinal") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Se enviará alerta en tiempo real a Primogénita y acceso directo a tus contactos SOS.", style = MaterialTheme.typography.bodySmall)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CUMANA_SECTORS.drop(1).forEach { s ->
                            CategoryHeaderChip(s, sector == s, { sector = s }, accentSelected = NavyDeep)
                        }
                    }
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("¿Qué ocurre? (ej. urgencia médica)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (emergencyContacts.isNotEmpty()) {
                        emergencyContacts.firstOrNull()?.let { first ->
                            OutlinedButton(
                                onClick = {
                                    DeviceActions.openWhatsApp(context, first.phone, "SOS desde Primogénita en $sector: ${note.ifBlank { "Necesito ayuda urgente" }}")
                                },
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("Avisar por WhatsApp a ${first.name}")
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onTriggerPanic(sector, note.ifBlank { "Emergencia vecinal activada" })
                        showDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralDeep, contentColor = PureWhite)
                ) {
                    Text("Enviar SOS ahora")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Cancelar") }
            }
        )
    }
}

// #14 Private Condo / Consejo Comunal Groups Tab
@Composable
fun CondoGroupsTab(
    groups: List<CloudNeighborhoodGroup>,
    activeGroup: CloudNeighborhoodGroup?,
    messages: List<CloudNeighborhoodGroupMessage>,
    currentUserId: String?,
    onSelectGroup: (CloudNeighborhoodGroup?) -> Unit,
    onCreateGroup: (name: String, sector: String, desc: String) -> Unit,
    onJoinGroup: (code: String) -> Unit,
    onSendMessage: (groupId: String, text: String, urgent: Boolean) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current
    var showCreate by remember { mutableStateOf(false) }
    var joinCode by remember { mutableStateOf("") }

    if (activeGroup != null) {
        var draft by remember { mutableStateOf("") }
        var urgent by remember { mutableStateOf(false) }
        Column(
            modifier = Modifier.fillMaxSize().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(onClick = { onSelectGroup(null) }) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver a grupos", tint = cs.onSurface)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(activeGroup.name, style = MaterialTheme.typography.titleMedium, color = cs.onSurface, fontWeight = FontWeight.Bold)
                    Text("${activeGroup.sector} · Código: ${activeGroup.inviteCode} · ${activeGroup.memberUids.size} vecinos", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                }
                OutlinedButton(
                    onClick = { DeviceActions.copyToClipboard(context, "Código grupo", activeGroup.inviteCode) },
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Copiar")
                }
            }
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(messages, key = { it.id }) { m ->
                    val mine = m.senderId == currentUserId
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                when {
                                    m.urgent -> CoralSoft
                                    mine -> NavyDeep
                                    else -> cs.surface
                                }
                            )
                            .border(1.dp, if (m.urgent) CoralDeep else cs.outline, RoundedCornerShape(14.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = if (m.urgent) "🚨 ${m.senderName} · URGENTE" else m.senderName,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (mine && !m.urgent) ChickYellow else if (m.urgent) CoralDeep else cs.onSurfaceVariant,
                            fontWeight = FontWeight.Bold
                        )
                        Text(m.text, style = MaterialTheme.typography.bodyMedium, color = if (mine && !m.urgent) PureWhite else cs.onSurface)
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                CategoryHeaderChip("Urgente", urgent, { urgent = !urgent }, accentSelected = CoralDeep, contentSelected = PureWhite)
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("Mensaje al edificio o calle...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ChickYellow)
                        .clickable {
                            if (draft.isNotBlank()) {
                                onSendMessage(activeGroup.id, draft, urgent)
                                draft = ""
                                urgent = false
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Enviar mensaje al grupo", tint = NavyDeep)
                }
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(cs.surface)
                    .border(1.dp, cs.outline, RoundedCornerShape(18.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Condominios y Consejos Comunales", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                Text("Espacios cerrados con código de invitación por edificio, residencia o calle.", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = joinCode,
                        onValueChange = { joinCode = it },
                        label = { Text("Código (ej. SUC-A1B2)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = { onJoinGroup(joinCode); joinCode = "" },
                        colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = PureWhite),
                        modifier = Modifier.height(52.dp)
                    ) {
                        Text("Unirme")
                    }
                }
                OutlinedButton(onClick = { showCreate = !showCreate }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (showCreate) "Cerrar formulario" else "Crear grupo privado")
                }
                if (showCreate) {
                    var gName by remember { mutableStateOf("") }
                    var gSector by remember { mutableStateOf("Centro") }
                    var gDesc by remember { mutableStateOf("") }
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CUMANA_SECTORS.drop(1).forEach { sec ->
                            CategoryHeaderChip(sec, gSector == sec, { gSector = sec }, accentSelected = ChickYellow, contentSelected = NavyDeep)
                        }
                    }
                    OutlinedTextField(value = gName, onValueChange = { gName = it }, label = { Text("Nombre (ej. Res. Las Aves)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = gDesc, onValueChange = { gDesc = it }, label = { Text("Descripción") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            onCreateGroup(gName, gSector, gDesc)
                            gName = ""
                            gDesc = ""
                            showCreate = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CoralSunset, contentColor = PureWhite),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Crear grupo y generar código")
                    }
                }
            }
        }
        if (groups.isEmpty()) {
            item {
                EmptyStateCard(Icons.Rounded.Groups, "Sin grupos aún", "Crea uno o ingresa un código de invitación.")
            }
        } else {
            items(groups, key = { it.id }) { grp ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(cs.surface)
                        .border(1.dp, cs.outline, RoundedCornerShape(16.dp))
                        .clickable { onSelectGroup(grp) }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Groups, contentDescription = null, tint = NavyDeep, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(grp.name, style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                        Text("${grp.sector} · Código: ${grp.inviteCode} · ${grp.memberUids.size} miembros", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                    }
                    Text("Abrir", style = MaterialTheme.typography.labelLarge, color = CoralSunset, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// #16 Pet Adoptions Tab
@Composable
fun PetAdoptionsTab(
    items: List<CloudPetAdoption>,
    currentUserId: String?,
    isModerator: Boolean,
    onPublish: (name: String, species: String, age: String, sector: String, vaccines: String, shelter: String, wa: String, desc: String, photo: Uri?) -> Unit,
    onToggleStatus: (CloudPetAdoption) -> Unit,
    onDelete: (String) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current
    var showForm by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Adopción animal en Cumaná", style = MaterialTheme.typography.titleMedium, color = cs.onBackground)
                Button(
                    onClick = { showForm = !showForm },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralSunset, contentColor = PureWhite),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(if (showForm) "Cerrar" else "+ Publicar")
                }
            }
        }
        if (showForm) {
            item {
                var petName by remember { mutableStateOf("") }
                var species by remember { mutableStateOf("PERRO") }
                var age by remember { mutableStateOf("") }
                var sector by remember { mutableStateOf("Centro") }
                var vaccines by remember { mutableStateOf("") }
                var shelter by remember { mutableStateOf("") }
                var wa by remember { mutableStateOf("") }
                var desc by remember { mutableStateOf("") }
                var photoUri by remember { mutableStateOf<Uri?>(null) }
                val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
                    if (uri != null) photoUri = uri
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(cs.surface)
                        .border(1.dp, cs.outline, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("PERRO", "GATO", "OTRO").forEach { sp ->
                            CategoryHeaderChip(sp, species == sp, { species = sp }, accentSelected = NavyDeep)
                        }
                    }
                    OutlinedTextField(value = petName, onValueChange = { petName = it }, label = { Text("Nombre") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = age, onValueChange = { age = it }, label = { Text("Edad") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = wa, onValueChange = { wa = it }, label = { Text("WhatsApp") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = vaccines, onValueChange = { vaccines = it }, label = { Text("Vacunas / esterilización") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = shelter, onValueChange = { shelter = it }, label = { Text("Refugio o rescatista") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Historia y requisitos") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CUMANA_SECTORS.drop(1).forEach { s ->
                            CategoryHeaderChip(s, sector == s, { sector = s }, accentSelected = ChickYellow, contentSelected = NavyDeep)
                        }
                    }
                    OutlinedButton(
                        onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (photoUri != null) "Foto lista" else "Agregar foto")
                    }
                    Button(
                        onClick = {
                            onPublish(petName, species, age, sector, vaccines, shelter, wa, desc, photoUri)
                            showForm = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = OpenGreen, contentColor = PureWhite),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Publicar en adopción")
                    }
                }
            }
        }
        if (items.isEmpty()) {
            item { EmptyStateCard(Icons.Rounded.Pets, "Sin mascotas en adopción", "Los refugios y rescatistas pueden publicar aquí.") }
        } else {
            items(items, key = { it.id }) { pet ->
                val canManage = (currentUserId != null && pet.authorUid == currentUserId) || isModerator
                val adopted = pet.status == "ADOPTADO"
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(cs.surface)
                        .border(1.dp, if (adopted) OpenGreen else cs.outline, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        StatusPill(pet.species, ChickYellowSoft, NavyDeep)
                        StatusPill(if (adopted) "Adoptado" else "Disponible", if (adopted) OpenGreenSoft else CoralSoft, if (adopted) OpenGreen else CoralDeep)
                    }
                    Text("${pet.petName} · ${pet.ageLabel.ifBlank { "Edad por confirmar" }}", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                    if (!pet.photoDataUrl.isNullOrBlank()) {
                        DecodedPhotoImage(pet.photoDataUrl, pet.petName, modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(12.dp)))
                    }
                    Text(pet.description, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                    Text("Vacunas: ${pet.vaccinesInfo.ifBlank { "Al día / consultar" }} · ${pet.shelterName.ifBlank { pet.authorName }} (${pet.sector})", style = MaterialTheme.typography.labelSmall, color = cs.onSurface)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (pet.whatsapp.isNotBlank()) {
                            Button(
                                onClick = { DeviceActions.openWhatsApp(context, pet.whatsapp, "Hola, quiero adoptar a ${pet.petName} (Primogénita).") },
                                colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = PureWhite),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text("Adoptar (WhatsApp)")
                            }
                        }
                        if (canManage) {
                            OutlinedButton(onClick = { onToggleStatus(pet) }, modifier = Modifier.height(48.dp)) {
                                Text(if (adopted) "Reabrir" else "Adoptado")
                            }
                            IconButton(onClick = { onDelete(pet.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Eliminar", tint = CoralDeep)
                            }
                        }
                    }
                }
            }
        }
    }
}

// #17 Blood Bank Urgent Donors Tab
@Composable
fun BloodBankTab(
    items: List<CloudBloodRequest>,
    currentUserId: String?,
    isModerator: Boolean,
    onPublish: (type: String, patient: String, hospital: String, units: Int, urgency: String, wa: String, note: String) -> Unit,
    onToggleStatus: (CloudBloodRequest) -> Unit,
    onDelete: (String) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current
    var showForm by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Banco de sangre urgente", style = MaterialTheme.typography.titleMedium, color = cs.onBackground)
                Button(
                    onClick = { showForm = !showForm },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralDeep, contentColor = PureWhite),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(if (showForm) "Cerrar" else "+ Solicitar")
                }
            }
        }
        if (showForm) {
            item {
                var bloodType by remember { mutableStateOf("O+") }
                var patient by remember { mutableStateOf("") }
                var hospital by remember { mutableStateOf("HUAPA Cumaná") }
                var units by remember { mutableIntStateOf(2) }
                var urgency by remember { mutableStateOf("URGENTE") }
                var wa by remember { mutableStateOf("") }
                var note by remember { mutableStateOf("") }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(cs.surface)
                        .border(1.dp, CoralDeep, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("O+", "O-", "A+", "A-", "B+", "B-", "AB+", "AB-").forEach { bt ->
                            CategoryHeaderChip(bt, bloodType == bt, { bloodType = bt }, accentSelected = CoralDeep, contentSelected = PureWhite)
                        }
                    }
                    OutlinedTextField(value = patient, onValueChange = { patient = it }, label = { Text("Paciente") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = hospital, onValueChange = { hospital = it }, label = { Text("Hospital / Clínica") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = wa, onValueChange = { wa = it }, label = { Text("Teléfono / WhatsApp") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedButton(onClick = { units = (units % 6) + 1 }, modifier = Modifier.height(52.dp)) {
                            Text("$units unid.")
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("CRITICA", "URGENTE", "NORMAL").forEach { u ->
                            CategoryHeaderChip(u, urgency == u, { urgency = u }, accentSelected = NavyDeep)
                        }
                    }
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Horario de banco de sangre / indicaciones") }, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            onPublish(bloodType, patient, hospital, units, urgency, wa, note)
                            showForm = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CoralDeep, contentColor = PureWhite),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Publicar solicitud")
                    }
                }
            }
        }
        if (items.isEmpty()) {
            item { EmptyStateCard(Icons.Rounded.Bloodtype, "Sin solicitudes activas", "Publica aquí si necesitas donantes para el HUAPA o clínicas.") }
        } else {
            items(items, key = { it.id }) { req ->
                val canManage = (currentUserId != null && req.authorUid == currentUserId) || isModerator
                val done = req.status == "CUBIERTO"
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(cs.surface)
                        .border(1.5.dp, if (done) OpenGreen else CoralDeep, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        StatusPill("Tipo ${req.bloodType} · ${req.unitsNeeded} unid.", CoralSoft, CoralDeep)
                        StatusPill(if (done) "Cubierto" else req.urgency, if (done) OpenGreenSoft else ChickYellowSoft, if (done) OpenGreen else NavyDeep)
                    }
                    Text("${req.patientName} · ${req.hospital}", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                    if (req.note.isNotBlank()) Text(req.note, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { DeviceActions.openWhatsApp(context, req.whatsapp, "Hola, puedo donar sangre tipo ${req.bloodType} para ${req.patientName} en ${req.hospital}.") },
                            colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = PureWhite),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("Puedo donar")
                        }
                        if (canManage) {
                            OutlinedButton(onClick = { onToggleStatus(req) }, modifier = Modifier.height(48.dp)) {
                                Text(if (done) "Reabrir" else "Cubierto")
                            }
                            IconButton(onClick = { onDelete(req.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Eliminar", tint = CoralDeep)
                            }
                        }
                    }
                }
            }
        }
    }
}

// #18 Urban Trash Truck Reports Tab
@Composable
fun TrashReportsTab(
    items: List<CloudTrashReport>,
    currentUserId: String?,
    isModerator: Boolean,
    onPublish: (sector: String, dayLabel: String, status: String, note: String) -> Unit,
    onDelete: (String) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    var sector by remember { mutableStateOf("Centro") }
    var dayLabel by remember { mutableStateOf("Hoy") }
    var status by remember { mutableStateOf("PASANDO_AHORA") }
    var note by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(cs.surface)
                    .border(1.dp, cs.outline, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Reportar camión del aseo urbano", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CUMANA_SECTORS.drop(1).forEach { s ->
                        CategoryHeaderChip(s, sector == s, { sector = s }, accentSelected = NavyDeep)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("PASANDO_AHORA" to "Pasando ahora", "PASO_HOY" to "Ya pasó", "RETRASADO" to "Retrasado").forEach { (code, label) ->
                        CategoryHeaderChip(label, status == code, { status = code }, accentSelected = OpenGreen)
                    }
                }
                OutlinedTextField(value = dayLabel, onValueChange = { dayLabel = it }, label = { Text("Día / frecuencia (ej. Martes y Viernes)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Calle o referencia") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = { onPublish(sector, dayLabel, status, note); note = "" },
                    colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = PureWhite),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Avisar a vecinos de $sector")
                }
            }
        }
        if (items.isEmpty()) {
            item { EmptyStateCard(Icons.Rounded.CleaningServices, "Sin avisos recientes", "Avisa cuando pase el camión del aseo por tu calle.") }
        } else {
            items(items, key = { it.id }) { rep ->
                val canDelete = (currentUserId != null && rep.authorUid == currentUserId) || isModerator
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(cs.surface)
                        .border(1.dp, cs.outline, RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("${rep.sector} · ${rep.dayLabel}", style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                        Text(
                            when (rep.status) {
                                "PASANDO_AHORA" -> "🟢 Camión pasando ahora"
                                "PASO_HOY" -> "✅ Ya recogió hoy"
                                else -> "🟠 Ruta con retraso"
                            } + if (rep.note.isNotBlank()) " · ${rep.note}" else "",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                    if (canDelete) {
                        IconButton(onClick = { onDelete(rep.id) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Eliminar", tint = CoralDeep)
                        }
                    }
                }
            }
        }
    }
}

// #19 Neighborhood Gratitude Wall Tab
@Composable
fun GratitudeWallTab(
    items: List<CloudGratitudeEntry>,
    currentUserId: String?,
    isModerator: Boolean,
    onPublish: (recipient: String, sector: String, category: String, message: String) -> Unit,
    onDelete: (String) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val isDark = LocalIsDarkTheme.current
    var recipient by remember { mutableStateOf("") }
    var sector by remember { mutableStateOf("Centro") }
    var category by remember { mutableStateOf("AYUDA") }
    var message by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isDark) NightYellowSoft else ChickYellowSoft)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Muro de agradecimientos vecinales", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("TRASLADO" to "Traslado", "MEDICINA" to "Medicina", "HERRAMIENTA" to "Herramienta", "AYUDA" to "Otro").forEach { (c, l) ->
                        CategoryHeaderChip(l, category == c, { category = c }, accentSelected = NavyDeep)
                    }
                }
                OutlinedTextField(value = recipient, onValueChange = { recipient = it }, label = { Text("¿A qué vecino agradeces?") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text("Cuéntanos cómo te ayudó") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = { onPublish(recipient, sector, category, message); recipient = ""; message = "" },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralSunset, contentColor = PureWhite),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Rounded.VolunteerActivism, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Dar las gracias públicamente")
                }
            }
        }
        if (items.isEmpty()) {
            item { EmptyStateCard(Icons.Rounded.Favorite, "Sé el primero en agradecer", "Reconoce la solidaridad en Cumaná y Sucre.") }
        } else {
            items(items, key = { it.id }) { entry ->
                val canDelete = (currentUserId != null && entry.authorUid == currentUserId) || isModerator
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(cs.surface)
                        .border(1.dp, ChickYellow, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("💛 Gracias a ${entry.recipientName}", style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                        Text(entry.message, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
                        Text("${entry.category} · Por ${entry.authorName} (${entry.sector})", style = MaterialTheme.typography.labelSmall, color = cs.primary)
                    }
                    if (canDelete) {
                        IconButton(onClick = { onDelete(entry.id) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Eliminar", tint = CoralDeep)
                        }
                    }
                }
            }
        }
    }
}
