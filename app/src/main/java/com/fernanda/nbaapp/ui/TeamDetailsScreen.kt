package com.fernanda.nbaapp.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.SentimentVeryDissatisfied
import androidx.compose.material.icons.filled.SportsBasketball
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.fernanda.nbaapp.data.Game
import com.fernanda.nbaapp.ui.theme.WinnerGreen
import com.fernanda.nbaapp.viewmodel.TeamDetailsViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun TeamDetailsScreen(
    viewModel: TeamDetailsViewModel,
    onDismiss: () -> Unit
) {
    val state by viewModel.uiState
    val listState = rememberLazyListState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Jogos Recentes", style = MaterialTheme.typography.headlineSmall) },
                navigationIcon = {
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Fechar",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            val errorMessage = state.error
            if (state.isLoading && state.games.isEmpty()) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (errorMessage != null) {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.SentimentVeryDissatisfied,
                        contentDescription = "Erro",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { viewModel.loadGames() }) {
                        Text("Tentar Novamente")
                    }
                }
            } else if (state.games.isEmpty()) {
                EmptyState(
                    icon = Icons.Filled.SportsBasketball,
                    title = "Sem Jogos Recentes",
                    subtitle = "Nenhum jogo encontrado para este time no momento.",
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.games, key = { it.id }) { game ->
                        GameCard(
                            game = game,
                            modifier = Modifier.animateItemPlacement(tween(durationMillis = 300))
                        )
                    }
                    if (state.isLoading && state.games.isNotEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 16.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                            }
                        }
                    }
                }
            }
        }
    }

    LaunchedEffect(listState) {
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
            .collect { lastIndex ->
                if (lastIndex != null && lastIndex >= state.games.size - 5 && !state.isLoading) {
                    viewModel.loadGames()
                }
            }
    }
}

@Composable
fun GameCard(game: Game, modifier: Modifier = Modifier) {
    val homeWin = game.homeTeamScore > game.visitorTeamScore
    val visitorWin = game.visitorTeamScore > game.homeTeamScore

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            TeamScoreDisplay(
                teamName = game.homeTeam.fullName,
                score = game.homeTeamScore,
                isWinner = homeWin,
                modifier = Modifier.weight(1f)
            )

            Text(
                text = "vs",
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Light),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            TeamScoreDisplay(
                teamName = game.visitorTeam.fullName,
                score = game.visitorTeamScore,
                isWinner = visitorWin,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun TeamScoreDisplay(
    teamName: String,
    score: Int,
    isWinner: Boolean,
    modifier: Modifier = Modifier
) {
    val scoreColor by animateColorAsState(
        targetValue = if (isWinner) WinnerGreen else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
        animationSpec = tween(300), label = "scoreColorAnimation"
    )
    val nameColor by animateColorAsState(
        targetValue = if (isWinner) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
        animationSpec = tween(300), label = "nameColorAnimation"
    )
    val nameFontWeight = if (isWinner) FontWeight.Bold else FontWeight.SemiBold

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Filled.SportsBasketball,
            contentDescription = null,
            tint = scoreColor,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = teamName,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = nameFontWeight
            ),
            color = nameColor,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = score.toString(),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = scoreColor,
            textAlign = TextAlign.Center
        )
    }
}
