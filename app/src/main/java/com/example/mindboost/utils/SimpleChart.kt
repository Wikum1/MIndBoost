package com.example.mindboost.utils

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View

/**
 * Simple custom chart implementation without external dependencies
 * This provides basic charting functionality for mood trends
 */
class SimpleChart @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    
    private var dataPoints: List<Float> = emptyList()
    private var maxValue: Float = 10f
    private var minValue: Float = 0f
    
    init {
        setupPaints()
    }
    
    private fun setupPaints() {
        backgroundPaint.color = Color.parseColor("#F5F5F5")
        backgroundPaint.style = Paint.Style.FILL
        
        paint.color = Color.parseColor("#2196F3")
        paint.strokeWidth = 4f
        paint.style = Paint.Style.STROKE
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeJoin = Paint.Join.ROUND
        
        textPaint.color = Color.parseColor("#666666")
        textPaint.textSize = 24f
        textPaint.textAlign = Paint.Align.CENTER
    }
    
    fun setData(data: List<Float>, max: Float = 10f, min: Float = 0f) {
        dataPoints = data
        maxValue = max
        minValue = min
        invalidate()
    }
    
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        
        if (dataPoints.isEmpty()) {
            drawEmptyState(canvas)
            return
        }
        
        val width = width.toFloat()
        val height = height.toFloat()
        val padding = 40f
        
        // Draw background
        canvas.drawRect(0f, 0f, width, height, backgroundPaint)
        
        // Draw chart area
        val chartWidth = width - 2 * padding
        val chartHeight = height - 2 * padding
        val chartLeft = padding
        val chartTop = padding
        val chartRight = width - padding
        val chartBottom = height - padding
        
        // Draw grid lines
        drawGridLines(canvas, chartLeft, chartTop, chartRight, chartBottom)
        
        // Draw data line
        drawDataLine(canvas, chartLeft, chartTop, chartRight, chartBottom)
        
        // Draw data points
        drawDataPoints(canvas, chartLeft, chartTop, chartRight, chartBottom)
        
        // Draw labels
        drawLabels(canvas, chartLeft, chartTop, chartRight, chartBottom)
    }
    
    private fun drawEmptyState(canvas: Canvas) {
        val centerX = width / 2f
        val centerY = height / 2f
        
        textPaint.textSize = 32f
        textPaint.color = Color.parseColor("#999999")
        canvas.drawText("No data available", centerX, centerY, textPaint)
    }
    
    private fun drawGridLines(canvas: Canvas, left: Float, top: Float, right: Float, bottom: Float) {
        val gridPaint = Paint().apply {
            color = Color.parseColor("#E0E0E0")
            strokeWidth = 1f
        }
        
        // Horizontal grid lines
        for (i in 0..4) {
            val y = top + (bottom - top) * i / 4
            canvas.drawLine(left, y, right, y, gridPaint)
        }
        
        // Vertical grid lines
        for (i in 0..4) {
            val x = left + (right - left) * i / 4
            canvas.drawLine(x, top, x, bottom, gridPaint)
        }
    }
    
    private fun drawDataLine(canvas: Canvas, left: Float, top: Float, right: Float, bottom: Float) {
        if (dataPoints.size < 2) return
        
        val path = Path()
        val stepX = (right - left) / (dataPoints.size - 1)
        
        for (i in dataPoints.indices) {
            val x = left + i * stepX
            val normalizedValue = (dataPoints[i] - minValue) / (maxValue - minValue)
            val y = bottom - (bottom - top) * normalizedValue
            
            if (i == 0) {
                path.moveTo(x, y)
            } else {
                path.lineTo(x, y)
            }
        }
        
        canvas.drawPath(path, paint)
    }
    
    private fun drawDataPoints(canvas: Canvas, left: Float, top: Float, right: Float, bottom: Float) {
        val pointPaint = Paint().apply {
            color = Color.parseColor("#2196F3")
            style = Paint.Style.FILL
        }
        
        val stepX = (right - left) / (dataPoints.size - 1)
        
        for (i in dataPoints.indices) {
            val x = left + i * stepX
            val normalizedValue = (dataPoints[i] - minValue) / (maxValue - minValue)
            val y = bottom - (bottom - top) * normalizedValue
            
            canvas.drawCircle(x, y, 8f, pointPaint)
        }
    }
    
    private fun drawLabels(canvas: Canvas, left: Float, top: Float, right: Float, bottom: Float) {
        textPaint.textSize = 20f
        textPaint.color = Color.parseColor("#666666")
        
        // Y-axis labels
        for (i in 0..4) {
            val value = minValue + (maxValue - minValue) * (4 - i) / 4
            val y = top + (bottom - top) * i / 4
            canvas.drawText(value.toInt().toString(), left - 20, y + 6, textPaint)
        }
        
        // X-axis labels (if we have enough data points)
        if (dataPoints.size > 1) {
            val stepX = (right - left) / (dataPoints.size - 1)
            for (i in dataPoints.indices step maxOf(1, dataPoints.size / 5)) {
                val x = left + i * stepX
                canvas.drawText("Day ${i + 1}", x, bottom + 30, textPaint)
            }
        }
    }
}

