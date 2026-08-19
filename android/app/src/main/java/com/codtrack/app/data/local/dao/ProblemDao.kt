package com.codtrack.app.data.local.dao

import androidx.room.*
import com.codtrack.app.data.local.entity.ProblemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProblemDao {

    @Query("SELECT * FROM problems_cache ORDER BY topic ASC, id ASC")
    fun getAllProblems(): Flow<List<ProblemEntity>>

    @Query("SELECT * FROM problems_cache WHERE topic = :topic ORDER BY id ASC")
    fun getProblemsByTopic(topic: String): Flow<List<ProblemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(problems: List<ProblemEntity>)

    @Query("UPDATE problems_cache SET solved = :solved WHERE id = :id")
    suspend fun updateSolvedStatus(id: Int, solved: Boolean)

    @Query("UPDATE problems_cache SET bookmarked = :bookmarked WHERE id = :id")
    suspend fun updateBookmarkStatus(id: Int, bookmarked: Boolean)

    @Query("DELETE FROM problems_cache")
    suspend fun clearAll()
}
