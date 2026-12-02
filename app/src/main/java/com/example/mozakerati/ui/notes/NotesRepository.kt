package com.example.mozakerati.ui.notes

import android.content.Context
import com.example.mozakerati.auth.FirebaseAuthBridge
import com.example.mozakerati.data.AppDatabase
import com.example.mozakerati.data.NoteDao
import com.example.mozakerati.data.NoteEntity
import com.example.mozakerati.data.QuestionJson
import com.example.mozakerati.sync.NotesCloudSync
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * المصدر الوحيد للمذكرات. الكتابة والقراءة محليًا فقط (Room)، والمزامنة مع السحابة
 * تجري في الخلفية عند تسجيل الدخول ولا ينتظرها أي زر.
 */
class NotesRepository private constructor(
    private val dao: NoteDao,
    private val appContext: Context
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /** تتحدّث القائمة تلقائيًا. الترتيب: المثبّتة أولًا ثم الأحدث. */
    val notes: Flow<List<Note>> = dao.observeAll().map { list -> list.map { it.toNote() } }

    suspend fun add(note: Note): Long {
        val now = System.currentTimeMillis()
        val id = dao.insert(
            note.toEntity().copy(
                id = 0,
                createdAt = if (note.createdAt == 0L) now else note.createdAt,
                cloudId = UUID.randomUUID().toString(),
                updatedAt = now,
                deleted = false,
                dirty = true,
                everSynced = false
            )
        )
        syncInBackground()
        return id
    }

    suspend fun delete(id: Long) {
        val note = dao.get(id) ?: return
        // إن كانت قد تُرفع (أو قد تكون رُفعت الآن) نحذفها حذفًا مؤجَّلًا ليصل الحذف للسحابة
        if (note.everSynced || FirebaseAuthBridge.isSignedIn) {
            dao.markDeleted(id, System.currentTimeMillis())
        } else {
            dao.hardDelete(id)
        }
        syncInBackground()
    }

    suspend fun getAllOnce(): List<Note> = dao.getAll().map { it.toNote() }

    /** مزامنة بلا انتظار؛ لا تفعل شيئًا إن لم يكن المستخدم مسجّلًا */
    fun syncInBackground() {
        if (!FirebaseAuthBridge.isSignedIn) return
        scope.launch { NotesCloudSync.syncNow(appContext) }
    }

    companion object {
        @Volatile
        private var instance: NotesRepository? = null

        fun get(context: Context): NotesRepository =
            instance ?: synchronized(this) {
                instance ?: NotesRepository(
                    AppDatabase.get(context).noteDao(),
                    context.applicationContext
                ).also { instance = it }
            }
    }
}

fun NoteEntity.toNote() = Note(
    id = id,
    title = title,
    summary = summary,
    createdAt = createdAt,
    pages = pages,
    category = runCatching { NoteCategory.valueOf(category) }.getOrDefault(NoteCategory.Other),
    pinned = pinned,
    tag = tag,
    body = body,
    questions = QuestionJson.decode(questionsJson),
    cloudId = cloudId,
    updatedAt = updatedAt
)

fun Note.toEntity() = NoteEntity(
    id = id,
    title = title,
    summary = summary,
    body = body,
    category = category.name,
    pinned = pinned,
    tag = tag,
    pages = pages,
    createdAt = createdAt,
    questionsJson = QuestionJson.encode(questions),
    cloudId = cloudId,
    updatedAt = updatedAt
)
