package com.example.mozakerati.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.TextFields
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
import com.example.mozakerati.ui.theme.LocalAppColors
import com.example.mozakerati.ui.theme.Maroon

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onSettingsChanged: () -> Unit = {}
) {
    val context = LocalContext.current
    val prefs = remember { SettingsPrefs.get(context) }
    val colors = LocalAppColors.current

    var dark by remember { mutableStateOf(prefs.darkMode) }
    var fontScale by remember { mutableStateOf(prefs.fontScale) }
    var fontId by remember { mutableStateOf(prefs.fontId) }
    var name by remember { mutableStateOf(prefs.displayName) }
    var status by remember { mutableStateOf(prefs.accountStatus) }
    var goal by remember { mutableIntStateOf(prefs.studyGoalMinutes) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            containerColor = colors.background,
            topBar = {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, "رجوع", tint = colors.ink)
                    }
                    Text(
                        "الإعدادات",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.ink,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        ) { padding ->
            Column(
                Modifier
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionTitle("المظهر", Icons.Default.DarkMode)
                SettingsCard {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("الوضع الليلي", fontWeight = FontWeight.Bold, color = colors.ink)
                            Text("خلفية داكنة مريحة للعين", fontSize = 13.sp, color = colors.muted)
                        }
                        Switch(
                            checked = dark,
                            onCheckedChange = {
                                dark = it
                                prefs.darkMode = it
                                onSettingsChanged()
                            },
                            colors = SwitchDefaults.colors(
                                checkedTrackColor = Maroon,
                                checkedThumbColor = colors.card
                            )
                        )
                    }
                }

                SectionTitle("الخطوط", Icons.Default.TextFields)
                SettingsCard {
                    Text("حجم الخط", fontWeight = FontWeight.Bold, color = colors.ink)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            "default" to "عادي",
                            "large" to "كبير",
                            "larger" to "أكبر"
                        ).forEach { (id, label) ->
                            val selected = fontScale == id
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    fontScale = id
                                    prefs.fontScale = id
                                    onSettingsChanged()
                                },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Maroon,
                                    selectedLabelColor = colors.card
                                )
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text("نوع الخط", fontWeight = FontWeight.Bold, color = colors.ink)
                    Text(
                        "ضع ملفات app_regular.ttf في assets/fonts لتفعيل خط مخصص",
                        fontSize = 12.sp,
                        color = colors.muted
                    )
                    Spacer(Modifier.height(8.dp))
                    listOf(
                        "system" to "خط النظام",
                        "app" to "خط التطبيق (من assets)"
                    ).forEach { (id, label) ->
                        val selected = fontId == id
                        Surface(
                            onClick = {
                                fontId = id
                                prefs.fontId = id
                                onSettingsChanged()
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) Maroon.copy(alpha = 0.15f) else colors.background,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .then(
                                    if (selected) Modifier.border(1.dp, Maroon, RoundedCornerShape(12.dp))
                                    else Modifier
                                )
                        ) {
                            Text(
                                label,
                                Modifier.padding(14.dp),
                                color = colors.ink,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }

                SectionTitle("حالة الحساب", Icons.Default.Person)
                SettingsCard {
                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            prefs.displayName = it
                            onSettingsChanged()
                        },
                        label = { Text("الاسم المعروض") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = fieldColors()
                    )
                    Spacer(Modifier.height(12.dp))
                    Text("حالة الحساب", fontWeight = FontWeight.Bold, color = colors.ink)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("مبتدئ", "نشط", "متقدم").forEach { s ->
                            FilterChip(
                                selected = status == s,
                                onClick = {
                                    status = s
                                    prefs.accountStatus = s
                                    onSettingsChanged()
                                },
                                label = { Text(s) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Maroon,
                                    selectedLabelColor = colors.card
                                )
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("هدف المذاكرة اليومي (دقيقة)", fontWeight = FontWeight.Bold, color = colors.ink)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Slider(
                            value = goal.toFloat(),
                            onValueChange = { goal = it.toInt() },
                            onValueChangeFinished = {
                                prefs.studyGoalMinutes = goal
                                onSettingsChanged()
                            },
                            valueRange = 15f..180f,
                            steps = 10,
                            modifier = Modifier.weight(1f),
                            colors = SliderDefaults.colors(thumbColor = Maroon, activeTrackColor = Maroon)
                        )
                        Text("$goal", fontWeight = FontWeight.Bold, color = Maroon, fontSize = 18.sp)
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    val colors = LocalAppColors.current
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
        Icon(icon, null, tint = Maroon, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(8.dp))
        Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = colors.ink)
    }
}

@Composable
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    val colors = LocalAppColors.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.card,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp), content = content)
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Maroon,
    focusedLabelColor = Maroon,
    cursorColor = Maroon
)
