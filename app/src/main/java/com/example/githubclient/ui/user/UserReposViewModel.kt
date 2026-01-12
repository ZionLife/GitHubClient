package com.example.githubclient.ui.user

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.githubclient.data.model.GitHubUser
import com.example.githubclient.data.model.RepositoryItem
import com.example.githubclient.data.repository.UserReposRepository
import com.example.githubclient.util.ErrorMapper
import kotlinx.coroutines.launch

sealed class UserReposState {
    object Loading : UserReposState()
    data class Success(val user: GitHubUser, val repos: List<RepositoryItem>) : UserReposState()
    data class Error(val message: String) : UserReposState()
}

sealed class CreateIssueState {
    object Idle : CreateIssueState()
    object Loading : CreateIssueState()
    data class Success(val issueNumber: Int) : CreateIssueState()
    data class Error(val message: String) : CreateIssueState()
}

class UserReposViewModel @JvmOverloads constructor(
    private val repository: UserReposRepository = UserReposRepository()
) : ViewModel() {

    var uiState by mutableStateOf<UserReposState>(UserReposState.Loading)
        private set
    var createIssueState by mutableStateOf<CreateIssueState>(CreateIssueState.Idle)
        private set

    init {
        loadUserRepos()
    }

    fun loadUserRepos() {
        viewModelScope.launch {
            try {
                uiState = UserReposState.Loading
                val user = repository.getUser()
                val repos = repository.getUserRepositories()
                uiState = UserReposState.Success(user, repos)
            } catch (e: Exception) {
                uiState = UserReposState.Error(ErrorMapper.toMessage(e))
            }
        }
    }

    fun resetCreateIssueState() {
        createIssueState = CreateIssueState.Idle
    }

    fun createIssue(owner: String, repo: String, title: String, body: String?) {
        if (title.isBlank()) {
            createIssueState = CreateIssueState.Error("Title can't be empty")
            return
        }

        viewModelScope.launch {
            try {
                createIssueState = CreateIssueState.Loading
                val issue = repository.createIssue(owner, repo, title, body)
                createIssueState = CreateIssueState.Success(issue.number)
            } catch (e: Exception) {
                createIssueState = CreateIssueState.Error(ErrorMapper.toMessage(e))
            }
        }
    }
}
