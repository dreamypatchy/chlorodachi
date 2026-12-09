package com.stupid.chlorodachi.data

import com.stupid.chlorodachi.network.ApiService
import com.stupid.chlorodachi.model.Event
import com.stupid.chlorodachi.model.Greenhouse
import com.stupid.chlorodachi.network.ApiServiceFactory
import com.stupid.chlorodachi.network.Credentials
import com.stupid.chlorodachi.model.ActionType
import com.stupid.chlorodachi.model.ActuatorConfig
import com.stupid.chlorodachi.model.DeviceRole
import com.stupid.chlorodachi.network.DeviceLevelRequest
import com.stupid.chlorodachi.network.DeviceStateRequest
import com.stupid.chlorodachi.network.RefreshRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException
import java.time.Instant

interface ChlorodachiRepository {
    val greenhouse: StateFlow<Greenhouse?>
    val events: StateFlow<List<Event>>
    val isConnected: StateFlow<Boolean>
    val zoneImages: StateFlow<Map<String, ByteArray>>
    fun resetSession()
    suspend fun connect(serverAddress: String, username: String, password: String, register: Boolean)
    suspend fun logout()
    suspend fun refresh()
    suspend fun loadZoneImage(zoneId: String)
    suspend fun uploadZoneImage(zoneId: String, imageBytes: ByteArray)
    suspend fun setDeviceState(deviceSerial: String, isOn: Boolean)
    suspend fun setDeviceLevel(deviceSerial: String, level: Double)
}

class NetworkChlorodachiRepository : ChlorodachiRepository {
    private val _greenhouse = MutableStateFlow<Greenhouse?>(null)
    override val greenhouse = _greenhouse.asStateFlow()
    private val _events = MutableStateFlow<List<Event>>(emptyList())
    override val events = _events.asStateFlow()
    private val _isConnected = MutableStateFlow(false)
    override val isConnected = _isConnected.asStateFlow()
    private val _zoneImages = MutableStateFlow<Map<String, ByteArray>>(emptyMap())
    override val zoneImages = _zoneImages.asStateFlow()
    private val zoneImageCache = mutableMapOf<String, ByteArray?>()
    private val zoneImageMutex = Mutex()
    private var apiService: ApiService? = null
    @Volatile
    private var accessToken: String? = null
    private var refreshToken: String? = null
    private var networkGreenhouse: com.stupid.chlorodachi.network.Greenhouse? = null
    private var hasLoadedGreenhouse = false

    override fun resetSession() {
        accessToken = null
        refreshToken = null
        apiService = null
        networkGreenhouse = null
        hasLoadedGreenhouse = false
        _greenhouse.value = null
        _events.value = emptyList()
        zoneImageCache.clear()
        _zoneImages.value = emptyMap()
        _isConnected.value = false
    }

    override suspend fun connect(
        serverAddress: String,
        username: String,
        password: String,
        register: Boolean
    ) {
        require(serverAddress.isNotBlank()) { "Введите адрес сервера." }
        require(username.isNotBlank()) { "Введите имя пользователя." }
        require(password.isNotBlank()) { "Введите пароль." }

        val authService = ApiServiceFactory.create(serverAddress)
        val credentials = Credentials(username = username, password = password)
        val session = if (register) {
            authService.register(credentials)
        } else {
            authService.login(credentials)
        }

        accessToken = session.access_token
        refreshToken = session.refresh_token
        apiService = ApiServiceFactory.create(serverAddress) { accessToken }
        _events.value = emptyList()
        _greenhouse.value = null
        networkGreenhouse = null
        hasLoadedGreenhouse = false
        refresh()
        _isConnected.value = true
    }

    override suspend fun refresh() {
        val service = checkNotNull(apiService) { "Connect to the server before refreshing." }
        if (!hasLoadedGreenhouse) {
            networkGreenhouse = authorizedRequest(service) { getGreenhouse().greenhouse }
            hasLoadedGreenhouse = true
        }
        val zones = authorizedRequest(service) { getZones().zones }
        val events = authorizedRequest(service) { getEvents() }
        val syncedAt = Instant.now().epochSecond
        _greenhouse.value = networkGreenhouse
            ?.copy(zones = zones)
            ?.toDomain()
            ?.let { greenhouse ->
                greenhouse.copy(
                    zones = greenhouse.zones.map { it.copy(lastSyncedAt = syncedAt) }
                )
            }
        _events.value = events.map { it.toDomain() }
    }

    override suspend fun logout() {
        val service = apiService
        try {
            if (service != null) {
                authorizedRequest(service) { logout() }
            }
        } finally {
            resetSession()
        }
    }

