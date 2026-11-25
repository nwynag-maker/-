package com.example.mozakerati.data

import com.example.mozakerati.ui.notes.ComparisonRow
import com.example.mozakerati.ui.notes.MatchPair
import com.example.mozakerati.ui.notes.Question
import com.example.mozakerati.ui.notes.QuestionType
import org.json.JSONArray
import org.json.JSONObject

/** تحويل الأسئلة إلى نص JSON لحفظها في عمود واحد (باستخدام org.json المدمجة في أندرويد). */
object QuestionJson {

    fun encode(questions: List<Question>): String {
        val array = JSONArray()
        questions.forEach { q ->
            val pairs = JSONArray()
            q.pairs.forEach { p -> pairs.put(JSONObject().put("left", p.left).put("right", p.right)) }
            val rows = JSONArray()
            q.rows.forEach { r ->
                rows.put(
                    JSONObject()
                        .put("aspect", r.aspect)
                        .put("first", r.first)
                        .put("second", r.second)
                )
            }
            array.put(
                JSONObject()
                    .put("type", q.type.name)
                    .put("text", q.text)
                    .put("options", JSONArray(q.options))
                    .put("correctIndex", q.correctIndex)
                    .put("isTrue", q.isTrue)
                    .put("answer", q.answer)
                    .put("pairs", pairs)
                    .put("firstName", q.firstName)
                    .put("secondName", q.secondName)
                    .put("rows", rows)
            )
        }
        return array.toString()
    }

    fun decode(json: String): List<Question> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(json)
            (0 until array.length()).map { i ->
                val o = array.getJSONObject(i)
                Question(
                    type = QuestionType.valueOf(o.getString("type")),
                    text = o.optString("text"),
                    options = o.optJSONArray("options").strings(),
                    correctIndex = o.optInt("correctIndex"),
                    isTrue = o.optBoolean("isTrue", true),
                    answer = o.optString("answer"),
                    pairs = o.optJSONArray("pairs").objects { MatchPair(it.optString("left"), it.optString("right")) },
                    firstName = o.optString("firstName"),
                    secondName = o.optString("secondName"),
                    rows = o.optJSONArray("rows").objects {
                        ComparisonRow(it.optString("aspect"), it.optString("first"), it.optString("second"))
                    }
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun JSONArray?.strings(): List<String> {
        val array = this ?: return emptyList()
        return (0 until array.length()).map { array.getString(it) }
    }

    private fun <T> JSONArray?.objects(transform: (JSONObject) -> T): List<T> {
        val array = this ?: return emptyList()
        return (0 until array.length()).map { transform(array.getJSONObject(it)) }
    }
}
