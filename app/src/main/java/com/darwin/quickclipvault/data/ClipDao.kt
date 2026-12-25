package com.darwin.quickclipvault.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ClipDao {
    @Query("SELECT * FROM clips ORDER BY updatedAt DESC, id DESC")
    fun observeAllClips(): Flow<List<ClipEntity>>

    @Query(
        """
        SELECT * FROM clips
        WHERE (:tag IS NULL OR tag = :tag)
          AND (:query = '' OR content LIKE '%' || :query || '%' OR tag LIKE '%' || :query || '%')
        ORDER BY updatedAt DESC, id DESC
        """
    )
    fun observeFilteredClips(query: String, tag: String?): Flow<List<ClipEntity>>

    @Query("SELECT * FROM clips WHERE id = :id LIMIT 1")
    fun observeClipById(id: Long): Flow<ClipEntity?>

    @Query("SELECT COUNT(*) FROM clips")
    fun observeTotalCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClip(clip: ClipEntity): Long

    @Update
    suspend fun updateClip(clip: ClipEntity)

    @Delete
    suspend fun deleteClip(clip: ClipEntity)
}
