package com.example.vanjadragojevic2022200185.playback

import android.util.Log
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

/**
 * Brojac slusanja preko atomskog FieldValue.increment(1).
 * Ranije: citanje vrednosti pa upis nove (get + update), sto pri istovremenom
 * slusanju vise korisnika gubi uvecanja. Increment obavlja server u jednoj operaciji.
 */
class FirestorePlayCounter(
    private val firestore: () -> FirebaseFirestore = { FirebaseFirestore.getInstance() },
) : PlayCounter {

    override fun increment(songId: String) {
        firestore().collection("songs")
            .document(songId)
            .update("count", FieldValue.increment(1))
            .addOnFailureListener { Log.w(TAG, "Brojac slusanja nije uvecan za $songId", it) }
    }

    private companion object {
        const val TAG = "PlayCounter"
    }
}
