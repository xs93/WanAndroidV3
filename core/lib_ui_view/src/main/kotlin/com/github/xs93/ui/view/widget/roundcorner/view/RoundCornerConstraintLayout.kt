package com.github.xs93.ui.view.widget.roundcorner.view

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import androidx.constraintlayout.widget.ConstraintLayout
import com.github.xs93.ui.view.widget.roundcorner.IRoundCorner
import com.github.xs93.ui.view.widget.roundcorner.RoundCornerHelper

class RoundCornerConstraintLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), IRoundCorner {

    override val roundCornerHelper = RoundCornerHelper()

    init {
        roundCornerHelper.init(context, attrs, this)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        roundCornerHelper.onSizeChanged(w, h)
    }

    override fun draw(canvas: Canvas) {
        roundCornerHelper.preDraw(canvas)
        super.draw(canvas)
        roundCornerHelper.afterDraw(canvas)
    }
}
