package com.ilmer.beam

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await

class GoogleAuthManager(
    private val context: Context,
    private val webClientId: String,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    private val credentialManager = CredentialManager.create(context)

    fun currentUser(): FirebaseUser? {
        return try {
            auth.currentUser
        } catch (_: Exception) {
            null
        }
    }

    suspend fun signInWithGoogle(): Result<FirebaseUser> {
        return try {
            if (webClientId.isBlank() || webClientId.startsWith("TU_")) {
                return Result.failure(Exception("Client ID"))
            }

            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId.trim())
                .setAutoSelectEnabled(false)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val result = credentialManager.getCredential(
                request = request,
                context = context
            )

            val credential = result.credential
            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
            val idToken = googleIdTokenCredential.idToken

            val firebaseCredential = GoogleAuthProvider.getCredential(idToken, null)
            val authResult = auth.signInWithCredential(firebaseCredential).await()
            val user = authResult.user

            if (user != null) {
                Result.success(user)
            } else {
                Result.failure(Exception("Auth"))
            }
        } catch (e: GetCredentialException) {
            Result.failure(Exception(e.localizedMessage ?: "Google"))
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Auth"))
        }
    }

    fun signOut() {
        try {
            auth.signOut()
        } catch (_: Exception) {
        }
    }
}