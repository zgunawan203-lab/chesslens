package com.chesslens.app.overlay

import android.annotation.SuppressLint
import android.content.Context
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

@SuppressLint("ViewConstructor")
class OverlayView(context: Context) : FrameLayout(context) {
    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop
    private var downX = 0f
    private var downY = 0f
    private var startX = 0
    private var startY = 0
    private var dragging = false

    init {
        setBackgroundColor(0xCC000000.toInt())
        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 16, 24, 16)
        }
        val title = TextView(context).apply {
            text = "ChessLens"
            setTextColor(0xFFFFFFFF.toInt())
            textSize = 14f
        }
        val body = TextView(context).apply {
            text = "Menunggu sesi..."
            setTextColor(0xFFBBBBBB.toInt())
            textSize = 12f
        }
        root.addView(title)
        root.addView(body)
        addView(root)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val params = layoutParams as? android.view.WindowManager.LayoutParams ?: return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.rawX
                downY = event.rawY
                startX = params.x
                startY = params.y
                dragging = false
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                val dx = event.rawX - downX
                val dy = event.rawY - downY
                if (!dragging && (kotlin.math.abs(dx) > touchSlop || kotlin.math.abs(dy) > touchSlop)) {
                    dragging = true
                }
                if (dragging) {
                    params.x = startX + dx.toInt()
                    params.y = startY + dy.toInt()
                    (context.getSystemService(Context.WINDOW_SERVICE) as android.view.WindowManager)
                        .updateViewLayout(this, params)
                }
                return true
            }
            MotionEvent.ACTION_UP -> return dragging
        }
        return super.onTouchEvent(event)
    }
}
