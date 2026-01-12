package com.example.githubclient

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.githubclient.data.auth.TokenManager
import com.example.githubclient.ui.auth.LoginPage
import com.example.githubclient.ui.detail.RepoDetailPage
import com.example.githubclient.ui.home.HomePage
import com.example.githubclient.ui.theme.GithubClientTheme
import com.example.githubclient.ui.user.UserReposPage

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        TokenManager.init(applicationContext)
        setContent {
            GithubClientTheme(
                darkTheme = false,
                dynamicColor = false
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    GithubClientApp()
                }
            }
        }
    }
}

@Composable
fun GithubClientApp() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "home") {
        composable("login") {
            LoginPage(
                onLoginSuccess = {
                    navController.navigate("userRepos") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }
        composable("userRepos") {
            UserReposPage(
                onRepositoryClick = { id ->
                    navController.navigate("repo/$id")
                },
                onBack = { navController.popBackStack() },
                onLogout = {
                    TokenManager.clearToken()
                    navController.navigate("home") {
                        popUpTo("userRepos") { inclusive = true }
                    }
                }
            )
        }
        composable("home") {
            HomePage(
                hasToken = TokenManager.hasToken(),
                onMyReposClick = {
                    if (TokenManager.hasToken()) {
                        navController.navigate("userRepos")
                    } else {
                        navController.navigate("login")
                    }
                },
                onRepositoryClick = { id ->
                    navController.navigate("repo/$id")
                }
            )
        }
        composable(
            route = "repo/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) {
            RepoDetailPage(onBack = { navController.popBackStack() })
        }
    }
}
