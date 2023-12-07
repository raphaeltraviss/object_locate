package com.skyleafdesign.locateobject.ui.widget

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View

class GraphThumbnailView @JvmOverloads constructor(
  context: Context,
  attrs: AttributeSet? = null
) : View(context, attrs) {

  private var values: List<Float> = emptyList()
  private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    strokeWidth = 2f
    style = Paint.Style.STROKE
  }

  fun submitValues(newValues: List<Float>) {
    values = newValues
    invalidate()
  }

  override fun onDraw(canvas: Canvas) {
    if (values.size < 2) return

    val path = Path()
    values.forEachIndexed { i, value ->
      val x = i * width.toFloat() / values.lastIndex
      val y = height - value.coerceIn(0f, 1f) * height

      if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }

    canvas.drawPath(path, paint)
  }
}
