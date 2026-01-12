package com.example.githubclient.ui.user

import com.example.githubclient.MainDispatcherRule
import com.example.githubclient.data.model.GitHubUser
import com.example.githubclient.data.model.IssueResponse
import com.example.githubclient.data.model.Owner
import com.example.githubclient.data.model.RepositoryItem
import com.example.githubclient.data.repository.UserReposRepository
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
class UserReposViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun loadUserReposSuccess() = runTest(mainDispatcherRule.dispatcher) {
        val repository = mockk<UserReposRepository>()
        val user = GitHubUser(login = "user", name = "name")
        val repos = listOf(repoItem("1"), repoItem("2"))
        coEvery { repository.getUser() } returns user
        coEvery { repository.getUserRepositories() } returns repos

        val viewModel = UserReposViewModel(repository)
        advanceUntilIdle()

        val state = viewModel.uiState
        assertTrue(state is UserReposState.Success)
        assertEquals(user, (state as UserReposState.Success).user)
        assertEquals(repos, state.repos)
    }

    @Test
    fun createIssueWithEmptyTitleSetsError() = runTest(mainDispatcherRule.dispatcher) {
        val repository = mockk<UserReposRepository>()
        val user = GitHubUser(login = "user", name = "name")
        val repos = listOf(repoItem("1"))
        coEvery { repository.getUser() } returns user
        coEvery { repository.getUserRepositories() } returns repos

        val viewModel = UserReposViewModel(repository)
        advanceUntilIdle()

        viewModel.createIssue("owner", "repo", "", null)
        assertTrue(viewModel.createIssueState is CreateIssueState.Error)
    }

    @Test
    fun createIssueSuccessUpdatesState() = runTest(mainDispatcherRule.dispatcher) {
        val repository = mockk<UserReposRepository>()
        val user = GitHubUser(login = "user", name = "name")
        val repos = listOf(repoItem("1"))
        coEvery { repository.getUser() } returns user
        coEvery { repository.getUserRepositories() } returns repos
        coEvery {
            repository.createIssue("owner", "repo", "title", null)
        } returns IssueResponse(number = 1, title = "title", htmlUrl = "url")

        val viewModel = UserReposViewModel(repository)
        advanceUntilIdle()

        viewModel.createIssue("owner", "repo", "title", null)
        advanceUntilIdle()

        assertTrue(viewModel.createIssueState is CreateIssueState.Success)
    }

    private fun repoItem(id: String): RepositoryItem {
        return RepositoryItem(
            id = id.toLong(),
            name = "repo$id",
            fullName = "owner/repo$id",
            description = "desc$id",
            owner = Owner(login = "owner"),
            language = "Kotlin",
            stargazersCount = 1
        )
    }
}
