package com.example.githubclient.ui.detail

import androidx.lifecycle.SavedStateHandle
import com.example.githubclient.MainDispatcherRule
import com.example.githubclient.data.model.Owner
import com.example.githubclient.data.model.RepositoryDetail
import com.example.githubclient.data.repository.RepoDetailRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RepoDetailViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun missingIdSetsError() {
        val repository = mockk<RepoDetailRepository>(relaxed = true)
        val viewModel = RepoDetailViewModel(SavedStateHandle(), repository)

        val state = viewModel.uiState.value
        assertTrue(state is RepoDetailState.Error)
    }

    @Test
    fun loadRepoSuccessUpdatesState() = runTest(mainDispatcherRule.dispatcher) {
        val repository = mockk<RepoDetailRepository>()
        val detail = repoDetail("1")
        coEvery { repository.getRepositoryDetail(1L) } returns detail

        val viewModel = RepoDetailViewModel(
            SavedStateHandle(mapOf("id" to 1L)),
            repository
        )
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is RepoDetailState.Success)
        assertEquals(detail, (state as RepoDetailState.Success).repo)
    }

    @Test
    fun loadRepoFailureSetsError() = runTest(mainDispatcherRule.dispatcher) {
        val repository = mockk<RepoDetailRepository>()
        coEvery { repository.getRepositoryDetail(1L) } throws RuntimeException("boom")

        val viewModel = RepoDetailViewModel(
            SavedStateHandle(mapOf("id" to 1L)),
            repository
        )
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is RepoDetailState.Error)
    }

    private fun repoDetail(id: String): RepositoryDetail {
        return RepositoryDetail(
            id = id.toLong(),
            name = "repo$id",
            fullName = "owner/repo$id",
            description = "desc$id",
            stargazersCount = 1,
            forksCount = 1,
            openIssuesCount = 1,
            watchersCount = 1,
            language = "Kotlin",
            owner = Owner(login = "owner")
        )
    }
}
