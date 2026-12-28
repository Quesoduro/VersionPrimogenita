package com.example.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.cloud.AiGuideChatTurn
import com.example.data.cloud.AiGuideUiState
import com.example.data.cloud.AiTouristGuideService
import com.example.data.cloud.CloudAppRelease
import com.example.data.cloud.CloudBloodRequest
import com.example.data.cloud.CloudConfirmation
import com.example.data.cloud.CloudGratitudeEntry
import com.example.data.cloud.CloudNeighborhoodGroup
import com.example.data.cloud.CloudNeighborhoodGroupMessage
import com.example.data.cloud.CloudPanicAlert
import com.example.data.cloud.CloudPetAdoption
import com.example.data.cloud.CloudServiceBooking
import com.example.data.cloud.CloudShoppingList
import com.example.data.cloud.CloudTourBooking
import com.example.data.cloud.CloudTradeQuote
import com.example.data.cloud.CloudTradeRequest
import com.example.data.cloud.CloudTrashReport
import com.example.data.cloud.CloudVerificationRequest
import com.example.data.cloud.FeatureRepository
import com.example.data.local.HistoricTourStop
import com.example.data.local.WeatherCacheEntity
import com.example.util.AppUpdateHelper
import com.example.util.AudioGuideLanguage
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FeatureViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = FeatureRepository(application)
    private val aiGuideService = AiTouristGuideService()
    private var groupMsgJob: Job? = null
    private var aiJob: Job? = null
    private var releaseJob: Job? = null

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 16)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    val confirmations: StateFlow<List<CloudConfirmation>> = repo.observeConfirmations()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val neighborhoodGroups: StateFlow<List<CloudNeighborhoodGroup>> = repo.observeMyNeighborhoodGroups()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _activeGroup = MutableStateFlow<CloudNeighborhoodGroup?>(null)
    val activeGroup: StateFlow<CloudNeighborhoodGroup?> = _activeGroup.asStateFlow()

    private val _activeGroupMessages = MutableStateFlow<List<CloudNeighborhoodGroupMessage>>(emptyList())
    val activeGroupMessages: StateFlow<List<CloudNeighborhoodGroupMessage>> = _activeGroupMessages.asStateFlow()

    val panicAlerts: StateFlow<List<CloudPanicAlert>> = repo.observePanicAlerts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val petAdoptions: StateFlow<List<CloudPetAdoption>> = repo.observePetAdoptions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bloodRequests: StateFlow<List<CloudBloodRequest>> = repo.observeBloodRequests()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val trashReports: StateFlow<List<CloudTrashReport>> = repo.observeTrashReports()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val gratitudeWall: StateFlow<List<CloudGratitudeEntry>> = repo.observeGratitudeWall()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val shoppingLists: StateFlow<List<CloudShoppingList>> = repo.observeMyShoppingLists()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val serviceBookings: StateFlow<List<CloudServiceBooking>> = repo.observeMyServiceBookings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tradeRequests: StateFlow<List<CloudTradeRequest>> = repo.observeTradeRequests()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tradeQuotes: StateFlow<List<CloudTradeQuote>> = repo.observeTradeQuotes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tourBookings: StateFlow<List<CloudTourBooking>> = repo.observeTourBookings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val verificationRequests: StateFlow<List<CloudVerificationRequest>> = repo.observeVerificationRequests()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _aiGuideTurns = MutableStateFlow<List<AiGuideChatTurn>>(emptyList())
    val aiGuideTurns: StateFlow<List<AiGuideChatTurn>> = _aiGuideTurns.asStateFlow()

    private val _aiGuideState = MutableStateFlow<AiGuideUiState>(AiGuideUiState.Idle)
    val aiGuideState: StateFlow<AiGuideUiState> = _aiGuideState.asStateFlow()

    private val _latestRelease = MutableStateFlow<CloudAppRelease?>(null)
    val latestRelease: StateFlow<CloudAppRelease?> = _latestRelease.asStateFlow()

    private val _isCheckingUpdate = MutableStateFlow(false)
    val isCheckingUpdate: StateFlow<Boolean> = _isCheckingUpdate.asStateFlow()

    private val _manualUpdateResult = MutableStateFlow<CloudAppRelease?>(null)
    val manualUpdateResult: StateFlow<CloudAppRelease?> = _manualUpdateResult.asStateFlow()

    private val _updateStatusMessage = MutableStateFlow<String?>(null)
    val updateStatusMessage: StateFlow<String?> = _updateStatusMessage.asStateFlow()

    private val _updateStatusIsError = MutableStateFlow(false)
    val updateStatusIsError: StateFlow<Boolean> = _updateStatusIsError.asStateFlow()

    private val _showUpdateDialog = MutableStateFlow(false)
    val showUpdateDialog: StateFlow<Boolean> = _showUpdateDialog.asStateFlow()

    private val releaseAuthListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        restartReleaseObserver(firebaseAuth.currentUser?.uid)
    }

    init {
        Firebase.auth.addAuthStateListener(releaseAuthListener)
        restartReleaseObserver(Firebase.auth.currentUser?.uid)
    }

    private fun restartReleaseObserver(uid: String?) {
        releaseJob?.cancel()
        if (uid.isNullOrBlank()) {
            _latestRelease.value = null
            return
        }
        releaseJob = viewModelScope.launch {
            repo.observeLatestRelease().collect { rel ->
                _latestRelease.value = rel
            }
        }
    }

    override fun onCleared() {
        Firebase.auth.removeAuthStateListener(releaseAuthListener)
        releaseJob?.cancel()
        super.onCleared()
    }

    private fun currentUid(): String? = Firebase.auth.currentUser?.uid

    fun confirmationCount(targetType: String, targetId: String): Int =
        confirmations.value.count { it.targetType == targetType && it.targetId == targetId }

    fun hasConfirmed(targetType: String, targetId: String): Boolean {
        val uid = currentUid() ?: return false
        return confirmations.value.any {
            it.targetType == targetType && it.targetId == targetId && it.authorUid == uid
        }
    }

    fun toggleConfirmation(targetType: String, targetId: String) {
        viewModelScope.launch {
            val currently = hasConfirmed(targetType, targetId)
            repo.toggleConfirmation(targetType, targetId, currently)
                .onSuccess {
                    _toastEvents.tryEmit(if (currently) "Confirmación retirada" else "Confirmaste que sigue activo")
                }
                .onFailure { _toastEvents.tryEmit(it.message ?: "No se pudo confirmar") }
        }
    }

    // Condo / Consejo Comunal Groups (#14)
    fun openNeighborhoodGroup(group: CloudNeighborhoodGroup?) {
        _activeGroup.value = group
        groupMsgJob?.cancel()
        if (group == null) {
            _activeGroupMessages.value = emptyList()
            return
        }
        groupMsgJob = viewModelScope.launch {
            repo.observeNeighborhoodGroupMessages(group.id).collect {
                _activeGroupMessages.value = it
            }
        }
    }

    fun createNeighborhoodGroup(name: String, sector: String, description: String) {
        if (name.isBlank()) {
            _toastEvents.tryEmit("Escribe el nombre del condominio o consejo comunal")
            return
        }
        viewModelScope.launch {
            repo.createNeighborhoodGroup(name, sector, description)
                .onSuccess { grp ->
                    _toastEvents.tryEmit("Grupo creado · Código: ${grp.inviteCode}")
                    openNeighborhoodGroup(grp)
                }
                .onFailure { _toastEvents.tryEmit(it.message ?: "No se pudo crear el grupo") }
        }
    }

    fun joinNeighborhoodGroup(code: String) {
        viewModelScope.launch {
            repo.joinNeighborhoodGroupByCode(code)
                .onSuccess { _toastEvents.tryEmit("Te uniste al grupo vecinal") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Código no válido") }
        }
    }

    fun sendNeighborhoodGroupMessage(groupId: String, text: String, urgent: Boolean) {
        viewModelScope.launch {
            repo.sendNeighborhoodGroupMessage(groupId, text, urgent)
                .onFailure { _toastEvents.tryEmit(it.message ?: "No se pudo enviar") }
        }
    }

    // Panic Alerts (#15)
    fun triggerPanicAlert(sector: String, note: String, lat: Double, lng: Double) {
        viewModelScope.launch {
            repo.triggerPanicAlert(sector, note, lat, lng)
                .onSuccess { _toastEvents.tryEmit("Alerta SOS vecinal enviada en tiempo real") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "No se pudo activar la alerta") }
        }
    }

    fun resolvePanicAlert(alertId: String) {
        viewModelScope.launch {
            repo.resolvePanicAlert(alertId)
                .onSuccess { _toastEvents.tryEmit("Emergencia marcada como controlada") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "No se pudo actualizar") }
        }
    }

    // Pet Adoptions (#16)
    fun publishPetAdoption(
        petName: String,
        species: String,
        ageLabel: String,
        sector: String,
        vaccinesInfo: String,
        shelterName: String,
        whatsapp: String,
        description: String,
        photoDataUrl: String?
    ) {
        if (petName.isBlank() || description.isBlank()) {
            _toastEvents.tryEmit("Completa nombre y descripción de la mascota")
            return
        }
        viewModelScope.launch {
            repo.publishPetAdoption(petName, species, ageLabel, sector, vaccinesInfo, shelterName, whatsapp, description, photoDataUrl)
                .onSuccess { _toastEvents.tryEmit("Campaña de adopción publicada") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "No se pudo publicar") }
        }
    }

    fun togglePetAdoptionStatus(item: CloudPetAdoption) {
        viewModelScope.launch {
            repo.togglePetAdoptionStatus(item.id, item.status)
                .onSuccess { _toastEvents.tryEmit("Estado de adopción actualizado") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Error al actualizar") }
        }
    }

    fun deletePetAdoption(id: String) {
        viewModelScope.launch {
            repo.deletePetAdoption(id).onSuccess { _toastEvents.tryEmit("Publicación eliminada") }
        }
    }

    // Blood Bank (#17)
    fun publishBloodRequest(
        bloodType: String,
        patientName: String,
        hospital: String,
        unitsNeeded: Int,
        urgency: String,
        whatsapp: String,
        note: String
    ) {
        if (patientName.isBlank() || whatsapp.isBlank()) {
            _toastEvents.tryEmit("Indica nombre del paciente y teléfono de contacto")
            return
        }
        viewModelScope.launch {
            repo.publishBloodRequest(bloodType, patientName, hospital, unitsNeeded, urgency, whatsapp, note)
                .onSuccess { _toastEvents.tryEmit("Solicitud de donantes publicada") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "No se pudo publicar") }
        }
    }

    fun toggleBloodRequestStatus(item: CloudBloodRequest) {
        viewModelScope.launch {
            repo.toggleBloodRequestStatus(item.id, item.status)
                .onSuccess { _toastEvents.tryEmit("Estado de donación actualizado") }
        }
    }

    fun deleteBloodRequest(id: String) {
        viewModelScope.launch {
            repo.deleteBloodRequest(id).onSuccess { _toastEvents.tryEmit("Solicitud eliminada") }
        }
    }

    // Trash Reports (#18)
    fun publishTrashReport(sector: String, dayLabel: String, status: String, note: String) {
        viewModelScope.launch {
            repo.publishTrashReport(sector, dayLabel, status, note)
                .onSuccess { _toastEvents.tryEmit("Aviso de aseo urbano publicado") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "No se pudo publicar") }
        }
    }

    fun deleteTrashReport(id: String) {
        viewModelScope.launch {
            repo.deleteTrashReport(id).onSuccess { _toastEvents.tryEmit("Aviso eliminado") }
        }
    }

    // Gratitude Wall (#19)
    fun publishGratitude(recipientName: String, sector: String, category: String, message: String) {
        if (recipientName.isBlank() || message.isBlank()) {
            _toastEvents.tryEmit("Indica a quién agradeces y el motivo")
            return
        }
        viewModelScope.launch {
            repo.publishGratitude(recipientName, sector, category, message)
                .onSuccess { _toastEvents.tryEmit("¡Gracias publicadas en el muro vecinal!") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "No se pudo publicar") }
        }
    }

    fun deleteGratitude(id: String) {
        viewModelScope.launch {
            repo.deleteGratitude(id).onSuccess { _toastEvents.tryEmit("Entrada eliminada") }
        }
    }

    // Shared Shopping Lists (#23)
    fun createShoppingList(title: String, items: List<String>) {
        if (items.isEmpty()) {
            _toastEvents.tryEmit("Agrega al menos un producto a tu lista")
            return
        }
        viewModelScope.launch {
            repo.createShoppingList(title, items)
                .onSuccess { _toastEvents.tryEmit("Lista de compras guardada") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Error al guardar lista") }
        }
    }

    fun toggleShoppingListItem(list: CloudShoppingList, item: String) {
        viewModelScope.launch {
            val nextChecked = list.checkedItems.toMutableList().apply {
                if (item in this) remove(item) else add(item)
            }
            repo.updateShoppingListItems(list.id, list.items, nextChecked)
        }
    }

    fun joinShoppingListByCode(code: String) {
        viewModelScope.launch {
            repo.joinShoppingListByCode(code)
                .onSuccess { _toastEvents.tryEmit("Lista compartida agregada") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "No se encontró la lista") }
        }
    }

    // Service Bookings (#26)
    fun createServiceBooking(
        businessId: String,
        businessName: String,
        providerUid: String,
        serviceName: String,
        dateSlot: String,
        note: String
    ) {
        if (serviceName.isBlank() || dateSlot.isBlank()) {
            _toastEvents.tryEmit("Selecciona servicio y horario")
            return
        }
        viewModelScope.launch {
            repo.createServiceBooking(businessId, businessName, providerUid, serviceName, dateSlot, note)
                .onSuccess { _toastEvents.tryEmit("Cita solicitada para $dateSlot") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "No se pudo agendar") }
        }
    }

    // Trade Repair Quotes (#27)
    fun publishTradeRequest(category: String, title: String, sector: String, description: String) {
        if (title.isBlank() || description.isBlank()) {
            _toastEvents.tryEmit("Describe la avería para recibir cotizaciones")
            return
        }
        viewModelScope.launch {
            repo.publishTradeRequest(category, title, sector, description)
                .onSuccess { _toastEvents.tryEmit("Solicitud publicada para técnicos locales") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "No se pudo publicar") }
        }
    }

    fun submitTradeQuote(request: CloudTradeRequest, estimatedUsd: Double, note: String, whatsapp: String) {
        if (estimatedUsd <= 0.0) {
            _toastEvents.tryEmit("Indica un monto referencial válido")
            return
        }
        viewModelScope.launch {
            repo.submitTradeQuote(request.id, request.authorUid, estimatedUsd, note, whatsapp)
                .onSuccess { _toastEvents.tryEmit("Cotización enviada") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "No se pudo enviar cotización") }
        }
    }

    fun deleteTradeRequest(id: String) {
        viewModelScope.launch {
            repo.deleteTradeRequest(id).onSuccess { _toastEvents.tryEmit("Solicitud eliminada") }
        }
    }

    // Boat / Toldo Reservations (#39)
    fun createTourBooking(
        targetName: String,
        bookingType: String,
        dateText: String,
        peopleCount: Int,
        whatsapp: String,
        note: String
    ) {
        if (targetName.isBlank() || dateText.isBlank()) {
            _toastEvents.tryEmit("Completa lugar y fecha estimada")
            return
        }
        viewModelScope.launch {
            repo.createTourBooking(targetName, bookingType, dateText, peopleCount, whatsapp, note)
                .onSuccess { _toastEvents.tryEmit("Solicitud de reserva enviada") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "No se pudo registrar reserva") }
        }
    }

    // Verification Requests (#47)
    fun submitVerificationRequest(
        accountType: String,
        businessId: String,
        businessName: String,
        documentRef: String,
        whatsapp: String
    ) {
        if (businessName.isBlank() || documentRef.isBlank()) {
            _toastEvents.tryEmit("Indica nombre del comercio/empresa y RIF o documento")
            return
        }
        viewModelScope.launch {
            repo.submitVerificationRequest(accountType, businessId, businessName, documentRef, whatsapp)
                .onSuccess { _toastEvents.tryEmit("Solicitud de verificación enviada al moderador") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Error al enviar solicitud") }
        }
    }

    fun resolveVerificationRequest(requestId: String, approved: Boolean, reviewNote: String) {
        viewModelScope.launch {
            repo.resolveVerificationRequest(requestId, approved, reviewNote)
                .onSuccess {
                    _toastEvents.tryEmit(if (approved) "Cuenta verificada oficialmente" else "Solicitud rechazada")
                }
                .onFailure { _toastEvents.tryEmit(it.message ?: "No se pudo resolver") }
        }
    }

    // AI Tourist Guide (Firebase AI Logic streaming)
    fun askAiTouristGuide(
        question: String,
        language: AudioGuideLanguage,
        activeStop: HistoricTourStop?,
        weather: WeatherCacheEntity
    ) {
        val clean = question.trim()
        if (clean.isBlank() || _aiGuideState.value is AiGuideUiState.Loading || _aiGuideState.value is AiGuideUiState.Streaming) return
        aiJob?.cancel()
        val historySnapshot = _aiGuideTurns.value
        val userTurn = AiGuideChatTurn("u_${System.currentTimeMillis()}", isUser = true, text = clean)
        _aiGuideTurns.value = historySnapshot + userTurn
        _aiGuideState.value = AiGuideUiState.Loading

        aiJob = viewModelScope.launch {
            try {
                val reply = aiGuideService.sendGuideMessageStream(
                    userMessage = clean,
                    historyTurns = historySnapshot,
                    language = language,
                    weather = weather,
                    currentStopTitle = activeStop?.titleFor(language).orEmpty(),
                    onPartialChunk = { partial ->
                        _aiGuideState.value = AiGuideUiState.Streaming(partial)
                    }
                )
                val finalText = reply.ifBlank { "No pude generar una respuesta en este momento." }
                _aiGuideTurns.value = _aiGuideTurns.value + AiGuideChatTurn(
                    id = "m_${System.currentTimeMillis()}",
                    isUser = false,
                    text = finalText
                )
                _aiGuideState.value = AiGuideUiState.Success(finalText)
            } catch (t: Throwable) {
                _aiGuideState.value = AiGuideUiState.Error(
                    t.message ?: "No se pudo conectar con el Guía Turístico IA"
                )
            }
        }
    }

    fun clearAiGuideHistory() {
        aiJob?.cancel()
        _aiGuideTurns.value = emptyList()
        _aiGuideState.value = AiGuideUiState.Idle
    }

    // Beta & Production App Update Checks
    fun checkForUpdatesManually() {
        if (_isCheckingUpdate.value) return
        if (currentUid().isNullOrBlank()) {
            val msg = "Inicia sesión con Google para buscar actualizaciones."
            _updateStatusIsError.value = true
            _updateStatusMessage.value = msg
            _toastEvents.tryEmit(msg)
            return
        }
        viewModelScope.launch {
            _isCheckingUpdate.value = true
            _updateStatusIsError.value = false
            _updateStatusMessage.value = "Comprobando..."
            repo.fetchLatestReleaseOnce()
                .onSuccess { release ->
                    _manualUpdateResult.value = release
                    _latestRelease.value = release
                    if (AppUpdateHelper.isUpdateAvailable(release) && release != null) {
                        val hasUrl = AppUpdateHelper.isSafeHttpsUrl(release.downloadUrl)
                        val msg = if (hasUrl) {
                            "v${release.latestVersionName} lista para actualizar."
                        } else {
                            "v${release.latestVersionName} publicada sin enlace APK aún."
                        }
                        _updateStatusIsError.value = !hasUrl
                        _updateStatusMessage.value = msg
                        _showUpdateDialog.value = true
                        _toastEvents.tryEmit(msg)
                    } else {
                        val msg = "Ya tienes la última versión (v${AppUpdateHelper.currentVersionName})."
                        _updateStatusIsError.value = false
                        _updateStatusMessage.value = msg
                        _toastEvents.tryEmit(msg)
                    }
                }
                .onFailure {
                    val msg = "No se pudo comprobar. Revisa tu conexión."
                    _updateStatusIsError.value = true
                    _updateStatusMessage.value = msg
                    _toastEvents.tryEmit(msg)
                }
            _isCheckingUpdate.value = false
        }
    }

    fun showUpdatePrompt() {
        _showUpdateDialog.value = true
    }

    fun dismissUpdateDialog() {
        _showUpdateDialog.value = false
    }

    fun publishAppRelease(
        versionName: String,
        versionCode: Int,
        minSupportedCode: Int,
        downloadUrl: String,
        releaseNotes: String,
        mandatory: Boolean
    ) {
        if (versionName.isBlank()) {
            _toastEvents.tryEmit("Indica el número de versión (ej. 0.2)")
            return
        }
        val cleanUrl = downloadUrl.trim()
        if (cleanUrl.isNotEmpty() && !AppUpdateHelper.isSafeHttpsUrl(cleanUrl)) {
            _toastEvents.tryEmit("El enlace de descarga debe iniciar con https://")
            return
        }
        viewModelScope.launch {
            repo.publishAppRelease(
                latestVersionName = versionName,
                latestVersionCode = versionCode,
                minSupportedVersionCode = minSupportedCode,
                downloadUrl = cleanUrl,
                releaseNotes = releaseNotes,
                mandatory = mandatory
            )
                .onSuccess { _toastEvents.tryEmit("Versión v$versionName publicada para todos los usuarios") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "No se pudo publicar la versión") }
        }
    }
}
