package com.neoapps.skijahorina.main

import android.view.View
import androidx.appcompat.widget.Toolbar

/**
 * Shared toolbar helpers so fragments do not hold Activity views via findViewById lambdas.
 */
fun MainActivity.showToolbarTitle(title: CharSequence?) {
    if (!isBindingReady()) return
    val show = !title.isNullOrEmpty()
    binding.title1.text = title
    binding.title1.visibility = if (show) View.VISIBLE else View.GONE
}

fun MainActivity.hideToolbarTitle() {
    if (!isBindingReady()) return
    binding.title1.visibility = View.GONE
}

fun MainActivity.setToolbarBackContentDescription(description: String?) {
    if (!isBindingReady()) return
    binding.toolbar.navigationContentDescription = description
}

fun MainActivity.toolbarSearchView(): androidx.appcompat.widget.SearchView? {
    if (!isBindingReady()) return null
    return binding.toolbar.findViewById(com.neoapps.skijahorina.R.id.searchView2)
}

fun MainActivity.toolbar(): Toolbar? {
    if (!isBindingReady()) return null
    return binding.toolbar
}
