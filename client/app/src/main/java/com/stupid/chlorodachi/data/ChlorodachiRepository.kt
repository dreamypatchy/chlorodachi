package com.stupid.chlorodachi.data

import com.stupid.chlorodachi.network.ApiServiceFactory
import com.stupid.chlorodachi.model.Greenhouse
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.MutableStateFlow

interface ChlorodachiRepository {
    val greenhouse: StateFlow<Greenhouse?>
    suspend fun connect(serverAddress: String, username: String)
}

class NetworkChlorodachiRepository : ChlorodachiRepository {
    private val _greenhouse = MutableStateFlow<Greenhouse?>(null)
    override val greenhouse = _greenhouse.asStateFlow()

    override suspend fun connect(serverAddress: String, username: String) {
        val user = ApiServiceFactory.create(serverAddress).getUser(username)
        _greenhouse.value = user.greenhouse.toDomain()
    }
}