package com.example.mozakerati.ui.quiz

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mozakerati.ui.notes.Question
import com.example.mozakerati.ui.notes.QuestionType
import com.example.mozakerati.ui.theme.CardCream
import com.example.mozakerati.ui.theme.Cream
import com.example.mozakerati.ui.theme.Ink
import com.example.mozakerati.ui.theme.LocalAppColors
import com.example.mozakerati.ui.theme.Maroon

private val CorrectColor = Color(0xFF2E7D32)
private val CorrectBg: Color
    @Composable @ReadOnlyComposable get() =
        if (LocalAppColors.current.isDark) Color(0xFF1E3A24) else Color(0xFFDDEFD9)
private val WrongColor = Color(0xFFB3261E)
private val WrongBg: Color
    @Composable @ReadOnlyComposable get() =
        if (LocalAppColors.current.isDark) Color(0xFF45201F) else Color(0xFFF6D9D9)
private val TrackColor: Color
    @Composable @ReadOnlyComposable get() =
        if (LocalAppColors.current.isDark) Color(0xFF4A3F3A) else Color(0xFFE3D9CF)

private enum class ChoiceState { Neutral, Selected, Correct, Wrong }

@Composable
fun QuizScreen(
    noteTitle: String,
    questions: List<Question>,
    onExit: () -> Unit,
    onFinished: (score: Int, total: Int) -> Unit = { _, _ -> }
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        var index by remember { mutableIntStateOf(0) }
        var score by remember { mutableIntStateOf(0) }
        var round by remember { mutableIntStateOf(0) }
        var recordedRound by remember { mutableIntStateOf(-1) }

        BackHandler { onExit() }

        // تسجيل النتيجة مرة واحدة لكل جولة عند الانتهاء
        LaunchedEffect(index, round) {
            if (questions.isNotEmpty() && index >= questions.size && recordedRound != round) {
                onFinished(score, questions.size)
                recordedRound = round
            }
        }

        Scaffold(containerColor = Cream) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                QuizHeader(noteTitle, onExit)
                Spacer(Modifier.height(16.dp))

                if (index >= questions.size) {
                    ResultCard(
                        score = score,
                        total = questions.size,
                        onRetry = { index = 0; score = 0; round++ },
                        onExit = onExit
                    )
                } else {
                    LinearProgressIndicator(
                        progress = { index / questions.size.toFloat() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = Maroon,
                        trackColor = TrackColor
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "السؤال ${index + 1} من ${questions.size}",
                        fontSize = 14.sp,
                        color = Ink.copy(alpha = 0.7f)
                    )
                    Spacer(Modifier.height(12.dp))

                    // key يعيد تهيئة حالة السؤال عند الانتقال أو إعادة الاختبار
                    key(round, index) {
                        QuestionView(
                            question = questions[index],
                            isLast = index == questions.size - 1
                        ) { correct ->
                            if (correct) score++
                            index++
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun QuizHeader(noteTitle: String, onExit: () -> Unit) {
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Surface(
            onClick = onExit,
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
            Text("اختبرني", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
            Text(
                noteTitle,
                fontSize = 14.sp,
                color = Maroon,
                maxLines = 1,
                modifier = Modifier.widthIn(max = 200.dp)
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
private fun QuestionView(question: Question, isLast: Boolean, onNext: (Boolean) -> Unit) {
    Column {
        Text(
            question.type.label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Maroon
        )
        Spacer(Modifier.height(6.dp))
        when (question.type) {
            QuestionType.MultipleChoice -> MultipleChoiceQuestion(question, isLast, onNext)
            QuestionType.TrueFalse -> TrueFalseQuestion(question, isLast, onNext)
            QuestionType.FillBlank -> FillBlankQuestion(question, isLast, onNext)
            QuestionType.ShortAnswer -> SelfGradedQuestion(
                question = question,
                isLast = isLast,
                onNext = onNext,
                canType = true
            ) { AnswerBox("الإجابة", question.answer) }
            QuestionType.Essay -> SelfGradedQuestion(
                question = question,
                isLast = isLast,
                onNext = onNext,
                canType = true
            ) { AnswerBox("الإجابة النموذجية", question.answer) }
            QuestionType.Matching -> MatchingQuestion(question, isLast, onNext)
            QuestionType.Comparison -> SelfGradedQuestion(
                question = question,
                isLast = isLast,
                onNext = onNext,
                canType = false,
                extraPrompt = {
                    Text(
                        "جوانب المقارنة: " + question.rows.joinToString("، ") { it.aspect },
                        fontSize = 15.sp,
                        color = Ink.copy(alpha = 0.8f)
                    )
                }
            ) { ComparisonTable(question) }
        }
    }
}

// ---------- أنواع الأسئلة ----------

@Composable
private fun MultipleChoiceQuestion(q: Question, isLast: Boolean, onNext: (Boolean) -> Unit) {
    var picked by remember { mutableStateOf<Int?>(null) }

    QuestionText(q.text)
    Spacer(Modifier.height(12.dp))
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        q.options.forEachIndexed { i, option ->
            val state = when {
                picked == null -> ChoiceState.Neutral
                i == q.correctIndex -> ChoiceState.Correct
                i == picked -> ChoiceState.Wrong
                else -> ChoiceState.Neutral
            }
            ChoiceCard(option, state, onClick = if (picked == null) ({ picked = i }) else null)
        }
    }
    if (picked != null) {
        Spacer(Modifier.height(16.dp))
        NextButton(isLast) { onNext(picked == q.correctIndex) }
    }
}

@Composable
private fun TrueFalseQuestion(q: Question, isLast: Boolean, onNext: (Boolean) -> Unit) {
    var picked by remember { mutableStateOf<Boolean?>(null) }

    QuestionText(q.text)
    Spacer(Modifier.height(12.dp))
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf("صح" to true, "خطأ" to false).forEach { (label, value) ->
            val state = when {
                picked == null -> ChoiceState.Neutral
                value == q.isTrue -> ChoiceState.Correct
                value == picked -> ChoiceState.Wrong
                else -> ChoiceState.Neutral
            }
            ChoiceCard(label, state, onClick = if (picked == null) ({ picked = value }) else null)
        }
    }
    if (picked != null) {
        Spacer(Modifier.height(16.dp))
        NextButton(isLast) { onNext(picked == q.isTrue) }
    }
}

@Composable
private fun FillBlankQuestion(q: Question, isLast: Boolean, onNext: (Boolean) -> Unit) {
    var input by remember { mutableStateOf("") }
    var checked by remember { mutableStateOf(false) }
    val correct = normalize(input) == normalize(q.answer)

    QuestionText(q.text)
    Spacer(Modifier.height(12.dp))
    OutlinedTextField(
        value = input,
        onValueChange = { input = it },
        enabled = !checked,
        singleLine = true,
        label = { Text("إجابتك") },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = quizFieldColors()
    )
    Spacer(Modifier.height(12.dp))
    if (!checked) {
        PrimaryButton("تحقق", enabled = input.isNotBlank()) { checked = true }
    } else {
        Banner(
            correct = correct,
            text = if (correct) "إجابة صحيحة" else "الإجابة الصحيحة: ${q.answer}"
        )
        Spacer(Modifier.height(16.dp))
        NextButton(isLast) { onNext(correct) }
    }
}

/** للأسئلة التي لا يمكن تصحيحها آليًا: يرى الطالب الإجابة ثم يقيّم نفسه. */
@Composable
private fun SelfGradedQuestion(
    question: Question,
    isLast: Boolean,
    onNext: (Boolean) -> Unit,
    canType: Boolean,
    extraPrompt: @Composable () -> Unit = {},
    reveal: @Composable () -> Unit
) {
    var typed by remember { mutableStateOf("") }
    var revealed by remember { mutableStateOf(false) }

    QuestionText(question.text)
    Spacer(Modifier.height(8.dp))
    extraPrompt()
    Spacer(Modifier.height(12.dp))

    if (canType) {
        OutlinedTextField(
            value = typed,
            onValueChange = { typed = it },
            enabled = !revealed,
            minLines = 3,
            label = { Text("اكتب إجابتك (اختياري)") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = quizFieldColors()
        )
        Spacer(Modifier.height(12.dp))
    }

    if (!revealed) {
        PrimaryButton("إظهار الإجابة") { revealed = true }
    } else {
        reveal()
        Spacer(Modifier.height(16.dp))
        Text("هل كانت إجابتك صحيحة؟", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = { onNext(true) },
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CorrectColor),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) { Text(if (isLast) "نعم، وإنهاء" else "نعم") }
            OutlinedButton(
                onClick = { onNext(false) },
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.5.dp, WrongColor),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) { Text(if (isLast) "لا، وإنهاء" else "لا، سأراجعها", color = WrongColor) }
        }
    }
}

@Composable
private fun MatchingQuestion(q: Question, isLast: Boolean, onNext: (Boolean) -> Unit) {
    val n = q.pairs.size
    // الترتيب المخلوط للعمود الثاني: رقم الموضع -> رقم الزوج الأصلي
    val rightOrder = remember { (0 until n).shuffled() }
    var selectedLeft by remember { mutableStateOf<Int?>(null) }
    val matches = remember { mutableStateMapOf<Int, Int>() } // رقم العنصر -> موضع المقابل
    var checked by remember { mutableStateOf(false) }
    val allCorrect = matches.size == n && (0 until n).all { i -> matches[i]?.let { rightOrder[it] } == i }

    QuestionText(q.text)
    Spacer(Modifier.height(6.dp))
    Text(
        "اختر عنصرًا من العمود الأول ثم ما يقابله من العمود الثاني. يمكنك الضغط على عنصر موصول لتغيير توصيله.",
        fontSize = 13.sp,
        color = Ink.copy(alpha = 0.7f)
    )
    Spacer(Modifier.height(12.dp))

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            q.pairs.forEachIndexed { i, pair ->
                val position = matches[i]
                val state = when {
                    checked && position != null ->
                        if (rightOrder[position] == i) ChoiceState.Correct else ChoiceState.Wrong
                    selectedLeft == i -> ChoiceState.Selected
                    else -> ChoiceState.Neutral
                }
                MatchItem(
                    text = pair.left,
                    badge = if (position != null) i + 1 else null,
                    state = state,
                    enabled = !checked
                ) {
                    matches.remove(i)
                    selectedLeft = i
                }
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (p in 0 until n) {
                val owner = matches.entries.firstOrNull { it.value == p }?.key
                val state = when {
                    checked && owner != null ->
                        if (rightOrder[p] == owner) ChoiceState.Correct else ChoiceState.Wrong
                    else -> ChoiceState.Neutral
                }
                MatchItem(
                    text = q.pairs[rightOrder[p]].right,
                    badge = owner?.let { it + 1 },
                    state = state,
                    enabled = !checked
                ) {
                    val left = selectedLeft
                    if (left != null) {
                        matches.filterValues { it == p }.keys.toList().forEach { matches.remove(it) }
                        matches[left] = p
                        selectedLeft = null
                    }
                }
            }
        }
    }

    Spacer(Modifier.height(16.dp))
    if (!checked) {
        PrimaryButton("تحقق", enabled = matches.size == n) { checked = true }
    } else {
        Banner(
            correct = allCorrect,
            text = if (allCorrect) "كل التوصيلات صحيحة" else "بعض التوصيلات خاطئة"
        )
        if (!allCorrect) {
            Spacer(Modifier.height(8.dp))
            AnswerBox(
                "التوصيل الصحيح",
                q.pairs.joinToString("\n") { "${it.left}  ↔  ${it.right}" }
            )
        }
        Spacer(Modifier.height(16.dp))
        NextButton(isLast) { onNext(allCorrect) }
    }
}

// ---------- مكوّنات مشتركة ----------

@Composable
private fun QuestionText(text: String) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CardCream,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text,
            modifier = Modifier.padding(16.dp),
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = Ink,
            lineHeight = 28.sp
        )
    }
}

@Composable
private fun ChoiceCard(text: String, state: ChoiceState, onClick: (() -> Unit)?) {
    val (background, borderColor) = when (state) {
        ChoiceState.Neutral -> CardCream to Ink.copy(alpha = 0.15f)
        ChoiceState.Selected -> CardCream to Maroon
        ChoiceState.Correct -> CorrectBg to CorrectColor
        ChoiceState.Wrong -> WrongBg to WrongColor
    }
    Surface(
        onClick = { onClick?.invoke() },
        enabled = onClick != null,
        shape = RoundedCornerShape(16.dp),
        color = background,
        border = BorderStroke(if (state == ChoiceState.Selected) 2.dp else 1.dp, borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text, modifier = Modifier.weight(1f), fontSize = 17.sp, color = Ink)
            when (state) {
                ChoiceState.Correct -> Icon(Icons.Default.CheckCircle, contentDescription = "صحيح", tint = CorrectColor)
                ChoiceState.Wrong -> Icon(Icons.Default.Cancel, contentDescription = "خطأ", tint = WrongColor)
                else -> {}
            }
        }
    }
}

