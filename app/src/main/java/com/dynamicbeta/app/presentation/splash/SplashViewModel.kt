package com.dynamicbeta.app.presentation.splash

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SplashViewModel : ViewModel() {

    private val _showOpening = MutableStateFlow(!hasPlayedInProcess)
    val showOpening: StateFlow<Boolean> = _showOpening.asStateFlow()

    fun markOpeningFinished() {
        hasPlayedInProcess = true
        _showOpening.value = false
    }

    companion object {
        @Volatile
        private var hasPlayedInProcess = false
    }
}
