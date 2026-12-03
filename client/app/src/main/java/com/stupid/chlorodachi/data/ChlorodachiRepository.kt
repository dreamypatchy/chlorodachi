package com.stupid.chlorodachi.data

import com.stupid.chlorodachi.network.ApiServiceFactory
import com.stupid.chlorodachi.network.ApiService
import com.stupid.chlorodachi.model.Greenhouse
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.MutableStateFlow

interface ChlorodachiRepository {
    val greenhouse: StateFlow<Greenhouse?>
    suspend fun connect(serverAddress: String, username: String)
    suspend fun refresh()
}

class NetworkChlorodachiRepository : ChlorodachiRepository {
    private val _greenhouse = MutableStateFlow<Greenhouse?>(null)
    override val greenhouse = _greenhouse.asStateFlow()
    private var apiService: ApiService? = null
    private var username: String? = null

    override suspend fun connect(serverAddress: String, username: String) {
        val service = ApiServiceFactory.create(serverAddress)
        val user = service.getUser(username)
        apiService = service
        this.username = username
        _greenhouse.value = user.greenhouse.toDomain()
    }

    override suspend fun refresh() {
        val service = checkNotNull(apiService) { "Connect to the server before refreshing." }
        val username = checkNotNull(username) { "Connect to the server before refreshing." }
        _greenhouse.value = service.getUser(username).greenhouse.toDomain()
    }
}