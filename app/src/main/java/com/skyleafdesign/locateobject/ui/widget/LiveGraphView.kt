package com.skyleafdesign.locateobject.ui.widget

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View
import com.skyleafdesign.locateobject.domain.GraphPoint

class LiveGraphView @JvmOverloads constructor(
  context: Context,
  attrs: AttributeSet? = null
) : View(context, attrs) {

  private var points: List<GraphPoint> = emptyList()
  private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    strokeWidth = 4f
    style = Paint.Style.STROKE
  }

  fun submitPoints(newPoints: List<GraphPoint>) {
    points = newPoints
    invalidate()
  }

  override fun onDraw(canvas: Canvas) {
    super.onDraw(canvas)
    if (points.size < 2) return

    val path = Path()
    val maxValue = 1f
    val minValue = 0f

    points.forEachIndexed { index, point ->
      val x = index * width.toFloat() / points.lastIndex
      val normalized = (point.confidence - minValue) / (maxValue - minValue)
      val y = height - normalized * height

      if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }

    canvas.drawPath(path, linePaint)
  }
}
