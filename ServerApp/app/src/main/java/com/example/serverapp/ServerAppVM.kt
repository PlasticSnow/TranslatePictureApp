package com.example.serverapp

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable

class ServerAppVM : ViewModel() {

    var username by mutableStateOf("")
    var password by mutableStateOf("")

    var showSignup by mutableStateOf(false)

    private val _selectedFile = MutableStateFlow<String?>(null)
    val selectedFile: StateFlow<String?> = _selectedFile.asStateFlow()

    fun selectFile(fileName: String) {
        _selectedFile.value = fileName
    }

}


// Data Classes

// Login Request
@Serializable
data class LoginRequest(val username: String, val password: String)

// Auth Response
@Serializable
data class AuthResponse(val token: String)

@Serializable
data class UserImage(val name: String, val url: String)

@Serializable
data class ImagesResponse(val images: List<String>)

@Serializable
data class MessageResponse(val message: String)


@Serializable
data class TranslationResult(
    val jaTranslation: String,
    val enTranslation: String
)


