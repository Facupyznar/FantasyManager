package com.example.fantasy.security

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

sealed interface BiometricAvailability {
    data object Available : BiometricAvailability
    data class Unavailable(val message: String) : BiometricAvailability
}

class BiometricAuthenticator {
    fun checkAvailability(activity: FragmentActivity): BiometricAvailability {
        val result = BiometricManager.from(activity).canAuthenticate(ALLOWED_AUTHENTICATORS)
        return when (result) {
            BiometricManager.BIOMETRIC_SUCCESS -> BiometricAvailability.Available
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE ->
                BiometricAvailability.Unavailable("Este dispositivo no tiene soporte biométrico.")
            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE ->
                BiometricAvailability.Unavailable("La biometría no está disponible en este momento.")
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED ->
                BiometricAvailability.Unavailable("No hay huellas o rostro registrados. Ingresá con tu contraseña.")
            BiometricManager.BIOMETRIC_ERROR_SECURITY_UPDATE_REQUIRED ->
                BiometricAvailability.Unavailable("Se requiere una actualización de seguridad para usar biometría.")
            BiometricManager.BIOMETRIC_ERROR_UNSUPPORTED ->
                BiometricAvailability.Unavailable("La biometría configurada no es compatible con esta app.")
            BiometricManager.BIOMETRIC_STATUS_UNKNOWN ->
                BiometricAvailability.Unavailable("No se pudo verificar la biometría del dispositivo.")
            else -> BiometricAvailability.Unavailable("La autenticación biométrica no está disponible.")
        }
    }

    fun authenticate(
        activity: FragmentActivity,
        onSuccess: () -> Unit,
        onFailed: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val prompt = BiometricPrompt(
            activity,
            ContextCompat.getMainExecutor(activity),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onSuccess()
                }

                override fun onAuthenticationFailed() {
                    onFailed("No pudimos verificar tu identidad. Probá de nuevo o ingresá tu contraseña.")
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    val message = when (errorCode) {
                        BiometricPrompt.ERROR_NEGATIVE_BUTTON,
                        BiometricPrompt.ERROR_USER_CANCELED,
                        BiometricPrompt.ERROR_CANCELED -> "Autenticación cancelada. Ingresá tu contraseña para continuar."
                        BiometricPrompt.ERROR_LOCKOUT,
                        BiometricPrompt.ERROR_LOCKOUT_PERMANENT -> "Demasiados intentos fallidos. Ingresá tu contraseña."
                        else -> errString.toString().ifBlank {
                            "No se pudo completar la autenticación biométrica."
                        }
                    }
                    onError(message)
                }
            }
        )

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Ingresar con biometría")
            .setSubtitle("Usá tu huella o reconocimiento facial para entrar")
            .setAllowedAuthenticators(ALLOWED_AUTHENTICATORS)
            .setNegativeButtonText("Usar contraseña")
            .build()

        prompt.authenticate(promptInfo)
    }

    private companion object {
        const val ALLOWED_AUTHENTICATORS =
            BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.BIOMETRIC_WEAK
    }
}
