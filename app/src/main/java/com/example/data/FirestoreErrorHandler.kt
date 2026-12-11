package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType { CREATE, UPDATE, DELETE, LIST, GET, WRITE }

/**
 * Structured Firestore error logger & UI-safe message mapper.
 * Captures operation metadata and current Firebase Auth provider context for rapid debugging.
 */
fun handleFirestoreError(
    exception: Throwable,
    operationType: OperationType,
    path: String?
): String {
    val currentUser = runCatching { Firebase.auth.currentUser }.getOrNull()
    val providers = JSONArray().apply {
        currentUser?.providerData?.forEach { info ->
            put(
                JSONObject().apply {
                    put("provider", info.providerId)
                    put("displayName", info.displayName)
                    put("email", info.email)
                }
            )
        }
    }
    val errJson = JSONObject().apply {
        put("error", exception.message ?: exception.toString())
        put("operationType", operationType.name.lowercase())
        put("path", path ?: JSONObject.NULL)
        put(
            "authInfo",
            JSONObject().apply {
                put("userId", currentUser?.uid ?: JSONObject.NULL)
                put("email", currentUser?.email ?: JSONObject.NULL)
                put("emailVerified", currentUser?.isEmailVerified ?: false)
                put("providerInfo", providers)
            }
        )
    }
    Log.e("FirestoreError", errJson.toString(), exception)

    val fsEx = exception as? FirebaseFirestoreException
    return when (fsEx?.code) {
        FirebaseFirestoreException.Code.PERMISSION_DENIED ->
            "Cloud access denied (${operationType.name}). Verify your signed-in Google account permissions."
        FirebaseFirestoreException.Code.UNAVAILABLE ->
            "Cloud Firestore temporarily unavailable. Changes will sync when reconnected."
        FirebaseFirestoreException.Code.FAILED_PRECONDITION ->
            "Cloud sync precondition failed (${fsEx.message ?: "index or state lock"})."
        else -> exception.localizedMessage ?: "Cloud Firestore ${operationType.name.lowercase()} failed."
    }
}
