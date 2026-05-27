package com.example.data

import kotlinx.coroutines.flow.Flow

class PortfolioRepository(
    private val contactMessageDao: ContactMessageDao,
    private val portfolioProjectDao: PortfolioProjectDao
) {
    val allMessages: Flow<List<ContactMessage>> = contactMessageDao.getAllMessages()
    val allProjects: Flow<List<PortfolioProject>> = portfolioProjectDao.getAllProjects()

    // Message Operations
    suspend fun insertMessage(message: ContactMessage): Long {
        return contactMessageDao.insertMessage(message)
    }

    suspend fun updateMessage(message: ContactMessage) {
        contactMessageDao.updateMessage(message)
    }

    suspend fun deleteMessageById(id: Long) {
        contactMessageDao.deleteMessageById(id)
    }

    suspend fun updateMessageReadStatus(id: Long, isRead: Boolean) {
        contactMessageDao.updateReadStatus(id, isRead)
    }

    suspend fun updateMessageStatus(id: Long, status: String) {
        contactMessageDao.updateMessageStatus(id, status)
    }

    suspend fun clearAllMessages() {
        contactMessageDao.deleteAllMessages()
    }

    // Project Operations
    suspend fun insertProject(project: PortfolioProject): Long {
        return portfolioProjectDao.insertProject(project)
    }

    suspend fun deleteProject(project: PortfolioProject) {
        portfolioProjectDao.deleteProject(project)
    }

    suspend fun deleteProjectById(id: Long) {
        portfolioProjectDao.deleteProjectById(id)
    }
}
