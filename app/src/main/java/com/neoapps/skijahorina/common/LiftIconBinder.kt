package com.neoapps.skijahorina.common

import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.core.content.ContextCompat

object LiftIconBinder {

    fun bind(type: String, name: String, container: View, icon: ImageView) {
        icon.setImageResource(LiftTypeSupport.iconRes(type, name))
        container.setBackgroundResource(LiftTypeSupport.backgroundRes(type, name))
        icon.setColorFilter(ContextCompat.getColor(icon.context, LiftTypeSupport.tintRes(type, name)))

        (icon.layoutParams as? FrameLayout.LayoutParams)?.let { params ->
            val size = (40 * icon.context.resources.displayMetrics.density).toInt()
            params.width = size
            params.height = size
            icon.layoutParams = params
        }
    }
}
