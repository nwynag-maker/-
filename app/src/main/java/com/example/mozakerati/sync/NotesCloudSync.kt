package com.example.mozakerati.sync

import android.content.Context
import com.example.mozakerati.data.AppDatabase
import com.example.mozakerati.data.NoteEntity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import java.util.UUID

/**
 * مزامنة المذكرات مع Firestore تحت: users/{uid}/notes/{cloudId}
 *
 * المبادئ:
 * - قاعدة البيانات المحلية (Room) هي المرجع، والتطبيق لا ينتظر الشبكة أبدًا.
 * - لا نحذف شيئًا محليًا إلا إذا تأكدنا من الخادم مباشرة (Source.SERVER)، فلو لا يوجد اتصال تفشل المزامنة بلا أي تغيير.
 * - لكل مذكرة cloudId ثابت وupdatedAt؛ عند التعارض الأحدث يفوز، والتعديل يغلب الحذف.
 * - الحذف يُسجَّل أولًا كعلامة (deleted) ثم يُرفع، فلا تعود المحذوفات من جهاز آخر.
 * - مهلة 30 ثانية، ولا تعمل مزامنتان معًا.
 */
object NotesCloudSync {

    private const val TIMEOUT_MS = 30_000L
    private val mutex = Mutex()

    /** يرجع عدد المذكرات الظاهرة بعد المزامنة */
    suspend fun syncNow(context: Context): Result<Int> {
        val userId = FirebaseAuth.getInstance().currentUser?.uid
            ?: return Result.failure(IllegalStateException("يجب تسجيل الدخول أولاً"))
        return try {
            mutex.withLock {
                withTimeout(TIMEOUT_MS) {
                    Result.success(doSync(context.applicationContext, userId))
                }
            }
        } catch (e: TimeoutCancellationException) {
            Result.failure(IllegalStateException("انتهت مهلة المزامنة. تأكد من الاتصال بالإنترنت."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun doSync(context: Context, userId: String): Int {
        val dao = AppDatabase.get(context).noteDao()
        val col = FirebaseFirestore.getInstance()
            .collection("users").document(userId).collection("notes")

        // حساب مختلف عن آخر مزامنة: نعتبر كل المذكرات المحلية جديدة حتى لا تُحذف خطأً
        val state = context.getSharedPreferences("sync_state", Context.MODE_PRIVATE)
        if (state.getString("uid", null) != userId) {
            dao.deleteTombstones()
            dao.markAllNew()
            state.edit().putString("uid", userId).apply()
        }

        // 0) كل مذكرة محلية لها cloudId
        for (n in dao.getEverything()) {
            if (n.cloudId.isBlank()) dao.setCloudId(n.id, UUID.randomUUID().toString())
        }

        // 1) نسخة السحابة من الخادم مباشرة. بدون اتصال يحدث خطأ هنا ولا يتغير شيء.
        val remote: Map<String, NoteEntity> = col.get(Source.SERVER).await().documents
            .mapNotNull { doc -> doc.data?.let { mapToEntity(doc.id, it) } }
            .associateBy { it.cloudId }

        // 2) الدمج: الأحدث يفوز لكل مذكرة
        val local = dao.getEverything().associateBy { it.cloudId }
        for (r in remote.values) {
            val l = local[r.cloudId]
            when {
                l == null ->
                    dao.insert(r.copy(id = 0, dirty = false, everSynced = true, deleted = false))
                r.updatedAt > l.updatedAt ->
                    dao.update(r.copy(id = l.id, dirty = false, everSynced = true, deleted = false))
                r.updatedAt < l.updatedAt ->
                    if (!l.dirty) dao.update(l.copy(dirty = true))
                else ->
                    if (l.dirty && !l.deleted) dao.markClean(l.id, l.updatedAt)
            }
        }

        // 3) محلية غير موجودة في السحابة
        for (l in local.values) {
            if (l.cloudId in remote) continue
            when {
                l.deleted -> dao.hardDelete(l.id)                    // حُذفت محليًا ولا نسخة بعيدة: انتهى
                l.everSynced && !l.dirty -> dao.hardDelete(l.id)     // حُذفت من جهاز آخر
                else -> Unit                                         // جديدة أو معدّلة: تُرفع في الخطوة التالية
            }
        }

        // 4) رفع التغييرات المحلية
        for (n in dao.getDirty()) {
            val doc = col.document(n.cloudId)
            if (n.deleted) {
                doc.delete().await()
                dao.hardDelete(n.id)
            } else {
                doc.set(noteToMap(n)).await()
                dao.markClean(n.id, n.updatedAt)
            }
        }

        return dao.getAll().size
    }

    private fun noteToMap(n: NoteEntity): Map<String, Any?> = mapOf(
        "title" to n.title,
        "summary" to n.summary,
        "body" to n.body,
        "category" to n.category,
        "pinned" to n.pinned,
        "tag" to n.tag,
        "pages" to n.pages,
        "createdAt" to n.createdAt,
        "questionsJson" to n.questionsJson,
        "cloudId" to n.cloudId,
        "updatedAt" to n.updatedAt
    )

    private fun mapToEntity(docId: String, data: Map<String, Any?>): NoteEntity {
        fun str(key: String) = data[key]?.toString().orEmpty()
        fun long(key: String) = when (val v = data[key]) {
            is Number -> v.toLong()
            else -> v?.toString()?.toLongOrNull() ?: 0L
        }
        fun int(key: String) = when (val v = data[key]) {
            is Number -> v.toInt()
            else -> v?.toString()?.toIntOrNull() ?: 0
        }
        fun bool(key: String) = when (val v = data[key]) {
            is Boolean -> v
            else -> v?.toString()?.toBooleanStrictOrNull() ?: false
        }
        val created = long("createdAt")
        return NoteEntity(
            id = 0,
            title = str("title"),
            summary = str("summary"),
            body = str("body"),
            category = str("category").ifBlank { "Other" },
            pinned = bool("pinned"),
            tag = str("tag").ifBlank { "عام" },
            pages = int("pages").coerceAtLeast(1),
            createdAt = created,
            questionsJson = str("questionsJson").ifBlank { "[]" },
            cloudId = docId,
            updatedAt = long("updatedAt").let { if (it == 0L) created else it },
            deleted = false,
            dirty = false,
            everSynced = true
        )
    }
}
