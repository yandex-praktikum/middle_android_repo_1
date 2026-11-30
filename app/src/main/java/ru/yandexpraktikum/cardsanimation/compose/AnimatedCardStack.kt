package ru.yandexpraktikum.cardsanimation.compose

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import ru.yandexpraktikum.cardsanimation.model.CardData
import kotlin.math.abs

fun calculateCardRotation(cardIndex: Int, cardCount: Int, isRotated: Boolean): Float {
    if (cardCount <= 1) return 0f
    val totalAngle = if (isRotated) 180f else 45f
    return totalAngle / 2 - cardIndex * totalAngle / (cardCount - 1)
}

@Composable
fun AnimatedCardStack(cards: List<CardData>) {
    key(cards) {
        var currentCards by remember { mutableStateOf(cards.toList()) }
        var isRotated by remember { mutableStateOf(false) }
        var animationStep by remember { mutableIntStateOf(0) }
        var movingCard by remember { mutableStateOf<CardData?>(null) }
        val threshold = with(LocalDensity.current) { 48.dp.toPx() }

        fun handleDragEnd(offset: Offset) {
            if (animationStep != 0) return
            if (abs(offset.y) > abs(offset.x)) {
                if (abs(offset.y) > threshold) isRotated = offset.y < 0
            } else if (abs(offset.x) > threshold && currentCards.size > 1) {
                movingCard = currentCards.first()
                animationStep = 1
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .pointerInput(animationStep) {
                    var dragOffset = Offset.Zero
                    detectDragGestures(
                        onDragStart = { dragOffset = Offset.Zero },
                        onDragCancel = { dragOffset = Offset.Zero },
                        onDragEnd = { handleDragEnd(dragOffset) }
                    ) { change, amount ->
                        change.consume()
                        dragOffset += amount
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            currentCards.forEachIndexed { index, data ->
                key(data.imageResId) {
                    AnimatedCard(
                        cardIndex = index,
                        cardData = data,
                        targetRotation = calculateCardRotation(index, currentCards.size, isRotated),
                        animationStep = animationStep,
                        isMovingCard = data == movingCard,
                        onStepComplete = {
                            when (animationStep) {
                                1 -> animationStep = 2
                                2 -> {
                                    currentCards = reorderCards(currentCards)
                                    animationStep = 3
                                }
                                3 -> {
                                    movingCard = null
                                    animationStep = 0
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

fun reorderCards(cards: List<CardData>): List<CardData> {
    if (cards.size < 2) return cards
    return cards.drop(1) + cards.first()
}
