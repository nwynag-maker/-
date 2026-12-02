package com.example.mozakerati.ui.notes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mozakerati.ui.components.AppBottomBar
import com.example.mozakerati.ui.components.routeForTab
import com.example.mozakerati.ui.theme.CardCream
import com.example.mozakerati.ui.theme.Cream
import com.example.mozakerati.ui.theme.Ink
import com.example.mozakerati.ui.theme.Maroon
import kotlinx.coroutines.launch

enum class NoteCategory(val label: String, val icon: ImageVector) {
    All("الكل", Icons.Default.GridView),
    Medicine("الطب", Icons.Default.MedicalServices),
    Math("الرياضيات", Icons.Default.Calculate),
    Physics("الفيزياء", Icons.Default.Science),
    Other("أخرى", Icons.Default.MoreHoriz)
}

/** أيقونة المذكرة في القائمة بحسب مادتها */
fun NoteCategory.noteIcon(): ImageVector = when (this) {
    NoteCategory.Medicine -> Icons.Default.MedicalServices
    NoteCategory.Math -> Icons.Default.Calculate
    NoteCategory.Physics -> Icons.Default.Science
    else -> Icons.Default.Description
}

data class Note(
    val id: Long = 0,
    val title: String,
    val summary: String,
    val createdAt: Long,
    val pages: Int,
    val category: NoteCategory,
    val pinned: Boolean = false,
    val tag: String = "عام",
    val body: String = "",
    val questions: List<Question> = emptyList(),
    val cloudId: String = "",
    val updatedAt: Long = 0L
)

private val IconTint = Color(0xFFEBD8D6)

@Composable
fun NotesScreen(
    onBack: () -> Unit = {},
    onNavigate: (String) -> Unit = {},
    onAddNote: () -> Unit = {},
    onStartQuiz: (Note) -> Unit = {}
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        val context = LocalContext.current
        val repo = remember { NotesRepository.get(context) }
        val scope = rememberCoroutineScope()
        val allNotes by repo.notes.collectAsState(initial = emptyList())

        var query by remember { mutableStateOf("") }
        var selected by remember { mutableStateOf(NoteCategory.All) }
        var noteToDelete by remember { mutableStateOf<Note?>(null) }

        val visible = allNotes.filter { note ->
            (selected == NoteCategory.All || note.category == selected) &&
                (query.isBlank() || note.title.contains(query.trim()) || note.summary.contains(query.trim()))
        }

        Scaffold(
            containerColor = Cream,
            bottomBar = { AppBottomBar(selected = 0) { onNavigate(routeForTab(it)) } },
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = onAddNote,
                    containerColor = Maroon,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(28.dp),
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("إضافة مذكرة جديدة", fontSize = 17.sp, fontWeight = FontWeight.Bold) }
                )
            },
            floatingActionButtonPosition = FabPosition.Center
        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .padding(horizontal = 16.dp)
            ) {
                Header(onBack)
                Tagline()
                Spacer(Modifier.height(12.dp))
                SearchField(query) { query = it }
                Spacer(Modifier.height(16.dp))
                CategoryChips(selected) { selected = it }
                Spacer(Modifier.height(16.dp))

                if (visible.isEmpty()) {
                    EmptyState(hasNotes = allNotes.isNotEmpty())
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 88.dp)
                    ) {
                        itemsIndexed(visible, key = { _, note -> note.id }) { index, note ->
                            NoteCard(
                                note = note,
                                accent = if (index % 2 == 0) Maroon else Ink,
                                onQuiz = { onStartQuiz(note) },
                                onDelete = { noteToDelete = note }
                            )
                        }
                    }
                }
            }
        }

        noteToDelete?.let { note ->
            AlertDialog(
                onDismissRequest = { noteToDelete = null },
                containerColor = CardCream,
                title = { Text("حذف المذكرة؟") },
                text = { Text("سيتم حذف «${note.title}» وأسئلتها نهائيًا.") },
                confirmButton = {
                    TextButton(onClick = {
                        scope.launch { repo.delete(note.id) }
                        noteToDelete = null
                    }) { Text("حذف", color = Maroon) }
                },
                dismissButton = {
                    TextButton(onClick = { noteToDelete = null }) { Text("إلغاء", color = Ink) }
                }
            )
        }
    }
}

