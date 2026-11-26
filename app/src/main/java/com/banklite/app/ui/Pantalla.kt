package com.banklite.app.ui

import android.app.Activity
import android.view.WindowManager
import com.banklite.app.BuildConfig

fun protegerPantalla(activity: Activity) {
    if (!BuildConfig.DEBUG) {
        activity.window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
    }
}
