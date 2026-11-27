package com.example.quevemos.domain.session

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Mantiene sincronizado el perfil activo seleccionado en la sesión actual
 * entre HomeScreen y MovieDetailScreen (evitando que un invitado entre a la ficha
 * como si fuera el usuario principal).
 */
object ActiveProfileSession {
    private val _activeProfileId = MutableStateFlow<Int?>(null)
    val activeProfileId: StateFlow<Int?> = _activeProfileId.asStateFlow()

    fun setActiveProfile(profileId: Int?) {
        _activeProfileId.value = profileId
    }
}
