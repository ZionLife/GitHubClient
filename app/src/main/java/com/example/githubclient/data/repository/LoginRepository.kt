package com.example.githubclient.data.repository

import com.example.githubclient.data.GitHubService
import com.example.githubclient.data.auth.TokenManager
import com.example.githubclient.data.model.GitHubUser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class LoginRepository {
    suspend fun login(token: String): GitHubUser {
        TokenManager.setToken(token)
        return withContext(Dispatchers.IO) {
            GitHubService.api.getAuthenticatedUser()
        }
    }

    fun logout() {
        TokenManager.clearToken()
    }
}
