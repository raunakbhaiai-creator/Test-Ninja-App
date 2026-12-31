package com.example

import android.app.Application
import com.example.data.FirebaseRepository
import com.example.data.LocalPrefs
import com.example.data.TestNinjaDatabase

class TestNinjaApp : Application() {
    lateinit var firebaseRepository: FirebaseRepository
        private set
    lateinit var localPrefs: LocalPrefs
        private set
    lateinit var database: TestNinjaDatabase
        private set

    override fun onCreate() {
        super.onCreate()
        firebaseRepository = FirebaseRepository()
        localPrefs = LocalPrefs(this)
        database = TestNinjaDatabase.getInstance(this)
    }
}
