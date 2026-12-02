package com.example.mozakerati.auth

import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await

object FirebaseAuthBridge {

    val currentUid: String?
        get() = FirebaseAuth.getInstance().currentUser?.uid

    val isSignedIn: Boolean
        get() = FirebaseAuth.getInstance().currentUser != null

    /**
     * يربط حساب Google بـ Firebase Auth باستخدام idToken.
     * يتطلب google-services.json حقيقيًا يحتوي Web client.
     */
    suspend fun signInWithGoogleAccount(account: GoogleSignInAccount): Result<String> = runCatching {
        val token = account.idToken
            ?: error(
                "لا يوجد idToken. ضع ملف google-services.json الحقيقي من Firebase (راجع FIREBASE_SETUP.md)"
            )
        val credential = GoogleAuthProvider.getCredential(token, null)
        val result = FirebaseAuth.getInstance().signInWithCredential(credential).await()
        result.user?.uid ?: error("فشل Firebase Auth")
    }

    fun signOut() {
        FirebaseAuth.getInstance().signOut()
    }
}
