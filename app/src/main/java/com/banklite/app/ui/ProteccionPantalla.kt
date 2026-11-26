package com.banklite.app.ui

import android.app.Activity
import android.view.WindowManager
import com.banklite.app.BuildConfig

fun Activity.protegerPantalla() {
    if (!BuildConfig.DEBUG) {
        window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
    }
}
