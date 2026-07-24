package com.neoapps.skijahorina.common

import android.widget.ImageView

object IconLiftSetter {

    fun displayImage(type: String, name: String = "", view: ImageView) {
        view.setImageResource(LiftTypeSupport.iconRes(type, name))
    }

    fun displayName(type: String, name: String = ""): Int = LiftTypeSupport.displayNameRes(type, name)
}
