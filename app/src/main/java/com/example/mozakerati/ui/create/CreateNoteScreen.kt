package com.example.mozakerati.ui.create

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mozakerati.ui.notes.Note
import com.example.mozakerati.ui.notes.NoteCategory
import com.example.mozakerati.ui.notes.NotesRepository
import com.example.mozakerati.ui.notes.Question
import com.example.mozakerati.ui.theme.CardCream
import com.example.mozakerati.ui.theme.Cream
import com.example.mozakerati.ui.theme.Ink
import com.example.mozakerati.ui.theme.LocalAppColors
import com.example.mozakerati.ui.theme.Maroon
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

private val TagOptions = listOf("عام", "مهم", "مراجعة", "امتحان")
private val SubjectOptions = NoteCategory.entries.filter { it != NoteCategory.All }

@Composable
fun CreateNoteScreen(
    onBack: () -> Unit = {},
    onSaved: () -> Unit = {}
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        val context = LocalContext.current
        val repo = remember { NotesRepository.get(context) }
        val scope = rememberCoroutineScope()
        var saving by remember { mutableStateOf(false) }
        val comingSoon = { Toast.makeText(context, "هذه الميزة قريبًا", Toast.LENGTH_SHORT).show() }

        var title by remember { mutableStateOf("") }
        var titleError by remember { mutableStateOf(false) }
        var subject by remember { mutableStateOf<NoteCategory?>(null) }
        var tag by remember { mutableStateOf(TagOptions.first()) }
        var body by remember { mutableStateOf(TextFieldValue("")) }
        val undoStack = remember { mutableStateListOf<String>() }
        val redoStack = remember { mutableStateListOf<String>() }
        var pinned by remember { mutableStateOf(false) }
        val questions = remember { mutableStateListOf<Question>() }
        var showQuestionDialog by remember { mutableStateOf(false) }
        var showDiscardDialog by remember { mutableStateOf(false) }
        val today = remember { SimpleDateFormat("yyyy/MM/dd", Locale.US).format(Date()) }

        val hasContent = title.isNotBlank() || body.text.isNotBlank()
        val requestExit = { if (hasContent) showDiscardDialog = true else onBack() }
        BackHandler { requestExit() }

        fun updateBody(new: TextFieldValue) {
            if (new.text != body.text) {
                undoStack.add(body.text)
                redoStack.clear()
            }
            body = new
        }

        fun undo() {
            if (undoStack.isEmpty()) return
            redoStack.add(body.text)
            val t = undoStack.removeAt(undoStack.lastIndex)
            body = TextFieldValue(t, TextRange(t.length))
        }

        fun redo() {
            if (redoStack.isEmpty()) return
            undoStack.add(body.text)
            val t = redoStack.removeAt(redoStack.lastIndex)
            body = TextFieldValue(t, TextRange(t.length))
        }

        fun prefixLine(prefix: String) {
            val text = body.text
            val cursor = body.selection.start
            val lineStart = text.lastIndexOf('\n', cursor - 1) + 1
            updateBody(
                TextFieldValue(
                    text.substring(0, lineStart) + prefix + text.substring(lineStart),
                    TextRange(cursor + prefix.length)
                )
            )
        }

        fun save() {
            if (saving) return
            if (title.isBlank()) {
                titleError = true
                return
            }
            saving = true
            val category = subject ?: NoteCategory.Other
            val firstLine = body.text.trim().lineSequence().firstOrNull().orEmpty().take(60)
            val note = Note(
                title = title.trim(),
                summary = firstLine.ifBlank { "بدون نص" },
                createdAt = System.currentTimeMillis(),
                pages = maxOf(1, (body.text.length + 1499) / 1500),
                category = category,
                pinned = pinned,
                tag = tag,
                body = body.text,
                questions = questions.toList()
            )
            scope.launch {
                repo.add(note)
                onSaved()
            }
        }

        Scaffold(containerColor = Cream) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Header(onBack = requestExit)
                Spacer(Modifier.height(16.dp))

                NotebookCard(
                    title = title,
                    onTitleChange = { title = it; titleError = false },
                    titleError = titleError,
                    subject = subject,
                    onSubject = { subject = it },
                    tag = tag,
                    onTag = { tag = it },
                    body = body,
                    onBodyChange = ::updateBody,
                    canUndo = undoStack.isNotEmpty(),
                    canRedo = redoStack.isNotEmpty(),
                    onUndo = ::undo,
                    onRedo = ::redo,
                    onBullets = { prefixLine("• ") },
                    onNumbers = { prefixLine("1. ") },
                    onComingSoon = comingSoon
                )

                Spacer(Modifier.height(16.dp))

                // في RTL: بطاقة التاريخ على اليمين وبطاقة التثبيت على اليسار
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    InfoCard(Modifier.weight(1f)) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = Maroon)
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("تاريخ الإضافة", fontSize = 12.sp, color = Ink.copy(alpha = 0.65f))
                            Text(today, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Ink)
                        }
                    }
                    InfoCard(Modifier.weight(1f)) {
                        Icon(Icons.Default.PushPin, contentDescription = null, tint = Maroon)
                        Spacer(Modifier.width(8.dp))
                        Text("تثبيت المذكرة", modifier = Modifier.weight(1f), fontSize = 14.sp, color = Ink)
                        Switch(
                            checked = pinned,
                            onCheckedChange = { pinned = it },
                            modifier = Modifier.scale(0.8f),
                            colors = SwitchDefaults.colors(
                                checkedTrackColor = Maroon,
                                checkedThumbColor = Color.White
                            )
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    OutlinedButton(
                        onClick = { showQuestionDialog = true },
                        shape = RoundedCornerShape(28.dp),
                        border = BorderStroke(1.5.dp, Maroon),
                        modifier = Modifier
                            .fillMaxWidth(0.75f)
                            .height(52.dp)
                    ) {
                        Icon(Icons.Default.QuestionMark, contentDescription = null, tint = Maroon)
                        Spacer(Modifier.width(8.dp))
                        Text("إضافة سؤال", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Maroon)
                    }
                }
                if (questions.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    questions.forEachIndexed { index, question ->
                        QuestionSummaryRow(question, onDelete = { questions.removeAt(index) })
                        Spacer(Modifier.height(6.dp))
                    }
                }

                Spacer(Modifier.height(16.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = ::save,
                        shape = RoundedCornerShape(28.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Maroon, contentColor = Color.White),
                        modifier = Modifier
                            .weight(1.4f)
                            .height(56.dp)
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("حفظ المذكرة", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = requestExit,
                        shape = RoundedCornerShape(28.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CardCream, contentColor = Maroon),
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("إلغاء", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }

        if (showQuestionDialog) {
            QuestionEditorDialog(
                onDismiss = { showQuestionDialog = false },
                onAdd = { questions.add(it); showQuestionDialog = false }
            )
        }
        if (showDiscardDialog) {
            AlertDialog(
                onDismissRequest = { showDiscardDialog = false },
                containerColor = CardCream,
                title = { Text("تجاهل المذكرة؟") },
                text = { Text("ستفقد ما كتبته ولن يُحفظ.") },
                confirmButton = {
                    TextButton(onClick = { showDiscardDialog = false; onBack() }) {
                        Text("تجاهل", color = Maroon)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDiscardDialog = false }) {
                        Text("متابعة الكتابة", color = Ink)
                    }
                }
            )
        }
    }
}

@Composable
private fun Header(onBack: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxWidth(),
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
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("إنشاء مذكرة جديدة", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
            Spacer(Modifier.height(4.dp))
            Box(
                Modifier
                    .width(120.dp)
                    .height(3.dp)
                    .background(Maroon, RoundedCornerShape(2.dp))
            )
        }
        Icon(
            Icons.Default.School,
            contentDescription = null,
            tint = Ink,
            modifier = Modifier
                .size(44.dp)
                .align(Alignment.CenterEnd)
        )
    }
}

