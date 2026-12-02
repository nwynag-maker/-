package com.example.mozakerati.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val summary: String,
    val body: String,
    val category: String,
    val pinned: Boolean,
    val tag: String,
    val pages: Int,
    val createdAt: Long,
    val questionsJson: String,
    /** معرّف المستند في Firestore، يُنشأ محليًا عند إنشاء المذكرة */
    val cloudId: String = "",
    /** آخر وقت تعديل محلي (يُستخدم لحسم التعارض: الأحدث يفوز) */
    val updatedAt: Long = 0L,
    /** حذف مؤجَّل: تختفي من القائمة وتُحذف من السحابة عند المزامنة */
    val deleted: Boolean = false,
    /** فيها تغيير لم يُرفع للسحابة بعد */
    val dirty: Boolean = true,
    /** سبق رفعها للسحابة مرة على الأقل */
    val everSynced: Boolean = false
)
