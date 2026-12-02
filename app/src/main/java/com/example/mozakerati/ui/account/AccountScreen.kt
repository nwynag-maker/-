package com.example.mozakerati.ui.account

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mozakerati.auth.FirebaseAuthBridge
import com.example.mozakerati.auth.GoogleAuth
import com.example.mozakerati.sync.NotesCloudSync
import com.example.mozakerati.ui.components.AppBottomBar
import com.example.mozakerati.ui.components.routeForTab
import com.example.mozakerati.ui.notes.formatWhen
import com.example.mozakerati.ui.settings.SettingsPrefs
import com.example.mozakerati.ui.theme.LocalAppColors
import com.example.mozakerati.ui.theme.Maroon
import com.google.android.gms.common.api.ApiException
import kotlinx.coroutines.launch

@Composable
fun AccountScreen(onNavigate: (String) -> Unit) {
    val context = LocalContext.current
    val prefs = remember { SettingsPrefs.get(context) }
    val colors = LocalAppColors.current
    val googleClient = remember { GoogleAuth.client(context) }
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf(prefs.displayName) }
    var email by remember { mutableStateOf(prefs.googleEmail) }
    var signedIn by remember { mutableStateOf(prefs.isGoogleSignedIn || FirebaseAuthBridge.isSignedIn) }
    var loading by remember { mutableStateOf(false) }
    var syncing by remember { mutableStateOf(false) }
    val status = prefs.accountStatus
    val goal = prefs.studyGoalMinutes
    val joined = prefs.joinedAt

    LaunchedEffect(Unit) {
        val last = GoogleAuth.lastSignedIn(context)
        if (last != null) {
            prefs.saveGoogleUser(last.id, last.email, last.displayName, last.photoUrl)
            name = last.displayName.ifBlank { prefs.displayName }
            email = last.email
            signedIn = true
        }
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode != Activity.RESULT_OK) {
            loading = false
            Toast.makeText(context, "تم إلغاء تسجيل الدخول", Toast.LENGTH_SHORT).show()
            return@rememberLauncherForActivityResult
        }
        scope.launch {
            try {
                val (user, account) = GoogleAuth.parseResult(result.data).getOrThrow()
                prefs.saveGoogleUser(user.id, user.email, user.displayName, user.photoUrl)
                name = user.displayName
                email = user.email
                signedIn = true

                // ربط Firebase (للمزامنة السحابية)
                val fb = FirebaseAuthBridge.signInWithGoogleAccount(account)
                fb.onSuccess {
                    Toast.makeText(context, "مرحباً ${user.displayName} — جاري المزامنة…", Toast.LENGTH_SHORT).show()
                    syncing = true
                    NotesCloudSync.syncNow(context)
                        .onSuccess { n ->
                            Toast.makeText(context, "تمت مزامنة $n مذكرة", Toast.LENGTH_SHORT).show()
                        }
                        .onFailure { e ->
                            Toast.makeText(
                                context,
                                "تم الدخول، لكن المزامنة فشلت: ${e.message}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    syncing = false
                }.onFailure { e ->
                    Toast.makeText(
                        context,
                        "دخول Google تم. Firebase: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                val msg = when (e) {
                    is ApiException -> "فشل تسجيل الدخول (رمز ${e.statusCode})"
                    else -> e.message ?: "فشل تسجيل الدخول"
                }
                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
            } finally {
                loading = false
            }
        }
    }

    fun signIn() {
        loading = true
        googleClient.signOut().addOnCompleteListener {
            launcher.launch(googleClient.signInIntent)
        }
    }

    fun signOut() {
        loading = true
        googleClient.signOut().addOnCompleteListener {
            FirebaseAuthBridge.signOut()
            prefs.clearGoogleUser()
            signedIn = false
            email = ""
            loading = false
            Toast.makeText(context, "تم تسجيل الخروج", Toast.LENGTH_SHORT).show()
        }
    }

    fun sync() {
        if (!FirebaseAuthBridge.isSignedIn) {
            Toast.makeText(context, "سجّل الدخول أولاً لربط السحابة", Toast.LENGTH_SHORT).show()
            return
        }
        scope.launch {
            syncing = true
            NotesCloudSync.syncNow(context)
                .onSuccess { n ->
                    Toast.makeText(context, "تمت مزامنة $n مذكرة", Toast.LENGTH_SHORT).show()
                }
                .onFailure { e ->
                    Toast.makeText(context, "فشل المزامنة: ${e.message}", Toast.LENGTH_LONG).show()
                }
            syncing = false
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            containerColor = colors.background,
            bottomBar = { AppBottomBar(selected = 3) { onNavigate(routeForTab(it)) } }
        ) { padding ->
            Column(
                Modifier
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "حسابي",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.ink,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                )

                Surface(shape = CircleShape, color = Maroon, modifier = Modifier.size(88.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Person, null, tint = colors.card, modifier = Modifier.size(48.dp))
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(name, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = colors.ink)
                if (signedIn && email.isNotBlank()) {
                    Text(email, color = colors.muted, fontSize = 14.sp)
                }
                Text(
                    when {
                        FirebaseAuthBridge.isSignedIn -> "متصل بالسحابة · $status"
                        signedIn -> "Google فقط (بدون مزامنة) · $status"
                        else -> status
                    },
                    color = Maroon,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp
                )

                Spacer(Modifier.height(20.dp))

                if (signedIn) {
                    OutlinedButton(
                        onClick = { if (!loading) signOut() },
                        enabled = !loading,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Maroon)
                    ) {
                        if (loading) CircularProgressIndicator(Modifier.size(20.dp), color = Maroon, strokeWidth = 2.dp)
                        else {
                            Icon(Icons.Default.Logout, null)
                            Spacer(Modifier.width(8.dp))
                            Text("تسجيل الخروج", fontSize = 15.sp)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { if (!syncing) sync() },
                        enabled = !syncing,
                        colors = ButtonDefaults.buttonColors(containerColor = Maroon),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        if (syncing) {
                            CircularProgressIndicator(Modifier.size(20.dp), color = colors.card, strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text("جاري المزامنة…")
                        } else {
                            Icon(Icons.Default.CloudSync, null)
                            Spacer(Modifier.width(8.dp))
                            Text("مزامنة المذكرات الآن", fontSize = 15.sp)
                        }
                    }
                } else {
                    Button(
                        onClick = { if (!loading) signIn() },
                        enabled = !loading,
                        colors = ButtonDefaults.buttonColors(containerColor = Maroon),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        if (loading) {
                            CircularProgressIndicator(Modifier.size(20.dp), color = colors.card, strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(
                            if (loading) "جاري فتح Google..." else "تسجيل الدخول بحساب Google",
                            fontSize = 15.sp
                        )
                    }
                    Text(
                        "الدخول يفعّل مزامنة المذكرات على السحابة بين أجهزتك",
                        fontSize = 12.sp,
                        color = colors.muted,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                Spacer(Modifier.height(20.dp))

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.card,
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        InfoRow("هدف المذاكرة اليومي", "$goal دقيقة")
                        HorizontalDivider(color = colors.muted.copy(alpha = 0.2f))
                        InfoRow("عضو منذ", formatWhen(joined))
                        HorizontalDivider(color = colors.muted.copy(alpha = 0.2f))
                        InfoRow("حالة الحساب", status)
                        if (signedIn) {
                            HorizontalDivider(color = colors.muted.copy(alpha = 0.2f))
                            InfoRow("البريد", email.ifBlank { "—" })
                            HorizontalDivider(color = colors.muted.copy(alpha = 0.2f))
                            InfoRow(
                                "السحابة",
                                if (FirebaseAuthBridge.isSignedIn) "متصل" else "غير متصل"
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = { onNavigate("settings") },
                    colors = ButtonDefaults.buttonColors(containerColor = Maroon),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.Settings, null)
                    Spacer(Modifier.width(8.dp))
                    Text("فتح الإعدادات", fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    val colors = LocalAppColors.current
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = colors.muted)
        Text(value, fontWeight = FontWeight.Bold, color = colors.ink)
    }
}
