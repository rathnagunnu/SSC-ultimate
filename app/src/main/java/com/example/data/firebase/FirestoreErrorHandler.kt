package com.example.data.firebase

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import org.json.JSONObject

enum class OperationType(val wireName: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write")
}

/**
 * Logs structured diagnostic JSON for Firestore failures without leaking secrets.
 */
fun handleFirestoreError(
    error: Throwable,
    operationType: OperationType,
    path: String?
): RuntimeException {
    val currentUser = Firebase.auth.currentUser
    val payload = JSONObject().apply {
        put("error", error.message ?: error.toString())
        put("operationType", operationType.wireName)
        put("path", path ?: "")
        put("authInfo", JSONObject().apply {
            put("userId", currentUser?.uid ?: "")
            put("email", currentUser?.email ?: "")
            put("emailVerified", currentUser?.isEmailVerified ?: false)
            put("providerCount", currentUser?.providerData?.size ?: 0)
        })
    }
    Log.e("FirestoreError", payload.toString(), error)
    return RuntimeException(payload.toString(), error)
}
