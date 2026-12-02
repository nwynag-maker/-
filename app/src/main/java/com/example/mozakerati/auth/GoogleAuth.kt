package com.example.mozakerati.auth

import android.content.Context
import android.content.Intent
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException

data class GoogleUser(
    val id: String,
    val email: String,
    val displayName: String,
    val photoUrl: String?,
    val idToken: String? = null
)

object GoogleAuth {

    fun client(context: Context): GoogleSignInClient {
        val webClientId = webClientId(context)
        val builder = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestProfile()
        if (webClientId.isNotBlank() &&
            !webClientId.startsWith("YOUR_") &&
            !webClientId.startsWith("000000000000")   // قيمة google-services.json الوهمية
        ) {
            builder.requestIdToken(webClientId)
        }
        return GoogleSignIn.getClient(context, builder.build())
    }

    /**
     * يولّد إضافة google-services المورد default_web_client_id من ملف google-services.json
     * (بشرط أن يحتوي على oauth_client من نوع 3). نقرأه بالاسم حتى لا ينكسر البناء إن غاب.
     */
    private fun webClientId(context: Context): String {
        val id = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
        return if (id == 0) "" else context.getString(id).trim()
    }

    fun lastSignedIn(context: Context): GoogleUser? =
        GoogleSignIn.getLastSignedInAccount(context)?.toGoogleUser()

    fun parseResult(data: Intent?): Result<Pair<GoogleUser, GoogleSignInAccount>> = runCatching {
        val task = GoogleSignIn.getSignedInAccountFromIntent(data)
        val account = task.getResult(ApiException::class.java)
            ?: error("لم يُرجع الحساب")
        val user = account.toGoogleUser()
            ?: error("بيانات الحساب غير مكتملة")
        user to account
    }

    private fun GoogleSignInAccount.toGoogleUser(): GoogleUser? {
        val id = id ?: return null
        return GoogleUser(
            id = id,
            email = email.orEmpty(),
            displayName = displayName.orEmpty().ifBlank { email.orEmpty().substringBefore("@") },
            photoUrl = photoUrl?.toString(),
            idToken = idToken
        )
    }
}
