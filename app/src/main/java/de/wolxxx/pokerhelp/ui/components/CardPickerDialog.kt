package de.wolxxx.pokerhelp.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import de.wolxxx.pokerhelp.domain.model.Card
import de.wolxxx.pokerhelp.domain.model.Rank
import de.wolxxx.pokerhelp.domain.model.Suit

@Composable
fun CardPickerDialog(
    title: String,
    usedCards: Set<Card>,
    onCardSelected: (Card) -> Unit,
    onDismissRequest: () -> Unit
) {
    var selectedSuit by remember { mutableStateOf(Suit.SPADES) }

    Dialog(onDismissRequest = onDismissRequest) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismissRequest) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Schließen"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Suit.entries.forEach { suit ->
                        val isSelected = suit == selectedSuit
                        val color = if (suit.isRed) SuitRedColor else SuitDarkColor

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedSuit = suit }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = suit.symbol,
                                    fontSize = 20.sp,
                                    color = color,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = suit.nameGerman,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Kartenwert wählen (${selectedSuit.nameGerman}):",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(8.dp))

                val ranks = Rank.entries.reversed()
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val firstRow = ranks.take(7)
                    val secondRow = ranks.drop(7)

                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        firstRow.forEach { rank ->
                            val card = Card(rank, selectedSuit)
                            val isUsed = usedCards.contains(card)
                            RankChip(
                                card = card,
                                isUsed = isUsed,
                                onClick = {
                                    if (!isUsed) {
                                        onCardSelected(card)
                                        onDismissRequest()
                                    }
                                }
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        secondRow.forEach { rank ->
                            val card = Card(rank, selectedSuit)
                            val isUsed = usedCards.contains(card)
                            RankChip(
                                card = card,
                                isUsed = isUsed,
                                onClick = {
                                    if (!isUsed) {
                                        onCardSelected(card)
                                        onDismissRequest()
                                    }
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                TextButton(
                    onClick = onDismissRequest,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Abbrechen")
                }
            }
        }
    }
}

@Composable
private fun RankChip(
    card: Card,
    isUsed: Boolean,
    onClick: () -> Unit
) {
    val suitColor = if (card.suit.isRed) SuitRedColor else SuitDarkColor

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (isUsed) Color.LightGray.copy(alpha = 0.5f) else CardBgColor,
        tonalElevation = if (isUsed) 0.dp else 2.dp,
        modifier = Modifier
            .width(42.dp)
            .height(58.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(enabled = !isUsed) { onClick() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(2.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = card.rank.shortName,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isUsed) Color.Gray else suitColor
                )
                Text(
                    text = card.suit.symbol,
                    fontSize = 14.sp,
                    color = if (isUsed) Color.Gray else suitColor
                )
            }
            if (isUsed) {
                Text(
                    text = "✓",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.DarkGray
                )
            }
        }
    }
}
