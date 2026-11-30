package ru.yandexpraktikum.cardsanimation.compose

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import ru.yandexpraktikum.cardsanimation.model.CardData
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AnimatedCard(
    cardIndex: Int,
    cardData: CardData,
    targetRotation: Float,
    animationStep: Int = 0,
    isMovingCard: Boolean = false,
    onStepComplete: () -> Unit = {}
) {
    val rotation = remember { Animatable(targetRotation) }
    val translation = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    val moveDistance = with(LocalDensity.current) { 50.dp.toPx() }

    LaunchedEffect(targetRotation, animationStep, isMovingCard) {
        if (isMovingCard) {
            when (animationStep) {
                1 -> {
                    val angle = Math.toRadians(rotation.value.toDouble())
                    val offset = Offset(moveDistance * cos(angle).toFloat(), moveDistance * sin(angle).toFloat())
                    translation.animateTo(offset, tween(300))
                }
                2 -> translation.animateTo(Offset.Zero, tween(300))
                3 -> rotation.animateTo(targetRotation, tween(300))
            }
            onStepComplete()
        } else {
            rotation.animateTo(targetRotation, tween(300))
        }
    }

    Card(
        modifier = Modifier
            .size(width = 100.dp, height = 160.dp)
            .zIndex(if (isMovingCard && animationStep >= 2) 1000f else cardIndex.toFloat())
            .graphicsLayer {
                rotationZ = rotation.value
                translationX = translation.value.x
                translationY = translation.value.y
                transformOrigin = TransformOrigin(0.5f, 1f)
            },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = (4 + cardIndex).dp)
    ) {
        Image(
            modifier = Modifier.fillMaxSize(),
            painter = painterResource(cardData.imageResId),
            contentDescription = null,
            contentScale = ContentScale.Crop
        )
    }
}
