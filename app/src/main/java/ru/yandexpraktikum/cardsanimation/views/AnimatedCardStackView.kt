package ru.yandexpraktikum.cardsanimation.views

import android.content.Context
import android.util.AttributeSet
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.widget.FrameLayout
import ru.yandexpraktikum.cardsanimation.model.CardData
import kotlin.math.abs

class AnimatedCardStackView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    private var cardDataList: List<CardData> = emptyList()
    private val cards = mutableListOf<AnimatedCardView>()
    private var isRotated = false
    private var isAnimating = false
    private var horizontalDragOffset = 0f
    private var verticalDragOffset = 0f
    private var gestureHandled = false
    private val swipeThreshold = 48f * resources.displayMetrics.density
    private val gestureDetector = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
        override fun onDown(e: MotionEvent): Boolean = true

        override fun onSingleTapUp(e: MotionEvent): Boolean = performClick()

        override fun onScroll(e1: MotionEvent?, e2: MotionEvent, distanceX: Float, distanceY: Float): Boolean {
            horizontalDragOffset = e2.x - (e1?.x ?: e2.x)
            verticalDragOffset = e2.y - (e1?.y ?: e2.y)
            return true
        }

        override fun onFling(e1: MotionEvent?, e2: MotionEvent, velocityX: Float, velocityY: Float): Boolean {
            horizontalDragOffset = e2.x - (e1?.x ?: e2.x)
            verticalDragOffset = e2.y - (e1?.y ?: e2.y)
            val minimumVelocity = ViewConfiguration.get(context).scaledMinimumFlingVelocity
            val isFling = maxOf(abs(velocityX), abs(velocityY)) >= minimumVelocity
            handleDragEnd(if (isFling) 0f else swipeThreshold)
            return true
        }
    })

    fun setCards(newCardDataList: List<CardData>) {
        cards.forEach { it.cancelAnimation() }
        cards.clear()
        removeAllViews()
        cardDataList = newCardDataList.toList()
        isRotated = false
        isAnimating = false
        cardDataList.forEachIndexed { index, data ->
            val card = AnimatedCardView(context).apply {
                setCardData(data)
                setStackPosition(index)
            }
            cards.add(card)
            val cardWidth = (100 * resources.displayMetrics.density).toInt()
            val cardHeight = (160 * resources.displayMetrics.density).toInt()
            addView(card, LayoutParams(cardWidth, cardHeight))
        }
        requestLayout()
    }

    private fun calculateRotation(index: Int): Float {
        if (cards.size <= 1) return 0f
        val totalAngle = if (isRotated) 180f else 45f
        return totalAngle / 2 - index * totalAngle / (cards.size - 1)
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        cards.forEachIndexed { index, card ->
            val cardLeft = (width - card.measuredWidth) / 2
            val cardTop = (height - card.measuredHeight) / 2
            card.layout(cardLeft, cardTop, cardLeft + card.measuredWidth, cardTop + card.measuredHeight)
            if (changed && !isAnimating) {
                card.cancelAnimation()
                card.translationX = 0f
                card.translationY = 0f
                card.rotation = calculateRotation(index)
            }
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (isAnimating) return true
        if (event.actionMasked == MotionEvent.ACTION_DOWN) {
            horizontalDragOffset = 0f
            verticalDragOffset = 0f
            gestureHandled = false
        }
        gestureDetector.onTouchEvent(event)
        when (event.actionMasked) {
            MotionEvent.ACTION_UP -> handleDragEnd()
            MotionEvent.ACTION_CANCEL -> {
                horizontalDragOffset = 0f
                verticalDragOffset = 0f
            }
        }
        return true
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    private fun handleDragEnd(threshold: Float = swipeThreshold) {
        if (gestureHandled || isAnimating) return
        gestureHandled = true
        if (abs(verticalDragOffset) > abs(horizontalDragOffset)) {
            if (abs(verticalDragOffset) > threshold) {
                isRotated = verticalDragOffset < 0
                cards.forEachIndexed { index, card -> card.animateToRotation(calculateRotation(index)) }
            }
        } else if (abs(horizontalDragOffset) > threshold && cards.size > 1) {
            startCardSwapAnimation(cards.first())
        }
    }

    private fun startCardSwapAnimation(bottomCard: AnimatedCardView) {
        if (isAnimating) return
        isAnimating = true
        cards.forEach { it.cancelAnimation() }
        bottomCard.moveCardRight {
            bottomCard.bringToFront()
            bottomCard.setStackPosition(cards.size)
            bottomCard.moveCardToTop {
                cardDataList = reorderCards(cardDataList)
                cards.removeAt(0)
                cards.add(bottomCard)
                var completed = 0
                cards.forEachIndexed { index, card ->
                    card.adjustToFinalPosition(calculateRotation(index), index) {
                        completed++
                        if (completed == cards.size) isAnimating = false
                    }
                }
            }
        }
    }

    fun reorderCards(cards: List<CardData>): List<CardData> {
        if (cards.size < 2) return cards
        return cards.drop(1) + cards.first()
    }

    override fun onDetachedFromWindow() {
        cards.forEach { it.cancelAnimation() }
        isAnimating = false
        super.onDetachedFromWindow()
    }
}
