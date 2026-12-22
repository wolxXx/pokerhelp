package de.wolxxx.pokerhelp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun BlindsSection(
    smallBlind: Int,
    bigBlind: Int,
    dealerName: String?,
    smallBlindName: String?,
    bigBlindName: String?,
    onSmallBlindChange: (Int) -> Unit,
    onBigBlindChange: (Int) -> Unit,
    onMoveDealer: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CoinField(
                    label = "Small Blind",
                    value = smallBlind,
                    onValueChange = onSmallBlindChange,
                    modifier = Modifier.weight(1f)
                )
                CoinField(
                    label = "Big Blind",
                    value = bigBlind,
                    onValueChange = onBigBlindChange,
                    modifier = Modifier.weight(1f)
                )
                CompactChip(text = "Dealer weiter", onClick = onMoveDealer)
            }
            if (smallBlindName != null && bigBlindName != null) {
                Text(
                    text = "SB: $smallBlindName · BB: $bigBlindName · Dealer: $dealerName",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }
}
