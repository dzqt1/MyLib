package com.example.mylib

import android.app.Application
import com.google.firebase.FirebaseApp

class MyLibApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Initialize Firebase when the app starts
        FirebaseApp.initializeApp(this)

    }
}