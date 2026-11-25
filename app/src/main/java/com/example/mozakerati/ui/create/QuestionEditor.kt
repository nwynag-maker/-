package com.example.mozakerati.ui.create

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.mozakerati.ui.notes.ComparisonRow
import com.example.mozakerati.ui.notes.MatchPair
import com.example.mozakerati.ui.notes.Question
import com.example.mozakerati.ui.notes.QuestionType
import com.example.mozakerati.ui.theme.CardCream
import com.example.mozakerati.ui.theme.Cream
import com.example.mozakerati.ui.theme.Ink
import com.example.mozakerati.ui.theme.Maroon

@Composable
fun QuestionEditorDialog(onDismiss: () -> Unit, onAdd: (Question) -> Unit) {
    var type by remember { mutableStateOf(QuestionType.MultipleChoice) }
    var text by remember { mutableStateOf("") }
    val options = remember { mutableStateListOf("", "", "", "") }
    var correct by remember { mutableIntStateOf(0) }
    var isTrue by remember { mutableStateOf(true) }
    var answer by remember { mutableStateOf("") }
    val pairs = remember { mutableStateListOf(MatchPair(), MatchPair(), MatchPair()) }
    var firstName by remember { mutableStateOf("") }
    var secondName by remember { mutableStateOf("") }
    val rows = remember { mutableStateListOf(ComparisonRow(), ComparisonRow()) }

    val canAdd = when (type) {
        QuestionType.MultipleChoice ->
            text.isNotBlank() &&
                options.count { it.isNotBlank() } >= 2 &&
                options.getOrNull(correct)?.isNotBlank() == true
        QuestionType.TrueFalse -> text.isNotBlank()
        QuestionType.FillBlank, QuestionType.ShortAnswer -> text.isNotBlank() && answer.isNotBlank()
        QuestionType.Essay -> text.isNotBlank()
        QuestionType.Matching -> pairs.count { it.left.isNotBlank() && it.right.isNotBlank() } >= 2
        QuestionType.Comparison ->
            firstName.isNotBlank() && secondName.isNotBlank() && rows.any { it.aspect.isNotBlank() }
    }

    fun build(): Question = when (type) {
        QuestionType.MultipleChoice -> {
            val correctText = options[correct].trim()
            val cleaned = options.map { it.trim() }.filter { it.isNotEmpty() }
            Question(
                type = type,
                text = text.trim(),
                options = cleaned,
                correctIndex = cleaned.indexOf(correctText).coerceAtLeast(0)
            )
        }
        QuestionType.TrueFalse -> Question(type = type, text = text.trim(), isTrue = isTrue)
        QuestionType.FillBlank, QuestionType.ShortAnswer, QuestionType.Essay ->
            Question(type = type, text = text.trim(), answer = answer.trim())
        QuestionType.Matching -> Question(
            type = type,
            text = text.trim().ifBlank { "صِل بين العناصر التالية" },
            pairs = pairs
                .filter { it.left.isNotBlank() && it.right.isNotBlank() }
                .map { MatchPair(it.left.trim(), it.right.trim()) }
        )
        QuestionType.Comparison -> Question(
            type = type,
            text = text.trim().ifBlank { "قارن بين ${firstName.trim()} و${secondName.trim()}" },
            firstName = firstName.trim(),
            secondName = secondName.trim(),
            rows = rows
                .filter { it.aspect.isNotBlank() }
                .map { ComparisonRow(it.aspect.trim(), it.first.trim(), it.second.trim()) }
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = CardCream,
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
                    .heightIn(max = 640.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("إضافة سؤال", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
                    Spacer(Modifier.height(12.dp))

                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState())
                    ) {
                        TypePicker(type) { type = it }
                        Spacer(Modifier.height(12.dp))

                        when (type) {
                            QuestionType.MultipleChoice -> {
                                AppField(text, { text = it }, "نص السؤال", minLines = 2)
                                Spacer(Modifier.height(8.dp))
                                Text("الخيارات — حدّد الإجابة الصحيحة", fontSize = 13.sp, color = Ink.copy(alpha = 0.7f))
                                options.forEachIndexed { i, option ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        RadioButton(
                                            selected = correct == i,
                                            onClick = { correct = i },
                                            colors = RadioButtonDefaults.colors(selectedColor = Maroon)
                                        )
                                        AppField(option, { options[i] = it }, "الخيار ${i + 1}", Modifier.weight(1f), singleLine = true)
                                        if (options.size > 2) {
                                            RemoveButton("حذف الخيار") {
                                                options.removeAt(i)
                                                if (correct == i) correct = 0 else if (correct > i) correct -= 1
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                }
                                if (options.size < 6) AddRowButton("إضافة خيار") { options.add("") }
                            }

                            QuestionType.TrueFalse -> {
                                AppField(text, { text = it }, "نص العبارة", minLines = 2)
                                Spacer(Modifier.height(8.dp))
                                Text("الإجابة الصحيحة", fontSize = 13.sp, color = Ink.copy(alpha = 0.7f))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(
                                        selected = isTrue,
                                        onClick = { isTrue = true },
                                        colors = RadioButtonDefaults.colors(selectedColor = Maroon)
                                    )
                                    Text("صح", fontSize = 16.sp, color = Ink)
                                    Spacer(Modifier.width(24.dp))
                                    RadioButton(
                                        selected = !isTrue,
                                        onClick = { isTrue = false },
                                        colors = RadioButtonDefaults.colors(selectedColor = Maroon)
                                    )
                                    Text("خطأ", fontSize = 16.sp, color = Ink)
                                }
                            }

                            QuestionType.FillBlank -> {
                                AppField(text, { text = it }, "الجملة", minLines = 2, hint = "ضع مكان الفراغ: _____")
                                AddRowButton("إدراج فراغ") { text = text.trimEnd() + " _____ " }
                                AppField(answer, { answer = it }, "الكلمة الصحيحة", singleLine = true)
                            }

                            QuestionType.ShortAnswer -> {
                                AppField(text, { text = it }, "نص السؤال", minLines = 2)
                                Spacer(Modifier.height(8.dp))
                                AppField(answer, { answer = it }, "الإجابة", minLines = 2)
                            }

                            QuestionType.Essay -> {
                                AppField(text, { text = it }, "نص السؤال", minLines = 3)
                                Spacer(Modifier.height(8.dp))
                                AppField(answer, { answer = it }, "نقاط الإجابة النموذجية (اختياري)", minLines = 4)
                            }

                            QuestionType.Matching -> {
                                AppField(text, { text = it }, "التعليمات (اختياري)", singleLine = true)
                                Spacer(Modifier.height(8.dp))
                                pairs.forEachIndexed { i, pair ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        AppField(
                                            pair.left,
                                            { pairs[i] = pairs[i].copy(left = it) },
                                            "العنصر ${i + 1}",
                                            Modifier.weight(1f),
                                            singleLine = true
                                        )
                                        Icon(
                                            Icons.Default.SwapHoriz,
                                            contentDescription = null,
                                            tint = Maroon,
                                            modifier = Modifier.padding(horizontal = 4.dp)
                                        )
                                        AppField(
                                            pair.right,
                                            { pairs[i] = pairs[i].copy(right = it) },
                                            "يقابله",
                                            Modifier.weight(1f),
                                            singleLine = true
                                        )
                                        if (pairs.size > 2) RemoveButton("حذف الزوج") { pairs.removeAt(i) }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                }
                                if (pairs.size < 8) AddRowButton("إضافة زوج") { pairs.add(MatchPair()) }
                            }

                            QuestionType.Comparison -> {
                                AppField(text, { text = it }, "عنوان المقارنة (اختياري)", singleLine = true)
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    AppField(firstName, { firstName = it }, "الطرف الأول", Modifier.weight(1f), singleLine = true)
                                    AppField(secondName, { secondName = it }, "الطرف الثاني", Modifier.weight(1f), singleLine = true)
                                }
                                Spacer(Modifier.height(8.dp))
                                rows.forEachIndexed { i, row ->
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = CardCream,
                                        border = BorderStroke(1.dp, Ink.copy(alpha = 0.12f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(Modifier.padding(8.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                AppField(
                                                    row.aspect,
                                                    { rows[i] = rows[i].copy(aspect = it) },
                                                    "جانب المقارنة ${i + 1}",
                                                    Modifier.weight(1f),
                                                    singleLine = true
                                                )
                                                if (rows.size > 1) RemoveButton("حذف الجانب") { rows.removeAt(i) }
                                            }
                                            Spacer(Modifier.height(6.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                AppField(
                                                    row.first,
                                                    { rows[i] = rows[i].copy(first = it) },
                                                    firstName.ifBlank { "الأول" },
                                                    Modifier.weight(1f),
                                                    singleLine = true
                                                )
                                                AppField(
                                                    row.second,
                                                    { rows[i] = rows[i].copy(second = it) },
                                                    secondName.ifBlank { "الثاني" },
                                                    Modifier.weight(1f),
                                                    singleLine = true
                                                )
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(8.dp))
                                }
                                if (rows.size < 8) AddRowButton("إضافة جانب مقارنة") { rows.add(ComparisonRow()) }
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { onAdd(build()) },
                            enabled = canAdd,
                            shape = RoundedCornerShape(24.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Maroon, contentColor = Color.White),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text("إضافة السؤال", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                        TextButton(onClick = onDismiss) {
                            Text("إلغاء", color = Ink)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TypePicker(selected: QuestionType, onSelect: (QuestionType) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        QuestionType.entries.chunked(2).forEach { rowTypes ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rowTypes.forEach { t ->
                    TypeChip(t, t == selected, Modifier.weight(1f)) { onSelect(t) }
                }
                if (rowTypes.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun TypeChip(type: QuestionType, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) Maroon else Cream,
        border = if (selected) null else BorderStroke(1.dp, Ink.copy(alpha = 0.15f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                type.icon,
                contentDescription = null,
                tint = if (selected) Color.White else Maroon,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                type.label,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = if (selected) Color.White else Ink,
                maxLines = 2
            )
        }
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Maroon,
    focusedLabelColor = Maroon,
    cursorColor = Maroon,
    focusedContainerColor = Cream,
    unfocusedContainerColor = Cream
)

@Composable
private fun AppField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
    minLines: Int = 1,
    singleLine: Boolean = false,
    hint: String? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = modifier,
        label = { Text(label) },
        minLines = minLines,
        singleLine = singleLine,
        supportingText = if (hint != null) {
            { Text(hint) }
        } else null,
        shape = RoundedCornerShape(14.dp),
        colors = fieldColors()
    )
}

@Composable
private fun RemoveButton(description: String, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(Icons.Default.Close, contentDescription = description, tint = Ink.copy(alpha = 0.6f))
    }
}

@Composable
private fun AddRowButton(label: String, onClick: () -> Unit) {
    TextButton(onClick = onClick) {
        Icon(Icons.Default.Add, contentDescription = null, tint = Maroon)
        Spacer(Modifier.width(4.dp))
        Text(label, color = Maroon)
    }
}

/** سطر ملخّص لسؤال أُضيف، مع زر حذف */
@Composable
fun QuestionSummaryRow(question: Question, onDelete: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CardCream,
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(question.type.icon, contentDescription = null, tint = Maroon, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(question.type.label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Maroon)
                Text(question.text, fontSize = 14.sp, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Close, contentDescription = "حذف السؤال", tint = Ink.copy(alpha = 0.6f))
            }
        }
    }
}
