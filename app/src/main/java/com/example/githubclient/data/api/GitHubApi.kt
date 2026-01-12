package com.example.githubclient.data.api

import com.example.githubclient.data.model.CreateIssueRequest
import com.example.githubclient.data.model.GitHubUser
import com.example.githubclient.data.model.IssueResponse
import com.example.githubclient.data.model.RepositoryDetail
import com.example.githubclient.data.model.RepositoryItem
import com.example.githubclient.data.model.SearchResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface GitHubApi {
    @GET("search/repositories")
    suspend fun searchRepositories(
        @Query("q") query: String,
        @Query("sort") sort: String,
        @Query("order") order: String,
        @Query("per_page") perPage: Int,
        @Query("page") page: Int
    ): SearchResponse

    @GET("repositories/{id}")
    suspend fun getRepositoryDetail(
        @Path("id") id: Long
    ): RepositoryDetail

    @GET("user")
    suspend fun getAuthenticatedUser(): GitHubUser

    @GET("user/repos")
    suspend fun getUserRepositories(
        @Query("per_page") perPage: Int = 20
    ): List<RepositoryItem>

    @POST("repos/{owner}/{repo}/issues")
    suspend fun createIssue(
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Body body: CreateIssueRequest
    ): IssueResponse
}