@Composable
private fun NotebookCard(
    title: String,
    onTitleChange: (String) -> Unit,
    titleError: Boolean,
    subject: NoteCategory?,
    onSubject: (NoteCategory) -> Unit,
    tag: String,
    onTag: (String) -> Unit,
    body: TextFieldValue,
    onBodyChange: (TextFieldValue) -> Unit,
    canUndo: Boolean,
    canRedo: Boolean,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onBullets: () -> Unit,
    onNumbers: () -> Unit,
    onComingSoon: () -> Unit
) {
    val lineHeight = 34.sp
    val lineColor = if (LocalAppColors.current.isDark) Color(0xFF4A3F3A) else Color(0xFFDCD2C8)

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = CardCream,
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(500.dp)
    ) {
        Box {
            // حلقات الدفتر على الحافة اليسرى (في RTL الحافة اليسرى هي End)
            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight()
                    .padding(vertical = 20.dp),
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                repeat(10) {
                    Box(
                        Modifier
                            .width(26.dp)
                            .height(10.dp)
                            .background(Ink, RoundedCornerShape(5.dp))
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 16.dp, end = 40.dp, top = 16.dp, bottom = 4.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = onTitleChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("عنوان المذكرة...") },
                    leadingIcon = { Icon(Icons.Default.Book, contentDescription = null, tint = Maroon) },
                    singleLine = true,
                    isError = titleError,
                    supportingText = { if (titleError) Text("اكتب عنوانًا للمذكرة") },
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Cream,
                        unfocusedContainerColor = Cream,
                        focusedBorderColor = Maroon,
                        unfocusedBorderColor = Color.Transparent,
                        cursorColor = Maroon
                    )
                )

                FieldRow(Icons.Default.Layers, "اختر المادة:") {
                    DropdownChip(
                        label = subject?.label ?: "ملاحظات",
                        options = SubjectOptions,
                        optionLabel = { it.label },
                        onSelect = onSubject,
                        filled = true,
                        leadingIcon = Icons.Default.Palette
                    )
                }
                FieldRow(Icons.Default.Sell, "التصنيف:") {
                    DropdownChip(
                        label = tag,
                        options = TagOptions,
                        optionLabel = { it },
                        onSelect = onTag,
                        filled = false
                    )
                }

                // منطقة الكتابة المسطّرة
                BasicTextField(
                    value = body,
                    onValueChange = onBodyChange,
                    textStyle = TextStyle(fontSize = 17.sp, lineHeight = lineHeight, color = Ink),
                    cursorBrush = SolidColor(Maroon),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .drawBehind {
                            val step = lineHeight.toPx()
                            var y = step
                            while (y < size.height) {
                                drawLine(lineColor, Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
                                y += step
                            }
                        },
                    decorationBox = { inner ->
                        Box(Modifier.fillMaxSize()) {
                            if (body.text.isEmpty()) {
                                Text(
                                    "اكتب ملاحظاتك هنا...",
                                    fontSize = 17.sp,
                                    lineHeight = lineHeight,
                                    color = Ink.copy(alpha = 0.4f)
                                )
                            }
                            inner()
                        }
                    }
                )

                // شريط الأدوات: يمرَّر أفقيًا لأن الشاشات الصغيرة لا تتسع له
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ToolIcon(Icons.Default.Image, "إدراج صورة", onClick = onComingSoon)
                    ToolIcon(Icons.Default.AttachFile, "إرفاق ملف", onClick = onComingSoon)
                    ToolDivider()
                    ToolLetter("B", FontWeight.Bold, FontStyle.Normal, TextDecoration.None, onComingSoon)
                    ToolLetter("I", FontWeight.Normal, FontStyle.Italic, TextDecoration.None, onComingSoon)
                    ToolLetter("U", FontWeight.Normal, FontStyle.Normal, TextDecoration.Underline, onComingSoon)
                    ToolDivider()
                    ToolIcon(Icons.Default.FormatListBulleted, "قائمة نقطية", onClick = onBullets)
                    ToolIcon(Icons.Default.FormatListNumbered, "قائمة رقمية", onClick = onNumbers)
                    ToolDivider()
                    ToolIcon(Icons.Default.Undo, "تراجع", enabled = canUndo, onClick = onUndo)
                    ToolIcon(Icons.Default.Redo, "إعادة", enabled = canRedo, onClick = onRedo)
                }
            }
        }
    }
}

