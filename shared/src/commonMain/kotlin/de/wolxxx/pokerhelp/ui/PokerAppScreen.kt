package de.wolxxx.pokerhelp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import androidx.window.core.layout.WindowSizeClass
import de.wolxxx.pokerhelp.data.GameStorage
import de.wolxxx.pokerhelp.domain.model.BlindPositions
import de.wolxxx.pokerhelp.ui.components.BlindsSection
import de.wolxxx.pokerhelp.ui.components.CardPickerDialog
import de.wolxxx.pokerhelp.ui.components.CommunityCardsSection
import de.wolxxx.pokerhelp.ui.components.CompactTopBar
import de.wolxxx.pokerhelp.ui.components.PlayerInputCard
import de.wolxxx.pokerhelp.ui.components.ResultSummaryView
import de.wolxxx.pokerhelp.ui.navigation.PokerScreen
import de.wolxxx.pokerhelp.ui.navigation.navigationConfiguration

@Composable
fun PokerAppScreen(
    storage: GameStorage,
    viewModel: PokerViewModel = viewModel { PokerViewModel(storage) }
) {
    val uiState by viewModel.uiState.collectAsState()
    val windowAdaptiveInfo = currentWindowAdaptiveInfoV2()
    val isTablet = windowAdaptiveInfo.windowSizeClass
        .isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND)

    val backStack = rememberNavBackStack(navigationConfiguration, PokerScreen.Setup)
    var showResetDialog by rememberSaveable { mutableStateOf(false) }

    if (showResetDialog) {
        ResetConfirmationDialog(
            onConfirm = {
                showResetDialog = false
                viewModel.resetGame()
                if (backStack.size > 1) {
                    backStack.removeAt(backStack.size - 1)
                }
            },
            onDismiss = { showResetDialog = false }
        )
    }

    uiState.activeCardPickerTarget?.let { target ->
        val title = when (target) {
            is CardPickerTarget.CommunitySlot -> "Board-Karte ${target.index + 1} wählen"
            is CardPickerTarget.PlayerHoleCard -> {
                val player = uiState.players.find { it.id == target.playerId }
                "${player?.name ?: "Spieler"} Karte ${target.cardIndex + 1} wählen"
            }
        }

        CardPickerDialog(
            title = title,
            usedCards = uiState.usedCards,
            onCardSelected = { card -> viewModel.selectCard(card) },
            onDismissRequest = { viewModel.closeCardPicker() }
        )
    }

    if (isTablet) {
        Scaffold(
            topBar = {
                CompactTopBar(
                    title = "PokerHelp",
                    actions = {
                        IconButton(onClick = { showResetDialog = true }) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Zurücksetzen"
                            )
                        }
                    }
                )
            }
        ) { padding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    SetupPaneContent(
                        uiState = uiState,
                        viewModel = viewModel
                    )
                }

                Box(modifier = Modifier.weight(1f)) {
                    val result = uiState.gameResult
                    if (result == null) {
                        Text("Bitte zuerst die markierten Einsätze korrigieren.")
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            item {
                                ResultSummaryView(
                                    gameResult = result,
                                    onNextHand = { viewModel.startNextHand() }
                                )
                            }
                        }
                    }
                }
            }
        }
    } else {
        NavDisplay(
            backStack = backStack,
            onBack = {
                if (backStack.size > 1) {
                    backStack.removeAt(backStack.size - 1)
                }
            },
            entryProvider = { screen ->
                NavEntry(screen) {
                    when (screen) {
                        is PokerScreen.Setup -> {
                            Scaffold(
                                topBar = {
                                    CompactTopBar(
                                        title = "PokerHelp",
                                        actions = {
                                            IconButton(onClick = { showResetDialog = true }) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Refresh,
                                                    contentDescription = "Zurücksetzen"
                                                )
                                            }
                                        }
                                    )
                                },
                                floatingActionButton = {
                                    if (!uiState.hasInvalidBets) {
                                        ExtendedFloatingActionButton(
                                            onClick = {
                                                backStack.add(PokerScreen.Results)
                                            },
                                            icon = {
                                                Icon(
                                                    imageVector = Icons.Rounded.Calculate,
                                                    contentDescription = null
                                                )
                                            },
                                            text = { Text("Ergebnis berechnen") }
                                        )
                                    }
                                }
                            ) { padding ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(padding)
                                        .padding(horizontal = 12.dp)
                                ) {
                                    SetupPaneContent(
                                        uiState = uiState,
                                        viewModel = viewModel
                                    )
                                }
                            }
                        }

                        is PokerScreen.Results -> {
                            Scaffold(
                                topBar = {
                                    CompactTopBar(
                                        title = "Auswertung",
                                        navigationIcon = {
                                            IconButton(onClick = {
                                                if (backStack.size > 1) {
                                                    backStack.removeAt(backStack.size - 1)
                                                }
                                            }) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                                    contentDescription = "Zurück"
                                                )
                                            }
                                        },
                                        actions = {
                                            IconButton(onClick = { showResetDialog = true }) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Refresh,
                                                    contentDescription = "Neues Spiel"
                                                )
                                            }
                                        }
                                    )
                                }
                            ) { padding ->
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(padding)
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    item {
                                        uiState.gameResult?.let { result ->
                                            ResultSummaryView(
                                                gameResult = result,
                                                onNextHand = {
                                                    viewModel.startNextHand()
                                                    if (backStack.size > 1) {
                                                        backStack.removeAt(backStack.size - 1)
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        )
    }
}

@Composable
private fun SetupPaneContent(
    uiState: PokerUiState,
    viewModel: PokerViewModel
) {
    val positions = uiState.blindPositions
    fun nameOf(playerId: String?) = uiState.players.find { it.id == playerId }?.name

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(top = 8.dp)
    ) {
        item {
            CommunityCardsSection(
                communityCards = uiState.communityCards,
                onCardSlotClick = { index ->
                    viewModel.openCardPicker(CardPickerTarget.CommunitySlot(index))
                },
                onCardSlotClear = { index ->
                    viewModel.clearCardSlot(CardPickerTarget.CommunitySlot(index))
                },
                onClearAll = { viewModel.clearAllCommunityCards() }
            )
        }

        item {
            BlindsSection(
                smallBlind = uiState.smallBlind,
                bigBlind = uiState.bigBlind,
                dealerName = nameOf(positions?.dealerId),
                smallBlindName = nameOf(positions?.smallBlindId),
                bigBlindName = nameOf(positions?.bigBlindId),
                onSmallBlindChange = { viewModel.updateSmallBlind(it) },
                onBigBlindChange = { viewModel.updateBigBlind(it) },
                onMoveDealer = { viewModel.moveDealer() }
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Spieler (${uiState.players.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                TextButton(
                    onClick = { viewModel.addPlayer() }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Hinzufügen")
                }
            }
        }

        items(
            items = uiState.playersForDisplay,
            key = { it.id }
        ) { player ->
            PlayerInputCard(
                player = player,
                canRemove = uiState.players.size > 2,
                canMoveUp = uiState.playerAbove(player.id) != null,
                onNameChange = { newName -> viewModel.updatePlayerName(player.id, newName) },
                positionLabel = positions?.labelFor(player.id),
                potOdds = uiState.potOddsFor(player),
                equity = uiState.equity?.byPlayerId?.get(player.id),
                isEquityExact = uiState.equity?.isExact == true,
                onStackChange = { newStack -> viewModel.updatePlayerStack(player.id, newStack) },
                onBetAmountChange = { newBet -> viewModel.updatePlayerBet(player.id, newBet) },
                onFoldToggle = { folded -> viewModel.togglePlayerFold(player.id, folded) },
                onAllInToggle = { allIn -> viewModel.togglePlayerAllIn(player.id, allIn) },
                onCardSlotClick = { cardIndex ->
                    viewModel.openCardPicker(CardPickerTarget.PlayerHoleCard(player.id, cardIndex))
                },
                onCardSlotClear = { cardIndex ->
                    viewModel.clearCardSlot(CardPickerTarget.PlayerHoleCard(player.id, cardIndex))
                },
                onRemovePlayer = { viewModel.removePlayer(player.id) },
                onMoveUp = { viewModel.movePlayerUp(player.id) },
                modifier = Modifier.animateItem()
            )
        }

        item {
            Spacer(modifier = Modifier.height(72.dp))
        }
    }
}

private fun BlindPositions.labelFor(playerId: String): String? = listOfNotNull(
    "D".takeIf { playerId == dealerId },
    "SB".takeIf { playerId == smallBlindId },
    "BB".takeIf { playerId == bigBlindId }
).joinToString("/").ifEmpty { null }

@Composable
private fun ResetConfirmationDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Wirklich alles zurücksetzen?") },
        text = {
            Text("Alle Spieler, Coin-Stände, Karten und Blinds werden gelöscht. Das lässt sich nicht rückgängig machen.")
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Alles löschen")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Abbrechen")
            }
        }
    )
}
