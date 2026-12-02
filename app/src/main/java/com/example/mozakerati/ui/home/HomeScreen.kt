package com.example.mozakerati.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mozakerati.R
import com.example.mozakerati.ui.components.AppBottomBar
import com.example.mozakerati.ui.components.routeForTab
import com.example.mozakerati.ui.theme.CardCream
import com.example.mozakerati.ui.theme.Cream
import com.example.mozakerati.ui.theme.Ink
import com.example.mozakerati.ui.theme.LocalAppColors
import com.example.mozakerati.ui.theme.Maroon

@Composable
fun HomeScreen(onNavigate: (String) -> Unit = {}) {
    // الواجهة كلها من اليمين إلى اليسار
    val colors = LocalAppColors.current
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            containerColor = colors.background,
            bottomBar = { AppBottomBar(selected = 1) { onNavigate(routeForTab(it)) } }
        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                TopBar { onNavigate("settings") }

                Image(
                    painter = painterResource(R.drawable.logo_home),
                    contentDescription = "شعار مذاكرتي",
                    modifier = Modifier.height(200.dp)
                )

                Text(
                    text = "معك نحو مستقبل أفضل",
                    color = Maroon,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 12.dp)
                )

                WelcomeCard()
                Spacer(Modifier.height(16.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    HomeTile("مذكراتي", Icons.Default.MenuBook, Modifier.weight(1f)) { onNavigate("notes") }
                    HomeTile("إنشاء مذكرة", Icons.Default.NoteAdd, Modifier.weight(1f)) { onNavigate("create") }
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    HomeTile("مهامي", Icons.Default.Checklist, Modifier.weight(1f)) { onNavigate("tasks") }
                    HomeTile("إحصائياتي", Icons.Default.BarChart, Modifier.weight(1f)) { onNavigate("stats") }
                }

                Spacer(Modifier.height(16.dp))
                TipCard()
            }
        }
    }
}

@Composable
private fun TopBar(onSettings: () -> Unit) {
    val colors = LocalAppColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // في RTL العنصر الأول يظهر على اليمين
        Box {
            RoundIconButton(Icons.Default.Notifications, "الإشعارات", colors.card) {}
            Box(
                Modifier
                    .size(10.dp)
                    .background(Maroon, CircleShape)
                    .align(Alignment.TopEnd)
            )
        }
        RoundIconButton(Icons.Default.Settings, "الإعدادات", colors.card, onSettings)
    }
}

@Composable
private fun RoundIconButton(
    icon: ImageVector,
    description: String,
    surfaceColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = surfaceColor,
        shadowElevation = 2.dp,
        modifier = Modifier.size(44.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = description, tint = Maroon)
        }
    }
}

@Composable
private fun WelcomeCard() {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = CardCream,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.School,
                contentDescription = null,
                tint = Ink,
                modifier = Modifier.size(56.dp)
            )
            Spacer(Modifier.width(16.dp))
            Column {
                Text("مرحباً بك مجدداً!", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
                Text("لنبدأ رحلة المذاكرة اليوم", fontSize = 14.sp, color = Ink.copy(alpha = 0.7f))
            }
        }
    }
}

@Composable
private fun HomeTile(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = CardCream,
        shadowElevation = 2.dp,
        modifier = modifier
            .height(120.dp)
            .border(1.dp, Ink.copy(alpha = 0.6f), RoundedCornerShape(24.dp))
    ) {
        Box(Modifier.fillMaxSize().padding(12.dp)) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(icon, contentDescription = null, tint = Ink, modifier = Modifier.size(44.dp))
                Spacer(Modifier.height(8.dp))
                Text(title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Ink, textAlign = TextAlign.Center)
            }
            Icon(
                Icons.Default.ChevronLeft,
                contentDescription = null,
                tint = Maroon,
                modifier = Modifier.align(Alignment.CenterStart)
            )
        }
    }
}

@Composable
private fun TipCard() {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = CardCream,
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Lightbulb,
                contentDescription = null,
                tint = Maroon,
                modifier = Modifier.size(48.dp)
            )
            Spacer(Modifier.width(16.dp))
            Column {
                Text("تذكّر دائماً ..", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Maroon)
                Text("الاجتهاد اليوم يصنع النجاح غداً", fontSize = 15.sp, color = Ink)
            }
        }
    }
}
