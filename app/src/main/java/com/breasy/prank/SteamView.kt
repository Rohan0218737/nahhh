package com.breasy.prank

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator
import kotlin.math.PI
import kotlin.math.sin

class SteamView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private var phase = 0f
    private val plumePath = Path()
    private val wispPath = Path()

    private val plumePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        maskFilter = BlurMaskFilter(14f, BlurMaskFilter.Blur.NORMAL)
    }

    private val wispPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        maskFilter = BlurMaskFilter(8f, BlurMaskFilter.Blur.NORMAL)
        color = Color.argb(34, 155, 195, 232)
    }

    private val animator = ValueAnimator.ofFloat(0f, (2.0 * PI).toFloat()).apply {
        duration = 3600L
        repeatCount = ValueAnimator.INFINITE
        interpolator = LinearInterpolator()
        addUpdateListener {
            phase = it.animatedValue as Float
            invalidate()
        }
    }

    init {
        setLayerType(LAYER_TYPE_SOFTWARE, null)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (!animator.isStarted) animator.start()
    }

    override fun onDetachedFromWindow() {
        animator.cancel()
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (width == 0 || height == 0) return

        // Origine esatta sopra la tazzina bianca in mano al ragazzo
        val cupX = width * 0.495f
        val cupY = height * 0.415f
        val topX = width * 0.77f
        val topY = height * 0.11f

        val wave1 = sin(phase.toDouble()).toFloat() * (width * 0.022f)
        val wave2 = sin((phase + 1.6).toDouble()).toFloat() * (width * 0.018f)

        plumePaint.shader = LinearGradient(
            cupX, cupY, topX, topY,
            intArrayOf(
                Color.argb(46, 145, 188, 228),
                Color.argb(32, 130, 175, 220),
                Color.argb(0, 130, 175, 220)
            ),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP
        )

        plumePath.reset()
        plumePath.moveTo(cupX - width * 0.025f, cupY)
        plumePath.cubicTo(
            cupX + width * 0.02f + wave1,
            cupY - height * 0.11f,
            topX - width * 0.14f - wave2,
            topY + height * 0.13f,
            topX - width * 0.05f + wave1,
            topY
        )
        plumePath.cubicTo(
            topX + width * 0.06f + wave2,
            topY + height * 0.03f,
            topX + width * 0.02f - wave1,
            topY + height * 0.16f,
            cupX + width * 0.035f,
            cupY + height * 0.01f
        )
        plumePath.close()
        canvas.drawPath(plumePath, plumePaint)

        wispPaint.strokeWidth = width * 0.026f
        wispPath.reset()
        wispPath.moveTo(cupX + width * 0.005f, cupY - height * 0.01f)
        wispPath.cubicTo(
            cupX + width * 0.06f - wave2,
            cupY - height * 0.12f,
            topX - width * 0.11f + wave1,
            topY + height * 0.10f,
            topX + wave2,
            topY + height * 0.02f
        )
        canvas.drawPath(wispPath, wispPaint)
    }
}
