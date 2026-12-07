package com.winterhome.launcher.apps

import android.content.ComponentName
import android.graphics.Bitmap

/** One launchable app entry. [icon] is pre-rendered to a bitmap. */
data class AppInfo(
    val component: ComponentName,
    val label: String,
    val icon: Bitmap
) {
    /** Stable identifier used for saving the layout. */
    val key: String get() = component.flattenToString()
    val packageName: String get() = component.packageName
}
