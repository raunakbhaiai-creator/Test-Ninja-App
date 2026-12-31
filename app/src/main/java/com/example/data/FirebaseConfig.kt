package com.example.data

import com.example.BuildConfig

object FirebaseConfig {
    const val PROJECT_ID = "test-ninja-bcbdd"
    const val DATABASE_URL = "https://test-ninja-bcbdd-default-rtdb.asia-southeast1.firebasedatabase.app/"
    const val AUTH_BASE_URL = "https://identitytoolkit.googleapis.com/v1/"
    const val AUTHORIZED_ADMIN_UID = "PKXUd3HNwQR52ijWSSuz10uFaHG3"
    const val WEB_APP_URL = "https://study95bharat-lab.github.io/Test-Ninja/"

    val apiKey: String
        get() = BuildConfig.FIREBASE_API_KEY.trim()

    val isConfigured: Boolean
        get() = apiKey.isNotEmpty() && apiKey != "MY_FIREBASE_API_KEY" && apiKey != "\"\""
}
