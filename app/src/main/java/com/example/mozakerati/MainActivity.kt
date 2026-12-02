package com.example.mozakerati

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.mozakerati.data.AppDatabase
import com.example.mozakerati.ui.account.AccountScreen
import com.example.mozakerati.ui.create.CreateNoteScreen
import com.example.mozakerati.ui.home.HomeScreen
import com.example.mozakerati.ui.notes.Note
import com.example.mozakerati.ui.notes.NotesRepository
import com.example.mozakerati.ui.notes.NotesScreen
import com.example.mozakerati.ui.quiz.QuizScreen
import com.example.mozakerati.ui.settings.SettingsPrefs
import com.example.mozakerati.ui.settings.SettingsScreen
import com.example.mozakerati.ui.stats.StatsScreen
import com.example.mozakerati.ui.tasks.TasksScreen
import com.example.mozakerati.ui.theme.MozakeratiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // نفتح قاعدة البيانات في الخلفية، ثم نزامن إن كان المستخدم مسجّلًا
        Thread {
            AppDatabase.get(applicationContext).openHelper.writableDatabase
            NotesRepository.get(applicationContext).syncInBackground()
        }.start()
        setContent {
            val context = LocalContext.current
            val prefs = remember { SettingsPrefs.get(context) }
            var themeTick by remember { mutableStateOf(0) }
            // إعادة قراءة التفضيلات عند أي تغيير من شاشة الإعدادات
            val dark = remember(themeTick) { prefs.darkMode }
            val fontScale = remember(themeTick) { prefs.fontScale }

            MozakeratiTheme(darkTheme = dark, fontScaleKey = fontScale) {
                var route by remember { mutableStateOf("home") }
                var cameFrom by remember { mutableStateOf("home") }
                var quizNote by remember { mutableStateOf<Note?>(null) }

                val ready = setOf(
                    "home", "notes", "create", "quiz",
                    "settings", "stats", "account", "tasks"
                )
                val go: (String) -> Unit = { target ->
                    if (target in ready) {
                        if (target == "create") cameFrom = route
                        route = target
                    }
                }

                BackHandler(enabled = route != "home") {
                    route = when (route) {
                        "quiz" -> "notes"
                        "create" -> cameFrom
                        "settings" -> if (cameFrom == "account") "account" else "home"
                        else -> "home"
                    }
                }

                val note = quizNote
                when {
                    route == "quiz" && note != null -> QuizScreen(
                        noteTitle = note.title,
                        questions = note.questions,
                        onExit = { route = "notes" },
                        onFinished = { score, total ->
                            SettingsPrefs.get(context).addQuizAttempt(note.title, score, total)
                        }
                    )
                    route == "notes" -> NotesScreen(
                        onBack = { route = "home" },
                        onNavigate = go,
                        onAddNote = { go("create") },
                        onStartQuiz = { quizNote = it; route = "quiz" }
                    )
                    route == "create" -> CreateNoteScreen(
                        onBack = { route = cameFrom },
                        onSaved = { route = "notes" }
                    )
                    route == "settings" -> SettingsScreen(
                        onBack = {
                            route = if (cameFrom == "account") "account" else "home"
                        },
                        onSettingsChanged = { themeTick++ }
                    )
                    route == "stats" -> StatsScreen(onNavigate = go)
                    route == "account" -> AccountScreen(onNavigate = {
                        if (it == "settings") cameFrom = "account"
                        go(it)
                    })
                    route == "tasks" -> TasksScreen(onBack = { route = "home" })
                    else -> HomeScreen(onNavigate = go)
                }
            }
        }
    }
}
