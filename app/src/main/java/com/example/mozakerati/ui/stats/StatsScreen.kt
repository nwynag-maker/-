package com.example.mozakerati.ui.stats

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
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
import com.example.mozakerati.ui.components.AppBottomBar
import com.example.mozakerati.ui.components.routeForTab
import com.example.mozakerati.ui.notes.NotesRepository
import com.example.mozakerati.ui.notes.formatWhen
import com.example.mozakerati.ui.settings.SettingsPrefs
import com.example.mozakerati.ui.theme.LocalAppColors
import com.example.mozakerati.ui.theme.Maroon
import kotlinx.coroutines.flow.collectLatest

@Composable
fun StatsScreen(onNavigate: (String) -> Unit, onBack: () -> Unit = { onNavigate("home") }) {
    val context = LocalContext.current
    val colors = LocalAppColors.current
    val repo = remember { NotesRepository.get(context) }
    val prefs = remember { SettingsPrefs.get(context) }

    var noteCount by remember { mutableIntStateOf(0) }
    var questionCount by remember { mutableIntStateOf(0) }
    var pinnedCount by remember { mutableIntStateOf(0) }
    var byCategory by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var attempts by remember { mutableStateOf(prefs.quizAttempts()) }

    LaunchedEffect(Unit) {
        repo.notes.collectLatest { list ->
            noteCount = list.size
            questionCount = list.sumOf { it.questions.size }
            pinnedCount = list.count { it.pinned }
            byCategory = list.groupingBy { it.category.label }.eachCount()
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            containerColor = colors.background,
            bottomBar = { AppBottomBar(selected = 2) { onNavigate(routeForTab(it)) } }
        ) { padding ->
            Column(
                Modifier
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, "رجوع", tint = colors.ink)
                    }
                    Text(
                        "التقارير والإحصائيات",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.ink
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatBox("المذكرات", "$noteCount", Icons.Default.MenuBook, Modifier.weight(1f))
                    StatBox("الأسئلة", "$questionCount", Icons.Default.Quiz, Modifier.weight(1f))
                    StatBox("مثبّتة", "$pinnedCount", Icons.Default.BarChart, Modifier.weight(1f))
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.card,
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("حسب التصنيف", fontWeight = FontWeight.Bold, color = colors.ink)
                        Spacer(Modifier.height(10.dp))
                        if (byCategory.isEmpty()) {
                            Text("لا توجد مذكرات بعد", color = colors.muted, fontSize = 14.sp)
                        } else {
                            byCategory.entries.sortedByDescending { it.value }.forEach { (cat, n) ->
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(cat, color = colors.ink)
                                    Text("$n", fontWeight = FontWeight.Bold, color = Maroon)
                                }
                                HorizontalDivider(color = colors.muted.copy(alpha = 0.25f))
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.card,
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("نتائج الاختبارات", fontWeight = FontWeight.Bold, color = colors.ink)
                            if (attempts.isNotEmpty()) {
                                TextButton(onClick = {
                                    prefs.clearQuizAttempts()
                                    attempts = emptyList()
                                }) {
                                    Icon(Icons.Default.Delete, null, tint = Maroon)
                                    Spacer(Modifier.width(4.dp))
                                    Text("مسح", color = Maroon)
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        if (attempts.isEmpty()) {
                            Text(
                                "أكمل اختباراً من مذكرة ليظهر هنا النتيجة",
                                color = colors.muted,
                                fontSize = 14.sp
                            )
                        } else {
                            val avg = attempts.map {
                                if (it.total == 0) 0f else it.score * 100f / it.total
                            }.average()
                            Text(
                                "متوسط الدرجات: ${"%.0f".format(avg)}٪  ·  ${attempts.size} محاولة",
                                color = Maroon,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Spacer(Modifier.height(10.dp))
                            attempts.take(20).forEach { a ->
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(a.noteTitle.ifBlank { "مذكرة" }, color = colors.ink, fontWeight = FontWeight.Medium)
                                        Text(
                                            formatWhen(a.at),
                                            fontSize = 12.sp,
                                            color = colors.muted
                                        )
                                    }
                                    Text(
                                        "${a.score}/${a.total}",
                                        fontWeight = FontWeight.Bold,
                                        color = Maroon
                                    )
                                }
                                HorizontalDivider(color = colors.muted.copy(alpha = 0.2f))
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.card,
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("البيانات", fontWeight = FontWeight.Bold, color = colors.ink)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "المذكرات محفوظة محلياً على الجهاز. نتائج الاختبارات تُسجَّل تلقائياً بعد كل اختبار.",
                            color = colors.muted,
                            fontSize = 13.sp
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun StatBox(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.card,
        shadowElevation = 2.dp,
        modifier = modifier
    ) {
        Column(
            Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, null, tint = Maroon, modifier = Modifier.size(28.dp))
            Spacer(Modifier.height(6.dp))
            Text(value, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = colors.ink)
            Text(label, fontSize = 12.sp, color = colors.muted)
        }
    }
}
