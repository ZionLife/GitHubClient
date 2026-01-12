package com.example.githubclient.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.githubclient.data.model.RepositoryDetail
import com.example.githubclient.data.repository.RepoDetailRepository
import com.example.githubclient.util.ErrorMapper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class RepoDetailState {
    object Loading : RepoDetailState()
    data class Success(val repo: RepositoryDetail) : RepoDetailState()
    data class Error(val message: String) : RepoDetailState()
}

class RepoDetailViewModel @JvmOverloads constructor(
    private val savedStateHandle: SavedStateHandle,
    private val repository: RepoDetailRepository = RepoDetailRepository()
) : ViewModel() {
    private val _uiState = MutableStateFlow<RepoDetailState>(RepoDetailState.Loading)
    val uiState = _uiState.asStateFlow()

    init {
        val repoId = savedStateHandle.get<Long>("id")
        if (repoId == null) {
            _uiState.value = RepoDetailState.Error("Missing repository id")
        } else {
            loadRepository(repoId)
        }
    }

    private fun loadRepository(id: Long) {
        viewModelScope.launch {
            try {
                val repo = repository.getRepositoryDetail(id)
                _uiState.value = RepoDetailState.Success(repo)
            } catch (e: Exception) {
                _uiState.value =
                    RepoDetailState.Error(ErrorMapper.toMessage(e))
            }
        }
    }
}
