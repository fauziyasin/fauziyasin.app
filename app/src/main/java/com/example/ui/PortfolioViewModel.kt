package com.example.ui

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class PortfolioViewModel(
    application: Application,
    private val repository: PortfolioRepository
) : AndroidViewModel(application) {

    private val sharedPrefs: SharedPreferences =
        application.getSharedPreferences("fauzi_portfolio_prefs", Context.MODE_PRIVATE)

    // Current screen navigation state: "portfolio", "contact", "admin_gate", "admin_portal"
    private val _currentTab = MutableStateFlow("portfolio")
    val currentTab: StateFlow<String> = _currentTab.asStateFlow()

    // Dynamic Profile Settings (Saved in SharedPreferences for persistence)
    private val _profileName = MutableStateFlow(sharedPrefs.getString("profile_name", "Fauzi Yasin") ?: "Fauzi Yasin")
    val profileName: StateFlow<String> = _profileName.asStateFlow()

    private val _profileBio = MutableStateFlow(sharedPrefs.getString("profile_bio", "Senior Android & Systems Engineer") ?: "Senior Android & Systems Engineer")
    val profileBio: StateFlow<String> = _profileBio.asStateFlow()

    private val _profileSubBio = MutableStateFlow(
        sharedPrefs.getString("profile_sub_bio", "Crafting intuitive, edge-to-edge native applications using Jetpack Compose, Kotlin, and offline-first database sync architectures.") ?: ""
    )
    val profileSubBio: StateFlow<String> = _profileSubBio.asStateFlow()

    private val _profileGithub = MutableStateFlow(sharedPrefs.getString("profile_github", "fauziyasin") ?: "fauziyasin")
    val profileGithub: StateFlow<String> = _profileGithub.asStateFlow()

    private val _profileLinkedin = MutableStateFlow(sharedPrefs.getString("profile_linkedin", "fauzi-yasin") ?: "fauzi-yasin")
    val profileLinkedin: StateFlow<String> = _profileLinkedin.asStateFlow()

    private val _profileLocation = MutableStateFlow(sharedPrefs.getString("profile_location", "Jakarta, Indonesia") ?: "Jakarta, Indonesia")
    val profileLocation: StateFlow<String> = _profileLocation.asStateFlow()

    // Auth Token State
    private val _authorizedToken = MutableStateFlow(sharedPrefs.getString("auth_token", "fauzi-secure-2026") ?: "fauzi-secure-2026")
    val authorizedToken: StateFlow<String> = _authorizedToken.asStateFlow()

    private val _adminTokenInput = MutableStateFlow("")
    val adminTokenInput: StateFlow<String> = _adminTokenInput.asStateFlow()

    private val _isTokenValidated = MutableStateFlow(sharedPrefs.getBoolean("is_admin_logged_in", false))
    val isTokenValidated: StateFlow<Boolean> = _isTokenValidated.asStateFlow()

    private val _tokenErrorMessage = MutableStateFlow<String?>(null)
    val tokenErrorMessage: StateFlow<String?> = _tokenErrorMessage.asStateFlow()

    // Contact Form Inputs
    private val _senderName = MutableStateFlow("")
    val senderName: StateFlow<String> = _senderName.asStateFlow()

    private val _senderEmail = MutableStateFlow("")
    val senderEmail: StateFlow<String> = _senderEmail.asStateFlow()

    private val _subject = MutableStateFlow("")
    val subject: StateFlow<String> = _subject.asStateFlow()

    private val _messageInput = MutableStateFlow("")
    val messageInput: StateFlow<String> = _messageInput.asStateFlow()

    // Message Submission Status
    private val _isMessageSubmitting = MutableStateFlow(false)
    val isMessageSubmitting: StateFlow<Boolean> = _isMessageSubmitting.asStateFlow()

    private val _messageSubmittedSuccessfully = MutableStateFlow(false)
    val messageSubmittedSuccessfully: StateFlow<Boolean> = _messageSubmittedSuccessfully.asStateFlow()

    private val _formErrorMessage = MutableStateFlow<String?>(null)
    val formErrorMessage: StateFlow<String?> = _formErrorMessage.asStateFlow()

    // Database Streams
    val allMessages: StateFlow<List<ContactMessage>> = repository.allItemsStateFlow()
    val allProjects: StateFlow<List<PortfolioProject>> = repository.allProjectsStateFlow()

    // Flow integration helper (converting Flow to StateFlow in ViewModel)
    private fun PortfolioRepository.allItemsStateFlow(): StateFlow<List<ContactMessage>> {
        return allMessages.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    private fun PortfolioRepository.allProjectsStateFlow(): StateFlow<List<PortfolioProject>> {
        return allProjects.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    // Navigation setters
    fun setCurrentTab(tab: String) {
        _currentTab.value = tab
    }

    // Dynamic profile updates
    fun updateProfile(name: String, bio: String, subBio: String, github: String, linkedin: String, location: String) {
        _profileName.value = name
        _profileBio.value = bio
        _profileSubBio.value = subBio
        _profileGithub.value = github
        _profileLinkedin.value = linkedin
        _profileLocation.value = location

        sharedPrefs.edit()
            .putString("profile_name", name)
            .putString("profile_bio", bio)
            .putString("profile_sub_bio", subBio)
            .putString("profile_github", github)
            .putString("profile_linkedin", linkedin)
            .putString("profile_location", location)
            .apply()
    }

    // Update security Access Token
    fun updateAdminAccessToken(newToken: String) {
        if (newToken.isNotBlank()) {
            _authorizedToken.value = newToken
            sharedPrefs.edit().putString("auth_token", newToken).apply()
        }
    }

    // Admin Token Authentication
    fun setAdminTokenInput(input: String) {
        _adminTokenInput.value = input
        _tokenErrorMessage.value = null
    }

    fun submitTokenAuthentication() {
        val input = _adminTokenInput.value.trim()
        val actualToken = _authorizedToken.value.trim()

        if (input == actualToken) {
            _isTokenValidated.value = true
            _tokenErrorMessage.value = null
            _adminTokenInput.value = ""
            _currentTab.value = "admin_portal"
            sharedPrefs.edit().putBoolean("is_admin_logged_in", true).apply()
        } else {
            _isTokenValidated.value = false
            _tokenErrorMessage.value = "Authentication Failed: Token mismatch. Please try again."
        }
    }

    fun logoutAdmin() {
        _isTokenValidated.value = false
        _adminTokenInput.value = ""
        _currentTab.value = "portfolio"
        sharedPrefs.edit().putBoolean("is_admin_logged_in", false).apply()
    }

    // Contact Form Inputs Setters
    fun setSenderName(value: String) { _senderName.value = value }
    fun setSenderEmail(value: String) { _senderEmail.value = value }
    fun setSubject(value: String) { _subject.value = value }
    fun setMessageInput(value: String) { _messageInput.value = value }

    fun submitContactForm() {
        val name = _senderName.value.trim()
        val email = _senderEmail.value.trim()
        val sub = _subject.value.trim()
        val msg = _messageInput.value.trim()

        if (name.isEmpty() || email.isEmpty() || msg.isEmpty()) {
            _formErrorMessage.value = "Please fill in all required fields (Name, Email, Message)"
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _formErrorMessage.value = "Please enter a valid email address"
            return
        }

        _isMessageSubmitting.value = true
        _formErrorMessage.value = null

        viewModelScope.launch {
            try {
                val message = ContactMessage(
                    senderName = name,
                    senderEmail = email,
                    subject = if (sub.isEmpty()) "Inquiry from Portfolio App" else sub,
                    message = msg
                )
                repository.insertMessage(message)
                _messageSubmittedSuccessfully.value = true
                clearContactForm()
            } catch (e: Exception) {
                _formErrorMessage.value = "Database Error: Could not log message."
            } finally {
                _isMessageSubmitting.value = false
            }
        }
    }

    fun resetFormSuccess() {
        _messageSubmittedSuccessfully.value = false
    }

    private fun clearContactForm() {
        _senderName.value = ""
        _senderEmail.value = ""
        _subject.value = ""
        _messageInput.value = ""
    }

    // Admin message management functions (SECURED BY TOKEN CHECK)
    fun toggleMessageRead(message: ContactMessage) {
        if (!_isTokenValidated.value) return
        viewModelScope.launch {
            repository.updateMessageReadStatus(message.id, !message.isRead)
        }
    }

    fun updateMessageStatus(messageId: Long, newStatus: String) {
        if (!_isTokenValidated.value) return
        viewModelScope.launch {
            repository.updateMessageStatus(messageId, newStatus)
        }
    }

    fun deleteMessage(id: Long) {
        if (!_isTokenValidated.value) return
        viewModelScope.launch {
            repository.deleteMessageById(id)
        }
    }

    fun clearAllSubmissions() {
        if (!_isTokenValidated.value) return
        viewModelScope.launch {
            repository.clearAllMessages()
        }
    }

    // Admin projects management functions
    fun addNewProject(title: String, description: String, tags: String, url: String, category: String) {
        if (!_isTokenValidated.value) return
        viewModelScope.launch {
            val proj = PortfolioProject(
                title = title.trim(),
                description = description.trim(),
                tags = tags.trim(),
                projectUrl = url.trim(),
                dateString = "Set Live",
                category = category
            )
            repository.insertProject(proj)
        }
    }

    fun deleteProject(project: PortfolioProject) {
        if (!_isTokenValidated.value) return
        viewModelScope.launch {
            repository.deleteProject(project)
        }
    }
}

// Factory Provider for modern MVVM setup
class PortfolioViewModelFactory(
    private val application: Application,
    private val repository: PortfolioRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PortfolioViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PortfolioViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
