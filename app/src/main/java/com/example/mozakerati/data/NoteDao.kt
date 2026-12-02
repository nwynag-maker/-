package com.example.mozakerati.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {
    /** القائمة المعروضة: بدون المحذوفة حذفًا مؤجَّلًا */
    @Query("SELECT * FROM notes WHERE deleted = 0 ORDER BY pinned DESC, createdAt DESC")
    fun observeAll(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE deleted = 0 ORDER BY pinned DESC, createdAt DESC")
    suspend fun getAll(): List<NoteEntity>

    /** كل الصفوف بما فيها المحذوفة (للمزامنة فقط) */
    @Query("SELECT * FROM notes")
    suspend fun getEverything(): List<NoteEntity>

    @Query("SELECT * FROM notes WHERE dirty = 1")
    suspend fun getDirty(): List<NoteEntity>

    @Query("SELECT * FROM notes WHERE id = :id")
    suspend fun get(id: Long): NoteEntity?

    @Insert
    suspend fun insert(note: NoteEntity): Long

    @Update
    suspend fun update(note: NoteEntity)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun hardDelete(id: Long)

    @Query("UPDATE notes SET deleted = 1, dirty = 1, updatedAt = :now WHERE id = :id")
    suspend fun markDeleted(id: Long, now: Long)

    /** لا تُعلَّم نظيفة إلا إذا لم تتغير أثناء الرفع */
    @Query("UPDATE notes SET dirty = 0, everSynced = 1 WHERE id = :id AND updatedAt = :stamp")
    suspend fun markClean(id: Long, stamp: Long)

    @Query("UPDATE notes SET cloudId = :cloudId WHERE id = :id")
    suspend fun setCloudId(id: Long, cloudId: String)

    @Query("DELETE FROM notes WHERE deleted = 1")
    suspend fun deleteTombstones()

    @Query("UPDATE notes SET everSynced = 0, dirty = 1")
    suspend fun markAllNew()
}
