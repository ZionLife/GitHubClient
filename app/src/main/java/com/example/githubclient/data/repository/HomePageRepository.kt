package com.example.githubclient.data.repository

import com.example.githubclient.data.GitHubService
import com.example.githubclient.data.model.RepositoryItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class HomePageRepository {

    suspend fun getPopularRepositories(
        page: Int = 1,
        perPage: Int = 20
    ): List<RepositoryItem> {
        return withContext(Dispatchers.IO) {
            GitHubService.api.searchRepositories(
                query = "stars:>10000",
                sort = "stars",
                order = "desc",
                perPage = perPage,
                page = page
            ).items
        }
    }

    suspend fun searchRepositories(
        language: String,
        order: String,
        page: Int = 1,
        perPage: Int = 20
    ): List<RepositoryItem> {
        val query = "language:$language"
        return withContext(Dispatchers.IO) {
            GitHubService.api.searchRepositories(
                query = query,
                sort = "stars",
                order = order,
                perPage = perPage,
                page = page
            ).items
        }
    }
}
