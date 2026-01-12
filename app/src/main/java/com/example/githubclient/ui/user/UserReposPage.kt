package com.example.githubclient.ui.user

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.githubclient.data.model.RepositoryItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserReposPage(
    onRepositoryClick: (Long) -> Unit,
    onBack: () -> Unit,
    onLogout: () -> Unit,
    viewModel: UserReposViewModel = viewModel()
) {
    val uiState = viewModel.uiState
    val createIssueState = viewModel.createIssueState
    var showIssueDialog by rememberSaveable { mutableStateOf(false) }
    var selectedRepoFullName by rememberSaveable { mutableStateOf("") }
    var selectedRepoOwner by rememberSaveable { mutableStateOf("") }
    var selectedRepoName by rememberSaveable { mutableStateOf("") }
    var issueTitle by rememberSaveable { mutableStateOf("") }
    var issueBody by rememberSaveable { mutableStateOf("") }
    val listState = rememberSaveable(saver = LazyListState.Saver) {
        LazyListState()
    }
    val context = LocalContext.current

    LaunchedEffect(createIssueState) {
        if (createIssueState is CreateIssueState.Success) {
            showIssueDialog = false
            issueTitle = ""
            issueBody = ""
            selectedRepoFullName = ""
            selectedRepoOwner = ""
            selectedRepoName = ""
            Toast.makeText(
                context,
                "Issue created #${createIssueState.issueNumber}",
                Toast.LENGTH_SHORT
            ).show()
        } else if (createIssueState is CreateIssueState.Error) {
            Toast.makeText(
                context,
                createIssueState.message,
                Toast.LENGTH_SHORT
            ).show()
        }
    }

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
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "My Repositories",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.weight(1f))
            Button(onClick = onLogout) {
                Text("Logout")
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            when (val state = uiState) {
                is UserReposState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is UserReposState.Success -> {
                    Column {
                        Text(
                            text = "User: ${state.user.login}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        UserRepoList(
                            repoItems = state.repos,
                            listState = listState,
                            onItemClick = onRepositoryClick,
                            onNewIssue = { repo ->
                                selectedRepoFullName = repo.fullName
                                selectedRepoOwner = repo.owner.login
                                selectedRepoName = repo.name
                                showIssueDialog = true
                                viewModel.resetCreateIssueState()
                            }
                        )
                    }
                }
                is UserReposState.Error -> {
                    Text(
                        text = "Error: ${state.message}",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    }

    if (showIssueDialog) {
        AlertDialog(
            onDismissRequest = {
                showIssueDialog = false
                viewModel.resetCreateIssueState()
                selectedRepoFullName = ""
                selectedRepoOwner = ""
                selectedRepoName = ""
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (selectedRepoOwner.isBlank() || selectedRepoName.isBlank()) {
                            viewModel.resetCreateIssueState()
                            return@Button
                        }
                        viewModel.createIssue(
                            owner = selectedRepoOwner,
                            repo = selectedRepoName,
                            title = issueTitle,
                            body = issueBody.ifBlank { null }
                        )
                    },
                    enabled = issueTitle.isNotBlank() && createIssueState !is CreateIssueState.Loading
                ) {
                    if (createIssueState is CreateIssueState.Loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Create")
                    }
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        showIssueDialog = false
                        viewModel.resetCreateIssueState()
                        selectedRepoFullName = ""
                        selectedRepoOwner = ""
                        selectedRepoName = ""
                    }
                ) {
                    Text("Cancel")
                }
            },
            title = { Text("New Issue") },
            text = {
                Column {
                    Text(text = selectedRepoFullName)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = issueTitle,
                        onValueChange = { issueTitle = it },
                        label = { Text("Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = issueBody,
                        onValueChange = { issueBody = it },
                        label = { Text("Body (optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (createIssueState is CreateIssueState.Error) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = createIssueState.message,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    if (createIssueState is CreateIssueState.Loading) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Creating issue...",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        )
    }
}

@Composable
private fun UserRepoList(
    repoItems: List<RepositoryItem>,
    listState: LazyListState,
    onItemClick: (Long) -> Unit,
    onNewIssue: (RepositoryItem) -> Unit
) {
    LazyColumn(state = listState) {
        items(repoItems) { item ->
            UserRepoItem(
                data = item,
                onClick = { onItemClick(item.id) },
                onNewIssue = { onNewIssue(item) }
            )
        }
    }
}

@Composable
private fun UserRepoItem(
    data: RepositoryItem,
    onClick: () -> Unit,
    onNewIssue: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = data.fullName,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = data.description ?: "No description",
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Owner:",
                    style = MaterialTheme.typography.labelMedium
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = data.owner.login,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.weight(1f))
                OutlinedButton(onClick = onNewIssue) {
                    Text("New Issue")
                }
            }
        }
    }
}