@Composable
private fun Header(onBack: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            onClick = onBack,
            shape = CircleShape,
            color = CardCream,
            shadowElevation = 2.dp,
            modifier = Modifier
                .size(44.dp)
                .align(Alignment.CenterStart)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Default.ChevronLeft, contentDescription = "رجوع", tint = Maroon)
            }
        }
        Text("مذكراتي", fontSize = 34.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
        Icon(
            Icons.Default.School,
            contentDescription = null,
            tint = Ink,
            modifier = Modifier
                .size(48.dp)
                .align(Alignment.CenterEnd)
        )
    }
}

@Composable
private fun Tagline() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.width(24.dp).height(2.dp).background(Maroon))
        Text(
            "كل ملاحظاتك في مكان واحد",
            modifier = Modifier.padding(horizontal = 12.dp),
            fontSize = 16.sp,
            color = Ink
        )
        Box(Modifier.width(24.dp).height(2.dp).background(Maroon))
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text("البحث في مذكراتك...") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "بحث") },
        singleLine = true,
        shape = RoundedCornerShape(28.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = CardCream,
            unfocusedContainerColor = CardCream,
            focusedBorderColor = Maroon,
            unfocusedBorderColor = Color.Transparent,
            cursorColor = Maroon
        )
    )
}

@Composable
private fun CategoryChips(selected: NoteCategory, onSelect: (NoteCategory) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(NoteCategory.entries) { category ->
            val isSelected = category == selected
            Surface(
                onClick = { onSelect(category) },
                shape = RoundedCornerShape(50),
                color = if (isSelected) Maroon else CardCream,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        category.icon,
                        contentDescription = null,
                        tint = if (isSelected) Color.White else Maroon,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        category.label,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (isSelected) Color.White else Ink
                    )
                }
            }
        }
    }
}

@Composable
private fun NoteCard(note: Note, accent: Color, onQuiz: () -> Unit, onDelete: () -> Unit) {
    var menuOpen by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CardCream,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // الشريط الملوّن على الحافة اليمنى
            Box(Modifier.width(6.dp).fillMaxHeight().background(accent))
            Spacer(Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(IconTint, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(note.category.noteIcon(), contentDescription = null, tint = Maroon, modifier = Modifier.size(36.dp))
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp, vertical = 14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        note.title,
                        modifier = Modifier.weight(1f, fill = false),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (note.pinned) {
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            Icons.Default.PushPin,
                            contentDescription = "مثبّتة",
                            tint = Maroon,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Text(
                    note.summary,
                    fontSize = 14.sp,
                    color = Ink.copy(alpha = 0.65f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MetaItem(Icons.Default.Schedule, formatWhen(note.createdAt))
                    Text("|", modifier = Modifier.padding(horizontal = 8.dp), color = Ink.copy(alpha = 0.3f))
                    MetaItem(Icons.Default.Description, "${note.pages} صفحة")
                }
            }
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "خيارات", tint = Maroon)
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                if (note.questions.isEmpty()) "اختبرني (لا توجد أسئلة)"
                                else "اختبرني (${note.questions.size} سؤال)"
                            )
                        },
                        leadingIcon = { Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Maroon) },
                        enabled = note.questions.isNotEmpty(),
                        onClick = { menuOpen = false; onQuiz() }
                    )
                    DropdownMenuItem(
                        text = { Text("حذف المذكرة") },
                        leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = Maroon) },
                        onClick = { menuOpen = false; onDelete() }
                    )
                }
            }
        }
    }
}

@Composable
private fun MetaItem(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = Maroon, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text(text, fontSize = 13.sp, color = Ink.copy(alpha = 0.8f))
    }
}

@Composable
private fun EmptyState(hasNotes: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            if (hasNotes) "لا توجد مذكرات مطابقة" else "لا توجد مذكرات بعد",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Ink
        )
        Spacer(Modifier.height(4.dp))
        Text(
            if (hasNotes) "جرّب كلمة بحث أخرى، أو غيّر التصنيف."
            else "اضغط «إضافة مذكرة جديدة» لتبدأ.",
            fontSize = 14.sp,
            color = Ink.copy(alpha = 0.65f),
            textAlign = TextAlign.Center
        )
    }
}
