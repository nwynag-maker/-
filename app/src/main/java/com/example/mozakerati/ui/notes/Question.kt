package com.example.mozakerati.ui.notes

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

enum class QuestionType(val label: String, val icon: ImageVector) {
    MultipleChoice("اختيار من متعدد", Icons.Default.Checklist),
    TrueFalse("صح أو خطأ", Icons.Default.Rule),
    FillBlank("أكمل الفراغ", Icons.Default.Edit),
    ShortAnswer("سؤال وجواب قصير", Icons.Default.QuestionAnswer),
    Essay("سؤال مقالي", Icons.Default.Article),
    Matching("توصيل بين العناصر", Icons.Default.Link),
    Comparison("المقارنة", Icons.Default.CompareArrows)
}

data class MatchPair(val left: String = "", val right: String = "")

data class ComparisonRow(
    val aspect: String = "",
    val first: String = "",
    val second: String = ""
)

/**
 * سؤال واحد. الحقول المستخدمة تختلف حسب النوع:
 * - اختيار من متعدد: options + correctIndex
 * - صح أو خطأ: isTrue
 * - أكمل الفراغ / قصير / مقالي: answer
 * - توصيل: pairs
 * - المقارنة: firstName + secondName + rows
 */
data class Question(
    val type: QuestionType,
    val text: String,
    val options: List<String> = emptyList(),
    val correctIndex: Int = 0,
    val isTrue: Boolean = true,
    val answer: String = "",
    val pairs: List<MatchPair> = emptyList(),
    val firstName: String = "",
    val secondName: String = "",
    val rows: List<ComparisonRow> = emptyList()
)
