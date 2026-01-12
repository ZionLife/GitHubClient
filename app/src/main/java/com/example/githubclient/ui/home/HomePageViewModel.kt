package com.example.githubclient.ui.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.PagingSource
import androidx.paging.PagingState
import androidx.paging.cachedIn
import com.example.githubclient.data.model.RepositoryItem
import com.example.githubclient.data.repository.HomePageRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest


enum class StarSortOrder(val apiValue: String) {
    Asc("asc"),
    Desc("desc")
}

class HomePageViewModel @JvmOverloads constructor(
    private val repo: HomePageRepository = HomePageRepository()
) : ViewModel() {
    private val perPage = 20
    var languageInput by mutableStateOf("Kotlin")
        private set
    var sortOrder by mutableStateOf(StarSortOrder.Desc)
        private set

    private val searchMode = MutableStateFlow<SearchMode>(SearchMode.Popular)

    val repositories: Flow<PagingData<RepositoryItem>> =
        searchMode.flatMapLatest { mode ->
            Pager(
                config = PagingConfig(
                    pageSize = perPage,
                    enablePlaceholders = false
                )
            ) {
                HomePagingSource(
                    repository = repo,
                    mode = mode,
                    perPage = perPage
                )
            }.flow
        }.cachedIn(viewModelScope)

    fun updateLanguageInput(value: String) {
        languageInput = value
    }

    fun updateSortOrder(order: StarSortOrder) {
        sortOrder = order
    }

    fun searchRepositories() {
        val language = languageInput.trim()
        if (language.isEmpty()) {
            return
        }

        searchMode.value = SearchMode.Language(language = language, order = sortOrder)
    }
    
    fun showPopular() {
        searchMode.value = SearchMode.Popular
    }
}

private sealed class SearchMode {
    object Popular : SearchMode()
    data class Language(val language: String, val order: StarSortOrder) : SearchMode()
}

private class HomePagingSource(
    private val repository: HomePageRepository,
    private val mode: SearchMode,
    private val perPage: Int
) : PagingSource<Int, RepositoryItem>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, RepositoryItem> {
        val page = params.key ?: 1
        return try {
            val items = when (mode) {
                SearchMode.Popular -> repository.getPopularRepositories(
                    page = page,
                    perPage = perPage
                )

                is SearchMode.Language -> repository.searchRepositories(
                    language = mode.language,
                    order = mode.order.apiValue,
                    page = page,
                    perPage = perPage
                )
            }
            LoadResult.Page(
                data = items,
                prevKey = if (page == 1) null else page - 1,
                nextKey = if (items.size < perPage) null else page + 1
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, RepositoryItem>): Int? {
        val anchorPosition = state.anchorPosition ?: return null
        val anchorPage = state.closestPageToPosition(anchorPosition) ?: return null
        return anchorPage.prevKey?.plus(1) ?: anchorPage.nextKey?.minus(1)
    }
}
