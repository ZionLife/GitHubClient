package com.example.githubclient.data.repository

import com.example.githubclient.data.GitHubService
import com.example.githubclient.data.model.RepositoryDetail
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class RepoDetailRepository {
    suspend fun getRepositoryDetail(id: Long): RepositoryDetail {
        return withContext(Dispatchers.IO) {
            GitHubService.api.getRepositoryDetail(id)
        }
    }
}
