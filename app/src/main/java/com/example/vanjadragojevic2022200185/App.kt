package com.example.vanjadragojevic2022200185

import android.app.Application
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class App : Application() {

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.USE_FIREBASE_EMULATOR) {
            // Mora pre prvog koriscenja Firebase-a. 10.0.2.2 = racunar domacin iz Android emulatora.
            FirebaseAuth.getInstance().useEmulator(EMULATOR_HOST, 9099)
            FirebaseFirestore.getInstance().useEmulator(EMULATOR_HOST, 8080)
            Log.i("App", "Firebase emulatori ukljuceni ($EMULATOR_HOST)")
        }
    }

    private companion object {
        const val EMULATOR_HOST = "10.0.2.2"
    }
}
