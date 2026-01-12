package com.example.githubclient.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.example.githubclient.data.model.RepositoryItem
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomePage(
    viewModel: HomePageViewModel = viewModel(),
    hasToken: Boolean,
    onMyReposClick: () -> Unit,
    onRepositoryClick: (Long) -> Unit
) {
    val languageInput = viewModel.languageInput
    val sortOrder = viewModel.sortOrder
    val repositories = viewModel.repositories.collectAsLazyPagingItems()
    var isSearchExpanded by rememberSaveable { mutableStateOf(false) }
    var sortMenuExpanded by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "GitHubClient",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.weight(1f))
            OutlinedButton(
                onClick = { isSearchExpanded = !isSearchExpanded },
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = if (isSearchExpanded) "Hide" else "Search",
                    fontSize = 12.sp
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onMyReposClick,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(if (hasToken) "My Repos" else "Login")
            }
        }
        if (isSearchExpanded) {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = languageInput,
                    onValueChange = viewModel::updateLanguageInput,
                    label = { Text("Language") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box {
                    OutlinedButton(
                        onClick = { sortMenuExpanded = true },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (sortOrder == StarSortOrder.Desc) "Sort: Desc" else "Sort: Asc",
                            fontSize = 12.sp
                        )
                    }
                    DropdownMenu(
                        expanded = sortMenuExpanded,
                        onDismissRequest = { sortMenuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Desc") },
                            onClick = {
                                viewModel.updateSortOrder(StarSortOrder.Desc)
                                sortMenuExpanded = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Asc") },
                            onClick = {
                                viewModel.updateSortOrder(StarSortOrder.Asc)
                                sortMenuExpanded = false
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { viewModel.searchRepositories() },
                    enabled = languageInput.trim().isNotEmpty(),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Search",
                        fontSize = 12.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
        } else {
            Spacer(modifier = Modifier.height(6.dp))
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            when (val state = repositories.loadState.refresh) {
                is LoadState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                is LoadState.Error -> {
                    val msg = state.error.localizedMessage ?: "Unknown error"
                    Text(
                        text = "Error: $msg",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                is LoadState.NotLoading -> {
                    RepoList(
                        repositories = repositories,
                        onItemClick = onRepositoryClick
                    )
                }
                else -> {}
            }
        }
    }
}


@Composable
fun RepoList(
    repositories: androidx.paging.compose.LazyPagingItems<RepositoryItem>,
    onItemClick: (Long) -> Unit
) {
    val listState = rememberLazyListState()
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = listState
    ) {
        items(repositories.itemCount) { index ->
            val item = repositories[index]
            if (item != null) {
                RepoItem(data = item, onClick = { onItemClick(item.id) })
            }
        }

        when (val append = repositories.loadState.append) {
            is LoadState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }

            is LoadState.Error -> {
                item {
                    Text(
                        text = "Load more failed. Tap to retry.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                            .clickable(onClick = { repositories.retry() })
                    )
                }
            }

            else -> Unit
        }
    }
}

@Composable
fun RepoItem(
    data: RepositoryItem,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(10.dp)
        ) {
            Text(
                text = data.fullName,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = data.description ?: "No description",
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "language: ${data.language}",
                style = MaterialTheme.typography.labelMedium
            )

            Text(
                text = "stars: ${data.stargazersCount}",
                style = MaterialTheme.typography.labelMedium
            )

        }
    }


}
