package com.fernanda.nbaapp.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SentimentVeryDissatisfied
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fernanda.nbaapp.data.Player
import com.fernanda.nbaapp.viewmodel.PlayersViewModel

@Composable
fun PlayersScreen(
    viewModel: PlayersViewModel = viewModel(),
    onPlayerClick: (Int) -> Unit
) {
    val state = viewModel.uiState

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = { viewModel.onSearchQueryChange(it) },
            label = { Text("Buscar jogador...") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            singleLine = true
        )

        Box(modifier = Modifier.fillMaxSize()) {
            if (state.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (state.error != null) {
                Text(
                    text = state.error,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.Center).padding(16.dp)
                )
            } else {
                if (state.searchQuery.isEmpty()) {
                    EmptyState(
                        icon = Icons.Default.Search,
                        title = "Busque por Jogadores",
                        subtitle = "Digite o nome ou sobrenome de um jogador da NBA para começar."
                    )
                } else if (state.players.isEmpty()) {
                    EmptyState(
                        icon = Icons.Default.SentimentVeryDissatisfied,
                        title = "Nenhum Resultado",
                        subtitle = "Não encontramos nenhum jogador com o nome \"${state.searchQuery}\". Tente outro nome."
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(state.players) { player ->
                            PlayerCard(player = player, onClick = {
                                player.team?.id?.let { teamId ->
                                    onPlayerClick(teamId)
                                }
                            })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PlayerCard(player: Player, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${player.firstName ?: ""} ${player.lastName ?: ""}".trim().ifBlank { "Nome Indisível" },
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = player.team?.fullName ?: "Time não disponível",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                contentDescription = "Ver detalhes do time",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}