@Composable
private fun MatchItem(text: String, badge: Int?, state: ChoiceState, enabled: Boolean, onClick: () -> Unit) {
    val (background, borderColor) = when (state) {
        ChoiceState.Neutral -> CardCream to Ink.copy(alpha = 0.15f)
        ChoiceState.Selected -> CardCream to Maroon
        ChoiceState.Correct -> CorrectBg to CorrectColor
        ChoiceState.Wrong -> WrongBg to WrongColor
    }
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        color = background,
        border = BorderStroke(if (state == ChoiceState.Selected) 2.dp else 1.dp, borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text, modifier = Modifier.weight(1f), fontSize = 15.sp, color = Ink)
            if (badge != null) {
                Spacer(Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .background(Maroon, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(badge.toString(), fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun AnswerBox(label: String, answer: String) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardCream,
        border = BorderStroke(1.dp, Maroon.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(label, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Maroon)
            Spacer(Modifier.height(4.dp))
            Text(
                answer.ifBlank { "لا توجد إجابة مكتوبة لهذا السؤال." },
                fontSize = 16.sp,
                color = Ink,
                lineHeight = 24.sp
            )
        }
    }
}

@Composable
private fun ComparisonTable(q: Question) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardCream,
        border = BorderStroke(1.dp, Maroon.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.weight(1f))
                Text(q.firstName, Modifier.weight(1f), fontWeight = FontWeight.Bold, color = Maroon, textAlign = TextAlign.Center)
                Text(q.secondName, Modifier.weight(1f), fontWeight = FontWeight.Bold, color = Maroon, textAlign = TextAlign.Center)
            }
            HorizontalDivider(Modifier.padding(vertical = 6.dp), color = Maroon.copy(alpha = 0.3f))
            q.rows.forEach { row ->
                Row(Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(row.aspect, Modifier.weight(1f), fontWeight = FontWeight.Bold, color = Ink, fontSize = 14.sp)
                    Text(row.first.ifBlank { "—" }, Modifier.weight(1f), color = Ink, fontSize = 14.sp, textAlign = TextAlign.Center)
                    Text(row.second.ifBlank { "—" }, Modifier.weight(1f), color = Ink, fontSize = 14.sp, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

@Composable
private fun Banner(correct: Boolean, text: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (correct) CorrectBg else WrongBg,
        border = BorderStroke(1.dp, if (correct) CorrectColor else WrongColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                if (correct) Icons.Default.CheckCircle else Icons.Default.Cancel,
                contentDescription = null,
                tint = if (correct) CorrectColor else WrongColor
            )
            Spacer(Modifier.width(10.dp))
            Text(text, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Ink)
        }
    }
}

@Composable
private fun PrimaryButton(label: String, enabled: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(28.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Maroon, contentColor = Color.White),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
    ) { Text(label, fontSize = 17.sp, fontWeight = FontWeight.Bold) }
}

@Composable
private fun NextButton(isLast: Boolean, onClick: () -> Unit) {
    PrimaryButton(if (isLast) "عرض النتيجة" else "السؤال التالي", onClick = onClick)
}

@Composable
private fun quizFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Maroon,
    focusedLabelColor = Maroon,
    cursorColor = Maroon,
    focusedContainerColor = CardCream,
    unfocusedContainerColor = CardCream
)

@Composable
private fun ResultCard(score: Int, total: Int, onRetry: () -> Unit, onExit: () -> Unit) {
    val percent = if (total == 0) 0 else score * 100 / total
    val message = when {
        percent >= 80 -> "ممتاز! أنت متمكّن من هذه المذكرة."
        percent >= 50 -> "جيد. راجع الأسئلة التي أخطأت فيها وأعد المحاولة."
        else -> "تحتاج إلى مزيد من المراجعة. أعد قراءة المذكرة ثم جرّب مرة أخرى."
    }
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = CardCream,
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("نتيجتك", fontSize = 18.sp, color = Ink.copy(alpha = 0.7f))
            Spacer(Modifier.height(8.dp))
            Text("$score / $total", fontSize = 48.sp, fontWeight = FontWeight.ExtraBold, color = Maroon)
            Text("$percent%", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
            Spacer(Modifier.height(12.dp))
            Text(message, fontSize = 16.sp, color = Ink, textAlign = TextAlign.Center, lineHeight = 24.sp)
            Spacer(Modifier.height(20.dp))
            PrimaryButton("إعادة الاختبار", onClick = onRetry)
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onExit,
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.5.dp, Maroon),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) { Text("العودة إلى مذكراتي", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Maroon) }
        }
    }
}

/** توحيد النص قبل المقارنة: يتجاهل التشكيل والمسافات الزائدة واختلاف الهمزات */
private fun normalize(s: String): String =
    s.trim().lowercase()
        .replace(Regex("[\\u064B-\\u065F\\u0670\\u0640]"), "")
        .replace('أ', 'ا').replace('إ', 'ا').replace('آ', 'ا')
        .replace('ى', 'ي').replace('ة', 'ه')
        .replace(Regex("\\s+"), " ")
