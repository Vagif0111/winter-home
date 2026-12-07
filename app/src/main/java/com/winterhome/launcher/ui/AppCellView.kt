package com.winterhome.launcher.ui

import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.winterhome.launcher.apps.AppInfo

class AppCellView(context: Context) : LinearLayout(context) {

    private val iconView = ImageView(context)
    private val labelView = TextView(context)

    init {
        orientation = VERTICAL
        gravity = Gravity.CENTER
        setPadding(8, 12, 8, 12)

        iconView.layoutParams = LayoutParams(56, 56)

        labelView.apply {
            textSize = 12f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            maxLines = 2
            setPadding(0, 6, 0, 0)
        }

        addView(iconView)
        addView(
            labelView,
            LayoutParams(
                LayoutParams.MATCH_PARENT,
                LayoutParams.WRAP_CONTENT
            )
        )
    }

    fun bind(app: AppInfo) {
        iconView.setImageBitmap(app.icon)
        labelView.text = app.label
    }
}
