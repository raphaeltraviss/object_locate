package com.skyleafdesign.locateobject.ui.widget

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.VelocityTracker
import android.view.View
import android.view.ViewConfiguration
import android.widget.FrameLayout
import androidx.core.view.doOnLayout
import androidx.core.view.isVisible
import androidx.dynamicanimation.animation.DynamicAnimation
import androidx.dynamicanimation.animation.SpringAnimation
import androidx.dynamicanimation.animation.SpringForce
import com.skyleafdesign.locateobject.R
import kotlin.math.abs

class SpringDrawerLayout @JvmOverloads constructor(
  context: Context,
  attrs: AttributeSet? = null
) : FrameLayout(context, attrs) {

  private lateinit var drawer: View
  private lateinit var scrim: View

  var isOpen: Boolean = false
    private set

  private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop
  private var velocityTracker: VelocityTracker? = null
  private var downX = 0f
  private var downY = 0f
  private var downTranslation = 0f
  private var dragging = false

  private val spring: SpringAnimation by lazy {
    SpringAnimation(drawer, DynamicAnimation.TRANSLATION_X).apply {
      spring = SpringForce().apply {
        dampingRatio = SpringForce.DAMPING_RATIO_MEDIUM_BOUNCY
        stiffness = SpringForce.STIFFNESS_LOW
      }
      addUpdateListener { _, value, _ -> updateScrim(value) }
    }
  }

  override fun onFinishInflate() {
    super.onFinishInflate()
    drawer = findViewById(R.id.sessionsDrawer)

    scrim = View(context).apply {
      setBackgroundColor(Color.BLACK)
      alpha = 0f
      isVisible = false
      setOnClickListener { close() }
    }
    addView(
      scrim,
      indexOfChild(drawer),
      LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
    )

    drawer.doOnLayout { it.translationX = -it.width.toFloat() }
  }

  fun open() {
    isOpen = true
    spring.cancel()
    spring.setStartVelocity(0f)
    spring.animateToFinalPosition(0f)
  }

  fun close() {
    isOpen = false
    spring.cancel()
    spring.setStartVelocity(0f)
    spring.animateToFinalPosition(-drawer.width.toFloat())
  }

  fun toggle() = if (isOpen) close() else open()

  override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
    when (ev.actionMasked) {
      MotionEvent.ACTION_DOWN -> {
        downX = ev.x
        downY = ev.y
        downTranslation = drawer.translationX
        dragging = false
        val visibleRight = drawer.translationX + drawer.width
        if (visibleRight <= 0f || ev.x > visibleRight) return false
        velocityTracker?.recycle()
        velocityTracker = VelocityTracker.obtain().apply { addMovement(ev) }
      }
      MotionEvent.ACTION_MOVE -> {
        velocityTracker?.addMovement(ev)
        val dx = ev.x - downX
        val dy = ev.y - downY
        if (!dragging && abs(dx) > touchSlop && abs(dx) > abs(dy)) {
          dragging = true
          spring.cancel()
          return true
        }
      }
      MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
        releaseTracker()
        dragging = false
      }
    }
    return false
  }

  override fun onTouchEvent(event: MotionEvent): Boolean {
    velocityTracker?.addMovement(event)
    when (event.actionMasked) {
      MotionEvent.ACTION_MOVE -> {
        val width = drawer.width.toFloat()
        val newTx = (downTranslation + (event.x - downX)).coerceIn(-width, 0f)
        drawer.translationX = newTx
        updateScrim(newTx)
        return true
      }
      MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
        val tracker = velocityTracker
        tracker?.computeCurrentVelocity(VELOCITY_UNITS)
        val velocity = tracker?.xVelocity ?: 0f
        releaseTracker()
        dragging = false

        val width = drawer.width.toFloat()
        val target = when {
          velocity < -FLING_THRESHOLD -> -width
          velocity > FLING_THRESHOLD -> 0f
          drawer.translationX > -width / 2f -> 0f
          else -> -width
        }
        isOpen = target == 0f
        spring.setStartVelocity(velocity)
        spring.animateToFinalPosition(target)
        return true
      }
    }
    return false
  }

  private fun updateScrim(translationX: Float) {
    val width = drawer.width
    if (width == 0) return
    val openness = ((translationX + width) / width.toFloat()).coerceIn(0f, 1f)
    scrim.alpha = openness * SCRIM_MAX_ALPHA
    scrim.isVisible = openness > 0f
  }

  private fun releaseTracker() {
    velocityTracker?.recycle()
    velocityTracker = null
  }

  companion object {
    private const val SCRIM_MAX_ALPHA = 0.55f
    private const val FLING_THRESHOLD = 800f
    private const val VELOCITY_UNITS = 1000
  }
}
