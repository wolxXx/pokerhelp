package de.wolxxx.pokerhelp.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.wolxxx.pokerhelp.domain.model.Card

val SuitRedColor = Color(0xFFD32F2F)
val SuitDarkColor = Color(0xFF1E293B)
val CardBgColor = Color(0xFFFAFAFA)
val EmptyCardBg = Color(0xFFE2E8F0)

@Composable
fun PlayingCardView(
    card: Card?,
    modifier: Modifier = Modifier,
    width: Dp = 56.dp,
    height: Dp = 80.dp,
    isSelected: Boolean = false,
    onClear: (() -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    val cardShape = RoundedCornerShape(8.dp)

    Box(
        modifier = modifier
            .width(width)
            .height(height)
    ) {
        if (card == null) {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(cardShape)
                    .clickable(enabled = onClick != null) { onClick?.invoke() },
                shape = cardShape,
                color = EmptyCardBg,
                border = BorderStroke(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.LightGray
                )
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Karte auswählen",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        } else {
            val suitColor = if (card.suit.isRed) SuitRedColor else SuitDarkColor
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(cardShape)
                    .clickable(enabled = onClick != null) { onClick?.invoke() },
                shape = cardShape,
                color = CardBgColor,
                shadowElevation = 4.dp,
                border = BorderStroke(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color(0xFFCBD5E1)
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp)
                ) {
                    Column(
                        modifier = Modifier.align(Alignment.TopStart),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = card.rank.shortName,
                            fontSize = (height.value * 0.22f).sp,
                            fontWeight = FontWeight.Bold,
                            color = suitColor,
                            lineHeight = (height.value * 0.22f).sp
                        )
                        Text(
                            text = card.suit.symbol,
                            fontSize = (height.value * 0.20f).sp,
                            color = suitColor,
                            lineHeight = (height.value * 0.20f).sp
                        )
                    }

                    Text(
                        text = card.suit.symbol,
                        fontSize = (height.value * 0.40f).sp,
                        color = suitColor.copy(alpha = 0.25f),
                        modifier = Modifier.align(Alignment.Center)
                    )

                    if (onClear != null) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(18.dp)
                                .background(
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    shape = RoundedCornerShape(9.dp)
                                )
                                .clickable { onClear() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Karte entfernen",
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
