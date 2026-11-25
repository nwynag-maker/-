package com.example.mozakerati

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.mozakerati.ui.create.CreateNoteScreen
import com.example.mozakerati.ui.home.HomeScreen
import com.example.mozakerati.ui.notes.Note
import com.example.mozakerati.ui.notes.NotesScreen
import com.example.mozakerati.ui.quiz.QuizScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                var route by remember { mutableStateOf("home") }
                var cameFrom by remember { mutableStateOf("home") }
                var quizNote by remember { mutableStateOf<Note?>(null) }

                // الشاشات الجاهزة فقط، والباقي يضاف لاحقًا
                val ready = setOf("home", "notes", "create")
                val go: (String) -> Unit = { target ->
                    if (target in ready) {
                        if (target == "create") cameFrom = route
                        route = target
                    }
                }

                BackHandler(enabled = route != "home") { route = "home" }

                val note = quizNote
                when {
                    route == "quiz" && note != null -> QuizScreen(
                        noteTitle = note.title,
                        questions = note.questions,
                        onExit = { route = "notes" }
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
                    else -> HomeScreen(onNavigate = go)
                }
            }
        }
    }
}