    override suspend fun loadZoneImage(zoneId: String) {
        zoneImageMutex.withLock {
            if (zoneImageCache.containsKey(zoneId)) return
            val service = checkNotNull(apiService) { "Connect to the server before loading zone images." }
            val imageBytes = try {
                val response = authorizedRequest(service) { getImage("$zoneId.png") }
                withContext(Dispatchers.IO) { response.use { it.bytes() } }
            } catch (exception: HttpException) {
                if (exception.code() != 404) throw exception
                null
            }
            zoneImageCache[zoneId] = imageBytes
            if (imageBytes != null) {
                _zoneImages.update { it + (zoneId to imageBytes) }
            }
        }
    }

    override suspend fun uploadZoneImage(zoneId: String, imageBytes: ByteArray) {
        require(imageBytes.size < MAX_ZONE_IMAGE_BYTES) {
            "Изображение должно быть меньше 5 МБ."
        }
        require(imageBytes.startsWithPngSignature()) {
            "Выберите файл PNG."
        }
        val service = checkNotNull(apiService) { "Connect to the server before uploading zone images." }
        val imagePart = MultipartBody.Part.createFormData(
            name = "file",
            filename = "$zoneId.png",
            body = imageBytes.toRequestBody("image/png".toMediaType())
        )
        val response = authorizedRequest(service) { uploadImage(imagePart) }
        response.close()
        zoneImageMutex.withLock {
            zoneImageCache[zoneId] = imageBytes
            _zoneImages.update { it + (zoneId to imageBytes) }
        }
    }

    override suspend fun setDeviceState(deviceSerial: String, isOn: Boolean) {
        val service = checkNotNull(apiService) { "Connect to the server before controlling devices." }
        val response = authorizedRequest(service) {
            setDeviceState(deviceSerial, DeviceStateRequest(isOn))
        }
        updateDevice(deviceSerial) { device ->
            if (device.deviceRole == DeviceRole.SENSOR) {
                device.copy(activated = response.isActivated ?: isOn)
            } else {
                val actuator = response.actuator?.toDomain()
                    ?: (device.actuatorConfig ?: ActuatorConfig()).copy(enabled = isOn)
                device.copy(actuatorConfig = actuator)
            }
        }
    }

    override suspend fun setDeviceLevel(deviceSerial: String, level: Double) {
        require(level.isFinite()) { "Device level must be a finite number." }
        val service = checkNotNull(apiService) { "Connect to the server before controlling devices." }
        val response = authorizedRequest(service) {
            setDeviceLevel(deviceSerial, DeviceLevelRequest(level))
        }
        updateDevice(deviceSerial) { device ->
            val actuator = response.actuator?.toDomain()
                ?: (device.actuatorConfig ?: ActuatorConfig()).copy(
                    actionType = ActionType.LEVEL,
                    enabled = level != 0.0,
                    level = level
                )
            device.copy(actuatorConfig = actuator)
        }
    }

    private suspend fun <T> authorizedRequest(
        service: ApiService,
        request: suspend ApiService.() -> T
    ): T {
        try {
            return service.request()
        } catch (exception: HttpException) {
            if (exception.code() != 401) throw exception
            val token = checkNotNull(refreshToken) { "Refresh token is unavailable." }
            val refreshed = service.refreshAccessToken(RefreshRequest(token))
            accessToken = refreshed.access_token
            return service.request()
        }
    }

    private fun updateDevice(
        deviceSerial: String,
        transform: (com.stupid.chlorodachi.model.Device) -> com.stupid.chlorodachi.model.Device
    ) {
        _greenhouse.value = _greenhouse.value?.let { greenhouse ->
            greenhouse.copy(
                zones = greenhouse.zones.map { zone ->
                    zone.copy(
                        devices = zone.devices.map { device ->
                            if (device.serialNumber == deviceSerial) transform(device) else device
                        }
                    )
                }
            )
        }
    }

    private fun com.stupid.chlorodachi.network.ActuatorConfig.toDomain() = ActuatorConfig(
        actionType = enumValueOf<ActionType>(actionType.uppercase()),
        enabled = isOn,
        level = level
    )

    private fun ByteArray.startsWithPngSignature(): Boolean =
        size >= PNG_SIGNATURE.size && PNG_SIGNATURE.indices.all { this[it] == PNG_SIGNATURE[it] }

    private companion object {
        const val MAX_ZONE_IMAGE_BYTES = 5_000_000
        val PNG_SIGNATURE = byteArrayOf(
            0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A
        )
    }
}