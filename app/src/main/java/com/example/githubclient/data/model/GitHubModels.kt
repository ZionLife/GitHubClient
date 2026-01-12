package com.example.githubclient.data.model

import com.google.gson.annotations.SerializedName

data class SearchResponse(
    @SerializedName("total_count") val totalCount: Int,
    @SerializedName("items") val items: List<RepositoryItem>
)

data class RepositoryItem(
    @SerializedName("id") val id: Long,
    @SerializedName("name") val name: String,
    @SerializedName("full_name") val fullName: String,
    @SerializedName("description") val description: String?,
    @SerializedName("owner") val owner: Owner,
    @SerializedName("language") val language: String,
    @SerializedName("stargazers_count") val stargazersCount: Int,
)

data class RepositoryDetail(
    @SerializedName("id") val id: Long,
    @SerializedName("name") val name: String,
    @SerializedName("full_name") val fullName: String,
    @SerializedName("description") val description: String?,
    @SerializedName("stargazers_count") val stargazersCount: Int,
    @SerializedName("forks_count") val forksCount: Int,
    @SerializedName("open_issues_count") val openIssuesCount: Int,
    @SerializedName("watchers_count") val watchersCount: Int,
    @SerializedName("language") val language: String?,
    @SerializedName("owner") val owner: Owner
)

data class Owner(
    @SerializedName("login") val login: String
)

data class GitHubUser(
    @SerializedName("login") val login: String,
    @SerializedName("name") val name: String?
)

data class CreateIssueRequest(
    @SerializedName("title") val title: String,
    @SerializedName("body") val body: String?
)

data class IssueResponse(
    @SerializedName("number") val number: Int,
    @SerializedName("title") val title: String,
    @SerializedName("html_url") val htmlUrl: String
)
