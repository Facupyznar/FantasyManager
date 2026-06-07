package com.example.fantasy.ui.viewmodel

import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fantasy.data.local.UserEntity
import com.example.fantasy.data.repository.AuthRepository
import com.example.fantasy.security.BiometricAuthenticator
import com.example.fantasy.security.BiometricAvailability
import com.example.fantasy.security.GoogleAuthManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LoginUiState(
    val userName: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val isBiometricAvailable: Boolean = false,
    val isBiometricAuthenticating: Boolean = false,
    val biometricMessage: String? = null,
    val errorMessage: String? = null,
    val activeUser: UserEntity? = null
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    private val biometricAuthenticator = BiometricAuthenticator()
    private val googleAuthManager = GoogleAuthManager()
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            authRepository.activeUser.collect { user ->
                _uiState.value = _uiState.value.copy(
                    activeUser = user,
                    isLoading = false,
                    isBiometricAuthenticating = false
                )
            }
        }
    }

    fun checkBiometricAvailability(activity: FragmentActivity) {
        viewModelScope.launch {
            val availability = biometricAuthenticator.checkAvailability(activity)
            val hasLastUser = authRepository.hasLastLoggedInUser()
            _uiState.value = when {
                availability is BiometricAvailability.Available && hasLastUser ->
                    _uiState.value.copy(
                        isBiometricAvailable = true,
                        biometricMessage = null
                    )
                availability is BiometricAvailability.Available ->
                    _uiState.value.copy(
                        isBiometricAvailable = false,
                        biometricMessage = "Primero iniciá sesión con contraseña para habilitar el acceso biométrico."
                    )
                availability is BiometricAvailability.Unavailable ->
                    _uiState.value.copy(
                        isBiometricAvailable = false,
                        biometricMessage = availability.message
                    )
                else -> _uiState.value
            }
        }
    }

    fun onUserNameChange(userName: String) {
        _uiState.value = _uiState.value.copy(
            userName = userName,
            errorMessage = null
        )
    }

    fun onPasswordChange(password: String) {
        _uiState.value = _uiState.value.copy(
            password = password,
            errorMessage = null
        )
    }

    fun login() {
        val userName = _uiState.value.userName.trim()
        val password = _uiState.value.password.trim()
        if (userName.isBlank() || password.isBlank()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Ingresá nombre y contraseña")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                biometricMessage = null
            )
            val user = authRepository.login(userName, password)
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                errorMessage = if (user == null) "Nombre o contraseña incorrectos" else null
            )
        }
    }

    fun createUser() {
        val userName = _uiState.value.userName.trim()
        val password = _uiState.value.password.trim()
        if (userName.isBlank() || password.isBlank()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Ingresá nombre y contraseña")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                biometricMessage = null
            )
            runCatching {
                authRepository.createUser(userName, password)
            }.onFailure {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Ese usuario ya existe"
                )
            }
        }
    }

    fun loginWithGoogle(activity: FragmentActivity) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                biometricMessage = null
            )
            runCatching {
                val googleUser = googleAuthManager.signIn(activity)
                authRepository.loginWithGoogle(googleUser.email, googleUser.displayName)
            }.onFailure { throwable ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = throwable.message ?: "No se pudo iniciar sesión con Google"
                )
            }
        }
    }

    fun loginWithBiometrics(activity: FragmentActivity) {
        viewModelScope.launch {
            if (!authRepository.hasLastLoggedInUser()) {
                _uiState.value = _uiState.value.copy(
                    isBiometricAvailable = false,
                    errorMessage = "Todavía no hay una sesión previa guardada. Ingresá con contraseña."
                )
                return@launch
            }

            when (val availability = biometricAuthenticator.checkAvailability(activity)) {
                BiometricAvailability.Available -> {
                    _uiState.value = _uiState.value.copy(
                        isBiometricAuthenticating = true,
                        errorMessage = null
                    )
                    biometricAuthenticator.authenticate(
                        activity = activity,
                        onSuccess = {
                            viewModelScope.launch {
                                val user = authRepository.loginWithLastUser()
                                _uiState.value = _uiState.value.copy(
                                    isBiometricAuthenticating = false,
                                    errorMessage = if (user == null) {
                                        "No pudimos recuperar tu usuario. Ingresá con contraseña."
                                    } else {
                                        null
                                    }
                                )
                            }
                        },
                        onFailed = { message ->
                            _uiState.value = _uiState.value.copy(
                                isBiometricAuthenticating = true,
                                errorMessage = message
                            )
                        },
                        onError = { message ->
                            _uiState.value = _uiState.value.copy(
                                isBiometricAuthenticating = false,
                                errorMessage = message
                            )
                        }
                    )
                }

                is BiometricAvailability.Unavailable -> {
                    _uiState.value = _uiState.value.copy(
                        isBiometricAvailable = false,
                        errorMessage = availability.message
                    )
                }
            }
        }
    }
}
