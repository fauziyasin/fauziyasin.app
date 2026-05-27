package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "contact_messages")
data class ContactMessage(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val senderName: String,
    val senderEmail: String,
    val subject: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val status: String = "Pending" // Pending, Reviewed, Replied, Archived
)

@Entity(tableName = "portfolio_projects")
data class PortfolioProject(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val description: String,
    val tags: String, // Comma separated tags e.g. "Kotlin, Compose, Room"
    val projectUrl: String = "",
    val stars: Int = 0,
    val dateString: String,
    val category: String = "Mobile" // Mobile, Web, AI, Open Source
)
