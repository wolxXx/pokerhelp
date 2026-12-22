package de.wolxxx.pokerhelp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import de.wolxxx.pokerhelp.domain.evaluator.PotOdds
import de.wolxxx.pokerhelp.domain.model.Player
import kotlin.math.roundToInt

@Composable
fun PlayerInputCard(
    player: Player,
    canRemove: Boolean,
    canMoveUp: Boolean,
    onNameChange: (String) -> Unit,
    positionLabel: String?,
    potOdds: PotOdds?,
    equity: Double?,
    isEquityExact: Boolean,
    onStackChange: (Int) -> Unit,
    onBetAmountChange: (Int) -> Unit,
    onFoldToggle: (Boolean) -> Unit,
    onAllInToggle: (Boolean) -> Unit,
    onCardSlotClick: (cardIndex: Int) -> Unit,
    onCardSlotClear: (cardIndex: Int) -> Unit,
    onRemovePlayer: () -> Unit,
    onMoveUp: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (player.isFolded || player.isEliminated) {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        // Ein Schatten schiene durch den halbtransparenten Hintergrund.
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (player.isFolded || player.isEliminated) 0.dp else 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CompactTextField(
                    value = player.name,
                    onValueChange = onNameChange,
                    label = "Name",
                    modifier = Modifier.weight(1.3f)
                )
                CoinField(
                    label = "Coins",
                    value = player.startingStack,
                    onValueChange = onStackChange,
                    modifier = Modifier.weight(1f)
                )
                CoinField(
                    label = "Einsatz",
                    value = player.betAmount,
                    onValueChange = onBetAmountChange,
                    isError = player.isBetTooHigh,
                    modifier = Modifier.weight(1f)
                )
                // Beim obersten Spieler nur ausgegraut, damit die Felder untereinander bündig bleiben.
                IconButton(
                    onClick = onMoveUp,
                    enabled = canMoveUp,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowUpward,
                        contentDescription = "Spieler nach oben",
                        modifier = Modifier.size(20.dp)
                    )
                }
                if (canRemove) {
                    IconButton(
                        onClick = onRemovePlayer,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = "Spieler entfernen",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(modifier = Modifier.width(94.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (index in 0 until 2) {
                            val card = player.holeCards.getOrNull(index)
                            PlayingCardView(
                                card = card,
                                width = 44.dp,
                                height = 62.dp,
                                onClear = if (card != null) { { onCardSlotClear(index) } } else null,
                                onClick = { onCardSlotClick(index) }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.padding(top = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        positionLabel?.let { PositionBadge(it) }
                        Text(
                            text = "Rest ${player.remainingStack.coerceAtLeast(0)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Schmale Chips belegen ohnehin 48 dp Tippfläche, das schafft sichtbaren Abstand.
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (amount in listOf(50, 100, 200, 500, 1000)) {
                            CompactChip(
                                text = "+$amount",
                                enabled = player.remainingStack > 0,
                                onClick = {
                                    onBetAmountChange(
                                        minOf(player.betAmount + amount, player.startingStack)
                                    )
                                }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CompactChip(
                            text = "Fold",
                            selected = player.isFolded,
                            onClick = { onFoldToggle(!player.isFolded) },
                            modifier = Modifier.weight(1f)
                        )
                        CompactChip(
                            text = "Call",
                            enabled = potOdds != null,
                            onClick = {
                                potOdds?.let { onBetAmountChange(player.betAmount + it.toCall) }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        CompactChip(
                            text = "All-In",
                            selected = player.isAllIn,
                            enabled = player.startingStack > 0,
                            onClick = { onAllInToggle(!player.isAllIn) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (player.isBetTooHigh || player.isEliminated) {
                Text(
                    text = if (player.isBetTooHigh) {
                        "Einsatz zu hoch, höchstens ${player.startingStack}"
                    } else {
                        "Ausgeschieden – Coins eintragen zum Mitspielen"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (potOdds != null || equity != null) {
                Spacer(modifier = Modifier.height(6.dp))
                DecisionHint(potOdds = potOdds, equity = equity, isEquityExact = isEquityExact)
            }
        }
    }
}

@Composable
private fun DecisionHint(potOdds: PotOdds?, equity: Double?, isEquityExact: Boolean) {
    val facts = listOfNotNull(
        potOdds?.let { "Call ${it.toCall}" },
        potOdds?.let { "nötig ${formatPercent(it.requiredEquity)}" },
        equity?.let { "Chance ${if (isEquityExact) "" else "≈ "}${formatPercent(it)}" }
    )
    Text(
        text = facts.joinToString(" · "),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    if (potOdds != null && equity != null) {
        val isWorthIt = equity >= potOdds.requiredEquity
        Text(
            text = if (isWorthIt) "→ Call lohnt sich rechnerisch" else "→ Call lohnt sich rechnerisch nicht",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = if (isWorthIt) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
        )
    }
}

private fun formatPercent(value: Double): String = "${(value * 100).roundToInt()} %"
