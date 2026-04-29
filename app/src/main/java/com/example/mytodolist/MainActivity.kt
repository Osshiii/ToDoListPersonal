package com.example.mytodolist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.MaterialTheme

// ═══════════════════════════════════════════════════════════════════
//  ENTRY POINT
// ═══════════════════════════════════════════════════════════════════
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DailyTaskTheme {
                AppRoot()
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
//  MATERIAL 3 THEME
// ═══════════════════════════════════════════════════════════════════
object AppColors {
    val Primary          = Color(0xFF63A268)
    val PrimaryDark      = Color(0xFF4E7E51)
    val PrimaryLight     = Color(0xFFE8F5E9)
    val PrimaryContainer = Color(0xFFC8E6C9)
    val Accent           = Color(0xFFFFCCBC)
    val AccentLight      = Color(0xFFFFF3E0)
    val Background       = Color(0xFFF7F9F7)
    val Surface          = Color.White
    val OnPrimary        = Color.White
    val OnBackground     = Color(0xFF2E4D30)
    val OnSurface        = Color(0xFF2E4D30)
    val TextSecondary    = Color(0xFF6B8E6E)
    val TextHint         = Color(0xFFA8BFA9)
    val Error            = Color(0xFFE57373)
    val CheckGreen       = Color(0xFF81C784)
    val Divider          = Color(0xFFE0EADE)
    val CardShadow       = Color(0x122E4D30)
    val ChipBorder       = Color(0xFFE0EADE)
}

@Composable
fun DailyTaskTheme(content: @Composable () -> Unit) {
    val colorScheme = lightColorScheme(
        primary          = AppColors.Primary,
        onPrimary        = AppColors.OnPrimary,
        primaryContainer = AppColors.PrimaryContainer,
        secondary        = AppColors.Accent,
        onSecondary      = AppColors.OnPrimary,
        tertiary         = AppColors.TextHint,
        background       = AppColors.Background,
        surface          = AppColors.Surface,
        onBackground     = AppColors.OnBackground,
        onSurface        = AppColors.OnSurface
    )
    MaterialTheme(colorScheme = colorScheme, content = content)
}

// ═══════════════════════════════════════════════════════════════════
//  APP ROOT
// ═══════════════════════════════════════════════════════════════════
@Composable
fun AppRoot() {
    val tasks: SnapshotStateList<Task> = remember { mutableStateListOf() }
    val categories: SnapshotStateList<Category> = remember {
        mutableStateListOf(*defaultCategories.toTypedArray())
    }

    var currentScreen by remember { mutableStateOf(Screen.HOME) }

    Scaffold(
        containerColor = AppColors.Background,
        bottomBar = {
            AppBottomBar(
                currentScreen = currentScreen,
                onNavigate    = { currentScreen = it }
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            AnimatedContent(
                targetState   = currentScreen,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label         = "screen_transition"
            ) { screen ->
                when (screen) {
                    Screen.HOME     -> TaskScreen(tasks = tasks, categories = categories)
                    Screen.CALENDAR -> CalendarScreen(tasks = tasks, categories = categories)
                    Screen.PROFILE  -> ProfileScreen(tasks = tasks)
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
//  BOTTOM NAV — 3 tab: HOME (Task), CALENDAR, PROFILE
// ═══════════════════════════════════════════════════════════════════
data class NavItem(
    val screen: Screen,
    val label: String,
    val icon: ImageVector
)

@Composable
fun AppBottomBar(
    currentScreen: Screen,
    onNavigate: (Screen) -> Unit
) {
    val items = listOf(
        // ← Icon diganti ke Assignment (lebih cocok untuk Task)
        NavItem(Screen.HOME,     "Daftar",     Icons.Rounded.Assignment),
        NavItem(Screen.CALENDAR, "Kalender", Icons.Rounded.CalendarMonth),
        NavItem(Screen.PROFILE,  "Profil",   Icons.Rounded.Person)
    )

    NavigationBar(
        containerColor = AppColors.Surface,
        tonalElevation = 4.dp
    ) {
        items.forEach { item ->
            val selected = currentScreen == item.screen
            NavigationBarItem(
                selected = selected,
                onClick  = { onNavigate(item.screen) },
                icon = {
                    Icon(item.icon, contentDescription = item.label)
                },
                label = {
                    Text(
                        text       = item.label,
                        fontSize   = 11.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor   = AppColors.PrimaryDark,
                    selectedTextColor   = AppColors.PrimaryDark,
                    indicatorColor      = AppColors.PrimaryLight,
                    unselectedIconColor = AppColors.TextHint,
                    unselectedTextColor = AppColors.TextHint
                )
            )
        }
    }
}