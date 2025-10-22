package com.fernanda.nbaapp.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.fernanda.nbaapp.R
import com.fernanda.nbaapp.data.Team
import com.fernanda.nbaapp.viewmodel.HomeUiState
import com.fernanda.nbaapp.viewmodel.HomeViewModel
import com.fernanda.nbaapp.viewmodel.SortType

@Composable
fun HomeScreen(
    homeViewModel: HomeViewModel = viewModel(),
    onTeamClick: (Int) -> Unit
) {
    val uiState by homeViewModel.uiState

    when (val state = uiState) {
        is HomeUiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        is HomeUiState.Success -> {
            TeamListScreen(
                teams = state.teams,
                homeViewModel = homeViewModel,
                onTeamClick = onTeamClick
            )
        }
        is HomeUiState.Error -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = state.message, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
fun TeamListScreen(
    teams: List<Team>,
    homeViewModel: HomeViewModel,
    onTeamClick: (Int) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    val sortType by homeViewModel.sortType

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Times da NBA",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(start = 16.dp, top = 16.dp)
        )
        Button(
            onClick = { showDialog = true },
            modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp)
        ) {
            Text(text = "Ordenar por: ${sortType.displayName}")
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(teams) { team ->
                TeamCard(
                    team = team,
                    onTeamClick = { onTeamClick(team.id) }
                )
            }
        }
    }

    if (showDialog) {
        SortDialog(
            onDismissRequest = { showDialog = false },
            onSortSelected = { selectedSortType ->
                homeViewModel.sortTeams(selectedSortType)
                showDialog = false
            }
        )
    }
}

@Composable
fun TeamCard(
    team: Team,
    modifier: Modifier = Modifier,
    onTeamClick: () -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onTeamClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data("https://cdn.ssref.net/req/202106291/tlogo/bbr/${team.abbreviation}-2024.png")
                    .crossfade(true)
                    .placeholder(R.drawable.ic_placeholder_ball)
                    .error(R.drawable.ic_placeholder_ball)
                    .build(),
                contentDescription = "Logo do ${team.fullName}",
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Fit
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = team.fullName,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${team.city} • ${team.conference}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = "Ver detalhes",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun SortDialog(
    onDismissRequest: () -> Unit,
    onSortSelected: (SortType) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text(text = "Selecione a Ordenação") },
        text = {
            Column {
                SortType.entries.forEach { sortType ->
                    Text(
                        text = sortType.displayName,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSortSelected(sortType) }
                            .padding(vertical = 12.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismissRequest) {
                Text("Cancelar")
            }
        }
    )
}