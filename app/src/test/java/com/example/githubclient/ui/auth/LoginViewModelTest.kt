package com.example.githubclient.ui.auth

import com.example.githubclient.MainDispatcherRule
import com.example.githubclient.data.model.GitHubUser
import com.example.githubclient.data.repository.LoginRepository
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
class LoginViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun loginWithEmptyTokenSetsError() {
        val repository = mockk<LoginRepository>(relaxed = true)
        val viewModel = LoginViewModel(repository)

        viewModel.login()

        val state = viewModel.loginState
        assertTrue(state is LoginState.Error)
        assertEquals("Please enter a token", (state as LoginState.Error).message)
    }

    @Test
    fun loginSuccessUpdatesState() = runTest(mainDispatcherRule.dispatcher) {
        val repository = mockk<LoginRepository>()
        coEvery { repository.login("token") } returns GitHubUser("user", "name")
        val viewModel = LoginViewModel(repository)
        viewModel.updateTokenInput("token")

        viewModel.login()
        advanceUntilIdle()

        assertTrue(viewModel.loginState is LoginState.Success)
    }
}
