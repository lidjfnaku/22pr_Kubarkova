package com.example.a22.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.a22.viewmodel.GameViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    navController: NavController,
    viewModel: GameViewModel = viewModel()
) {
    val cards = viewModel.cards
    val moves = viewModel.moves
    val matchedPairs = viewModel.matchedPairs
    val isGameOver = viewModel.isGameOver
    val isProcessing = viewModel.isProcessing

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Мемория",
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White
                ),
                actions = {
                    IconButton(onClick = { viewModel.startNewGame() }) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "New Game",
                            tint = Color.White
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF5F5F5))
        ) {
            // Статистика
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Ходы", fontSize = 14.sp, color = Color.Gray)
                        Text("$moves", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Найдено", fontSize = 14.sp, color = Color.Gray)
                        Text("$matchedPairs / 18", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Игровое поле
            LazyVerticalGrid(
                columns = GridCells.Fixed(6),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(cards) { index, card ->
                    CardItem(
                        card = card,
                        onClick = { viewModel.onCardClick(index) },
                        isProcessing = isProcessing
                    )
                }
            }
        }
    }

    // Диалог окончания игры
    if (isGameOver) {
        AlertDialog(
            onDismissRequest = { },
            title = {
                Text(
                    "🎉 Победа!",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Вы нашли все пары!")
                    Text("Количество ходов: $moves", fontWeight = FontWeight.Bold)
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.startNewGame() }) {
                    Text("Играть снова")
                }
            },
            dismissButton = {
                TextButton(onClick = { /* Закрыть */ }) {
                    Text("Закрыть")
                }
            }
        )
    }
}

@Composable
fun CardItem(
    card: com.example.a22.data.Card,
    onClick: () -> Unit,
    isProcessing: Boolean
) {
    val modifier = Modifier
        .aspectRatio(1f)
        .shadow(4.dp, RoundedCornerShape(8.dp))
        .background(
            color = if (card.isFlipped || card.isMatched) Color.White else Color(0xFF2F80ED),
            shape = RoundedCornerShape(8.dp)
        )
        .clickable(
            enabled = !isProcessing && !card.isMatched && !card.isFlipped,
            onClick = onClick
        )

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        if (card.isFlipped || card.isMatched) {
            Text(
                card.emoji,
                fontSize = 32.sp
            )
        } else {
            Text(
                "?",
                fontSize = 28.sp,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}