package com.skyleafdesign.locateobject.ui.widget

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.util.TypedValue
import android.view.View
import com.skyleafdesign.locateobject.domain.GraphPoint

class LiveGraphView @JvmOverloads constructor(
  context: Context,
  attrs: AttributeSet? = null
) : View(context, attrs) {

  private var points: List<GraphPoint> = emptyList()
  private var currentReading: Float = 0f
  private var currentConfidence: Float = 0f
  private var currentUnits: String = ""

  private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    strokeWidth = dp(2f)
    style = Paint.Style.STROKE
  }

  private val indicatorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = INDICATOR_COLOR
    strokeWidth = dp(1.5f)
    style = Paint.Style.STROKE
  }

  private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = INDICATOR_COLOR
    textSize = sp(14f)
    textAlign = Paint.Align.RIGHT
  }

  fun submitPoints(newPoints: List<GraphPoint>) {
    points = newPoints
    invalidate()
  }

  fun setCurrentReading(value: Float, confidence: Float, units: String) {
    currentReading = value
    currentConfidence = confidence
    currentUnits = units
    invalidate()
  }

  override fun onDraw(canvas: Canvas) {
    super.onDraw(canvas)
    drawGraph(canvas)
    drawIndicator(canvas)
  }

  private fun drawGraph(canvas: Canvas) {
    if (points.size < 2) return

    val path = Path()
    points.forEachIndexed { index, point ->
      val x = index * width.toFloat() / points.lastIndex
      val y = height - point.confidence.coerceIn(0f, 1f) * height
      if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    canvas.drawPath(path, linePaint)
  }

  private fun drawIndicator(canvas: Canvas) {
    if (points.isEmpty() || currentUnits.isEmpty()) return

    val y = height - currentConfidence.coerceIn(0f, 1f) * height
    canvas.drawLine(0f, y, width.toFloat(), y, indicatorPaint)

    val padding = dp(8f)
    val text = "%.1f %s".format(currentReading, currentUnits)
    val labelY = if (y - padding >= labelPaint.textSize) {
      y - padding
    } else {
      y + labelPaint.textSize + padding
    }
    canvas.drawText(text, width.toFloat() - padding, labelY, labelPaint)
  }

  private fun dp(value: Float): Float =
    TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, resources.displayMetrics)

  private fun sp(value: Float): Float =
    TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, value, resources.displayMetrics)

  companion object {
    private val INDICATOR_COLOR = Color.parseColor("#FF5722")
  }
}
