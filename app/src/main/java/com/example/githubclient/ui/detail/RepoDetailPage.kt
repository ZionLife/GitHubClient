package com.example.githubclient.ui.detail

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.githubclient.data.model.RepositoryDetail

@Composable
fun RepoDetailPage(
    onBack: () -> Unit,
    viewModel: RepoDetailViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "返回",
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.clickable(onClick = onBack)
        )
        Spacer(modifier = Modifier.height(12.dp))
        when (val state = uiState) {
            is RepoDetailState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is RepoDetailState.Success -> {
                RepoDetailContent(repo = state.repo)
            }
            is RepoDetailState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Error: ${state.message}",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun RepoDetailContent(repo: RepositoryDetail) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = repo.fullName,
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = repo.description ?: "No description",
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(12.dp))
        DetailRow(title = "Owner", content = repo.owner.login)
        DetailRow(title = "Stars", content = repo.stargazersCount.toString())
        DetailRow(title = "Forks", content = repo.forksCount.toString())
        DetailRow(title = "Open issues", content = repo.openIssuesCount.toString())
        DetailRow(title = "Language", content = repo.language ?: "Unknown")
    }
}

@Composable
private fun DetailRow(
    title: String,
    content: String
) {
    Row(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(
            text = "$title: ",
            style = MaterialTheme.typography.labelMedium
        )
        Text(
            text = content,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
