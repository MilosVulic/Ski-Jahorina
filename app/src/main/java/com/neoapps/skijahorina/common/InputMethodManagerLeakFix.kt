package com.neoapps.skijahorina.common

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.IBinder
import android.view.View
import android.view.inputmethod.InputMethodManager

/**
 * Detaches an Activity window from the IME singleton before recreate/destroy.
 * Prevents AppLocale-wrapped DecorView from retaining a destroyed MainActivity.
 */
object InputMethodManagerLeakFix {

    private val immFieldNames = arrayOf(
        "mCurRootView",
        "mServedView",
        "mNextServedView",
        "mServedConnecting",
    )

    fun clearForContext(context: Context) {
        context.findActivity()?.let(::clearForActivity)
    }

    fun clearForActivity(activity: Activity) {
        val imm = activity.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager ?: return
        val decorView = activity.window?.decorView ?: return
        val token = decorView.windowToken

        activity.currentFocus?.clearFocus()
        decorView.clearFocus()

        if (token != null) {
            imm.hideSoftInputFromWindow(token, 0)
            notifyWindowDismissed(imm, token)
        }

        clearImeViewFields(imm, decorView)
    }

    private fun notifyWindowDismissed(imm: InputMethodManager, token: IBinder) {
        runCatching {
            InputMethodManager::class.java
                .getMethod("windowDismissed", IBinder::class.java)
                .invoke(imm, token)
        }
    }

    private fun clearImeViewFields(imm: InputMethodManager, decorView: View) {
        for (fieldName in immFieldNames) {
            runCatching {
                val field = InputMethodManager::class.java.getDeclaredField(fieldName)
                field.isAccessible = true
                val heldView = field.get(imm) as? View ?: return@runCatching
                if (heldView === decorView || heldView.rootView === decorView) {
                    field.set(imm, null)
                }
            }
        }
    }

    private fun Context.findActivity(): Activity? {
        var ctx: Context? = this
        while (ctx is ContextWrapper) {
            if (ctx is Activity) return ctx
            ctx = ctx.baseContext
        }
        return null
    }
}
