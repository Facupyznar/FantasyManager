package com.example.fantasy.security

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.example.fantasy.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

data class GoogleUser(
    val email: String,
    val displayName: String
)

class GoogleAuthManager {

    suspend fun signIn(context: Context): GoogleUser {
        val credentialManager = CredentialManager.create(context)

        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(context.getString(R.string.google_server_id))
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        val response = credentialManager.getCredential(context, request)
        val credential = response.credential

        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
            val idToken = googleIdTokenCredential.idToken

            val firebaseCredential = GoogleAuthProvider.getCredential(idToken, null)
            val firebaseUser = signInToFirebase(firebaseCredential)

            val email = firebaseUser?.email ?: googleIdTokenCredential.id
            val displayName = firebaseUser?.displayName
                ?: googleIdTokenCredential.displayName
                ?: email
            return GoogleUser(email = email, displayName = displayName)
        } else {
            throw IllegalStateException("La credencial obtenida no es un Google ID token válido")
        }
    }

    private suspend fun signInToFirebase(
        credential: com.google.firebase.auth.AuthCredential
    ): com.google.firebase.auth.FirebaseUser? =
        suspendCancellableCoroutine { continuation ->
            FirebaseAuth.getInstance()
                .signInWithCredential(credential)
                .addOnSuccessListener { authResult ->
                    continuation.resume(authResult.user)
                }
                .addOnFailureListener { throwable ->
                    continuation.resumeWithException(throwable)
                }
        }
}