@Composable
private fun FieldRow(icon: ImageVector, label: String, content: @Composable () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = Maroon)
        Spacer(Modifier.width(8.dp))
        Text(label, fontSize = 15.sp, color = Ink)
        Spacer(Modifier.width(10.dp))
        content()
    }
}

@Composable
private fun <T> DropdownChip(
    label: String,
    options: List<T>,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit,
    filled: Boolean,
    leadingIcon: ImageVector? = null
) {
    var open by remember { mutableStateOf(false) }
    val contentColor = if (filled) Color.White else Maroon

    Box {
        Surface(
            onClick = { open = true },
            shape = RoundedCornerShape(50),
            color = if (filled) Maroon else Cream,
            border = if (filled) null else BorderStroke(1.dp, Ink.copy(alpha = 0.15f)),
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (leadingIcon != null) {
                    Icon(leadingIcon, contentDescription = null, tint = contentColor, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                }
                Text(label, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = contentColor)
                Spacer(Modifier.width(4.dp))
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = contentColor, modifier = Modifier.size(20.dp))
            }
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(optionLabel(option)) },
                    onClick = { onSelect(option); open = false }
                )
            }
        }
    }
}

@Composable
private fun InfoCard(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CardCream,
        shadowElevation = 2.dp,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

@Composable
private fun ToolIcon(icon: ImageVector, description: String, enabled: Boolean = true, onClick: () -> Unit) {
    IconButton(onClick = onClick, enabled = enabled, modifier = Modifier.size(40.dp)) {
        Icon(
            icon,
            contentDescription = description,
            tint = if (enabled) Ink else Ink.copy(alpha = 0.3f),
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun ToolLetter(
    letter: String,
    weight: FontWeight,
    style: FontStyle,
    decoration: TextDecoration,
    onClick: () -> Unit
) {
    IconButton(onClick = onClick, modifier = Modifier.size(40.dp)) {
        Text(letter, fontSize = 20.sp, fontWeight = weight, fontStyle = style, textDecoration = decoration, color = Ink)
    }
}

@Composable
private fun ToolDivider() {
    Box(
        Modifier
            .padding(horizontal = 6.dp)
            .width(1.dp)
            .height(24.dp)
            .background(Maroon.copy(alpha = 0.5f))
    )
}
