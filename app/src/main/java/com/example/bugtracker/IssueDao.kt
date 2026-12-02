package com.example.bugtracker

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface IssueDao {
    @Query("SELECT * FROM issues WHERE syncState != 'DELETED' ORDER BY createdAt DESC")
    fun getAll(): Flow<List<Issue>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(issue: Issue)

    @Query("UPDATE issues SET syncState = 'DELETED' WHERE id = :id")
    suspend fun markDeleted(id: String)

    @Query("SELECT * FROM issues WHERE syncState != 'SYNCED'")
    suspend fun getUnsynced(): List<Issue>

    @Query("DELETE FROM issues WHERE id = :id")
    suspend fun deleteForever(id: String)
}
