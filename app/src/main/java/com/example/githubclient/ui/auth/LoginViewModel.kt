package com.example.githubclient.ui.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.githubclient.data.repository.LoginRepository
import com.example.githubclient.util.ErrorMapper
import kotlinx.coroutines.launch

sealed class LoginState {
    object Invalid : LoginState()
    object Loading : LoginState()
    object Success : LoginState()
    data class Error(val message: String) : LoginState()
}

class LoginViewModel @JvmOverloads constructor(
    private val loginRepository: LoginRepository = LoginRepository()
) : ViewModel() {

    var tokenInput by mutableStateOf("")
        private set
    var loginState by mutableStateOf<LoginState>(LoginState.Invalid)
        private set

    fun updateTokenInput(value: String) {
        tokenInput = value
    }

    fun login() {
        val token = tokenInput.trim()
        if (token.isEmpty()) {
            loginState = LoginState.Error("Please enter a token")
            return
        }

        viewModelScope.launch {
            try {
                loginState = LoginState.Loading
                loginRepository.login(token)
                loginState = LoginState.Success
            } catch (e: Exception) {
                loginRepository.logout()
                loginState = LoginState.Error(ErrorMapper.toMessage(e))
            }
        }
    }
}
