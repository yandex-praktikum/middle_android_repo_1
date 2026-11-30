package ru.yandexpraktikum.cardsanimation.views

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.cardview.widget.CardView
import ru.yandexpraktikum.cardsanimation.R
import ru.yandexpraktikum.cardsanimation.model.CardData
import kotlin.math.cos
import kotlin.math.sin

class AnimatedCardView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    val cardView: CardView
    private val cardImageView: ImageView
    private var animator: Animator? = null

    init {
        LayoutInflater.from(context).inflate(R.layout.card_view, this, true)
        cardView = getChildAt(0) as CardView
        cardImageView = findViewById(R.id.cardImage)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        pivotX = w / 2f
        pivotY = h.toFloat()
    }

    fun setCardData(cardData: CardData) {
        cardImageView.setImageResource(cardData.imageResId)
    }

    fun setStackPosition(index: Int) {
        val elevation = (4 + index) * resources.displayMetrics.density
        cardView.cardElevation = elevation
        this.elevation = elevation
    }

    fun animateToRotation(targetRotation: Float, onComplete: (() -> Unit)? = null) {
        startAnimation(ObjectAnimator.ofFloat(this, View.ROTATION, rotation, targetRotation), onComplete)
    }

    fun moveCardRight(onComplete: () -> Unit) {
        val distance = 50f * resources.displayMetrics.density
        val angle = Math.toRadians(rotation.toDouble())
        animatePosition(x + distance * cos(angle).toFloat(), y + distance * sin(angle).toFloat(), onComplete)
    }

    fun moveCardToTop(onComplete: () -> Unit) {
        val stack = parent as FrameLayout
        animatePosition((stack.width - width) / 2f, (stack.height - height) / 2f, onComplete)
    }

    fun adjustToFinalPosition(finalRotation: Float, finalZOrder: Int, onComplete: () -> Unit) {
        animateToRotation(finalRotation) {
            setStackPosition(finalZOrder)
            onComplete()
        }
    }

    private fun animatePosition(targetX: Float, targetY: Float, onComplete: () -> Unit) {
        val movement = AnimatorSet().apply {
            playTogether(
                ObjectAnimator.ofFloat(this@AnimatedCardView, View.X, x, targetX),
                ObjectAnimator.ofFloat(this@AnimatedCardView, View.Y, y, targetY)
            )
        }
        startAnimation(movement, onComplete)
    }

    private fun startAnimation(next: Animator, onComplete: (() -> Unit)?) {
        cancelAnimation()
        animator = next
        next.duration = 300
        next.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                animator = null
                onComplete?.invoke()
            }
        })
        next.start()
    }

    fun cancelAnimation() {
        animator?.removeAllListeners()
        animator?.cancel()
        animator = null
    }

    override fun onDetachedFromWindow() {
        cancelAnimation()
        super.onDetachedFromWindow()
    }
}
