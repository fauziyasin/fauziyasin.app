package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ContactMessageDao {
    @Query("SELECT * FROM contact_messages ORDER BY timestamp DESC")
    fun getAllMessages(): Flow<List<ContactMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ContactMessage): Long

    @Update
    suspend fun updateMessage(message: ContactMessage)

    @Query("DELETE FROM contact_messages WHERE id = :id")
    suspend fun deleteMessageById(id: Long)

    @Query("UPDATE contact_messages SET isRead = :isRead WHERE id = :id")
    suspend fun updateReadStatus(id: Long, isRead: Boolean)

    @Query("UPDATE contact_messages SET status = :status WHERE id = :id")
    suspend fun updateMessageStatus(id: Long, status: String)

    @Query("DELETE FROM contact_messages")
    suspend fun deleteAllMessages()
}

@Dao
interface PortfolioProjectDao {
    @Query("SELECT * FROM portfolio_projects ORDER BY id DESC")
    fun getAllProjects(): Flow<List<PortfolioProject>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: PortfolioProject): Long

    @Delete
    suspend fun deleteProject(project: PortfolioProject)

    @Query("DELETE FROM portfolio_projects WHERE id = :id")
    suspend fun deleteProjectById(id: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProjects(projects: List<PortfolioProject>)
}
