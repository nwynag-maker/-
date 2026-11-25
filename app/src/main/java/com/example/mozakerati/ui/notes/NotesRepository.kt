package com.example.mozakerati.ui.notes

import android.content.Context
import com.example.mozakerati.data.AppDatabase
import com.example.mozakerati.data.NoteDao
import com.example.mozakerati.data.NoteEntity
import com.example.mozakerati.data.QuestionJson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** المصدر الوحيد للمذكرات: يقرأ ويكتب في قاعدة البيانات (Room). */
class NotesRepository private constructor(private val dao: NoteDao) {

    /** تتحدّث القائمة تلقائيًا عند أي إضافة أو حذف. الترتيب: المثبّتة أولًا ثم الأحدث. */
    val notes: Flow<List<Note>> = dao.observeAll().map { list -> list.map { it.toNote() } }

    suspend fun add(note: Note) {
        dao.insert(note.toEntity())
    }

    suspend fun delete(id: Long) {
        dao.deleteById(id)
    }

    companion object {
        @Volatile
        private var instance: NotesRepository? = null

        fun get(context: Context): NotesRepository =
            instance ?: synchronized(this) {
                instance ?: NotesRepository(AppDatabase.get(context).noteDao()).also { instance = it }
            }
    }
}

private fun NoteEntity.toNote() = Note(
    id = id,
    title = title,
    summary = summary,
    createdAt = createdAt,
    pages = pages,
    category = runCatching { NoteCategory.valueOf(category) }.getOrDefault(NoteCategory.Other),
    pinned = pinned,
    tag = tag,
    body = body,
    questions = QuestionJson.decode(questionsJson)
)

private fun Note.toEntity() = NoteEntity(
    id = id,
    title = title,
    summary = summary,
    body = body,
    category = category.name,
    pinned = pinned,
    tag = tag,
    pages = pages,
    createdAt = createdAt,
    questionsJson = QuestionJson.encode(questions)
)
