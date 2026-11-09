package com.example.counter.group

import android.os.Build
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.util.Locale

/** Menüden gönderilen geri bildirimler: Firebase'de "feedback" koleksiyonuna yazılır (sadece geliştirici okur). */
object FeedbackRepository {
    suspend fun send(type: String, text: String, name: String?, appVersion: String) {
        val uid = GroupRepository.ensureSignedIn()
        FirebaseFirestore.getInstance().collection("feedback").add(
            hashMapOf(
                "type" to type,
                "text" to text.trim().take(2000),
                "uid" to uid,
                "name" to (name ?: ""),
                "appVersion" to appVersion,
                "lang" to Locale.getDefault().toLanguageTag(),
                "device" to "${Build.MANUFACTURER} ${Build.MODEL} (Android ${Build.VERSION.RELEASE})",
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }
}
