package com.example.githubclient.data.repository

import com.example.githubclient.data.GitHubService
import com.example.githubclient.data.model.CreateIssueRequest
import com.example.githubclient.data.model.GitHubUser
import com.example.githubclient.data.model.IssueResponse
import com.example.githubclient.data.model.RepositoryItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class UserReposRepository {
    suspend fun getUser(): GitHubUser {
        return withContext(Dispatchers.IO) {
            GitHubService.api.getAuthenticatedUser()
        }
    }

    suspend fun getUserRepositories(): List<RepositoryItem> {
        return withContext(Dispatchers.IO) {
            GitHubService.api.getUserRepositories()
        }
    }

    suspend fun createIssue(
        owner: String,
        repo: String,
        title: String,
        body: String?
    ): IssueResponse {
        return withContext(Dispatchers.IO) {
            GitHubService.api.createIssue(
                owner = owner,
                repo = repo,
                body = CreateIssueRequest(title = title, body = body)
            )
        }
    }
}
