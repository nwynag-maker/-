package com.example.mozakerati.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalLibrary
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.mozakerati.ui.theme.LocalAppColors
import com.example.mozakerati.ui.theme.Maroon

/** الترتيب من اليمين: المكتبة (0)، الرئيسية (1)، التقارير (2)، حسابي (3) */
@Composable
fun AppBottomBar(selected: Int, onSelect: (Int) -> Unit) {
    val colors = LocalAppColors.current
    val items = listOf(
        "المكتبة" to Icons.Default.LocalLibrary,
        "الرئيسية" to Icons.Default.Home,
        "التقارير" to Icons.Default.BarChart,
        "حسابي" to Icons.Default.Person
    )
    NavigationBar(containerColor = colors.card) {
        items.forEachIndexed { index, (label, icon) ->
            NavigationBarItem(
                selected = selected == index,
                onClick = { onSelect(index) },
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color.White,
                    selectedTextColor = Maroon,
                    indicatorColor = Maroon,
                    unselectedIconColor = colors.ink,
                    unselectedTextColor = colors.ink
                )
            )
        }
    }
}

fun routeForTab(index: Int): String = when (index) {
    0 -> "notes"
    1 -> "home"
    2 -> "stats"
    else -> "account"
}
