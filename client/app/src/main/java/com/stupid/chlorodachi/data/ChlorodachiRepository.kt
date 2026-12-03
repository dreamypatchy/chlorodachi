package com.stupid.chlorodachi.data

import com.stupid.chlorodachi.network.ApiServiceFactory
import com.stupid.chlorodachi.network.ApiService
import com.stupid.chlorodachi.model.Greenhouse
import com.stupid.chlorodachi.model.Event
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.MutableStateFlow

interface ChlorodachiRepository {
    val greenhouse: StateFlow<Greenhouse?>
    val events: StateFlow<List<Event>>
    suspend fun connect(serverAddress: String, username: String)
    suspend fun refresh()
}

class NetworkChlorodachiRepository : ChlorodachiRepository {
    private val _greenhouse = MutableStateFlow<Greenhouse?>(null)
    override val greenhouse = _greenhouse.asStateFlow()
    private val _events = MutableStateFlow<List<Event>>(emptyList())
    override val events = _events.asStateFlow()
    private var apiService: ApiService? = null
    private var username: String? = null

    override suspend fun connect(serverAddress: String, username: String) {
        val service = ApiServiceFactory.create(serverAddress)
        val user = service.getUser(username)
        val events = service.getEvents().map { it.toDomain() }
        apiService = service
        this.username = username
        _events.value = events
        _greenhouse.value = user.greenhouse.toDomain()
    }

    override suspend fun refresh() {
        val service = checkNotNull(apiService) { "Connect to the server before refreshing." }
        val username = checkNotNull(username) { "Connect to the server before refreshing." }
        val user = service.getUser(username)
        val events = service.getEvents().map { it.toDomain() }
        _events.value = events
        _greenhouse.value = user.greenhouse.toDomain()
    }
}