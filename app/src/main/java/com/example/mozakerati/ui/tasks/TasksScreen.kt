package com.example.mozakerati.ui.tasks

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mozakerati.ui.theme.LocalAppColors
import com.example.mozakerati.ui.theme.Maroon

@Composable
fun TasksScreen(onBack: () -> Unit) {
    val colors = LocalAppColors.current
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(containerColor = colors.background) { padding ->
            Column(
                Modifier
                    .padding(padding)
                    .padding(16.dp)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, "رجوع", tint = colors.ink)
                    }
                    Text("مهامي", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = colors.ink)
                }
                Spacer(Modifier.height(40.dp))
                Icon(Icons.Default.Checklist, null, tint = Maroon, modifier = Modifier.size(64.dp))
                Spacer(Modifier.height(16.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.card,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "قائمة المهام قيد التطوير. يمكنك حالياً استخدام المذكرات والاختبارات.",
                        Modifier.padding(20.dp),
                        color = colors.muted,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}
