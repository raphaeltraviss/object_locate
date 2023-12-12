package com.skyleafdesign.locateobject.ui.widget

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.View
import android.widget.FrameLayout
import androidx.core.view.doOnLayout
import androidx.core.view.isVisible
import androidx.dynamicanimation.animation.DynamicAnimation
import androidx.dynamicanimation.animation.SpringAnimation
import androidx.dynamicanimation.animation.SpringForce
import com.skyleafdesign.locateobject.R

class SpringDrawerLayout @JvmOverloads constructor(
  context: Context,
  attrs: AttributeSet? = null
) : FrameLayout(context, attrs) {

  private lateinit var drawer: View
  private lateinit var scrim: View

  var isOpen: Boolean = false
    private set

  private val spring: SpringAnimation by lazy {
    SpringAnimation(drawer, DynamicAnimation.TRANSLATION_X).apply {
      spring = SpringForce().apply {
        dampingRatio = SpringForce.DAMPING_RATIO_MEDIUM_BOUNCY
        stiffness = SpringForce.STIFFNESS_LOW
      }
      addUpdateListener { _, value, _ ->
        val width = drawer.width
        if (width == 0) return@addUpdateListener
        val openness = ((value + width) / width.toFloat()).coerceIn(0f, 1f)
        scrim.alpha = openness * SCRIM_MAX_ALPHA
        scrim.isVisible = openness > 0f
      }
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
    spring.animateToFinalPosition(0f)
  }

  fun close() {
    isOpen = false
    spring.cancel()
    spring.animateToFinalPosition(-drawer.width.toFloat())
  }

  fun toggle() = if (isOpen) close() else open()

  companion object {
    private const val SCRIM_MAX_ALPHA = 0.55f
  }
}
