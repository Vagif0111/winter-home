package com.winterhome.launcher.apps

import android.content.Context
import android.content.Intent

class AppRepository(private val context: Context) {

    fun loadApps(): List<AppInfo> {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        return context.packageManager
            .queryIntentActivities(intent, 0)
            .mapNotNull { resolveInfo ->
                val activityInfo = resolveInfo.activityInfo
                    ?: return@mapNotNull null

                val component = android.content.ComponentName(
                    activityInfo.packageName,
                    activityInfo.name
                )

                AppInfo(
                    component = component,
                    label = resolveInfo.loadLabel(context.packageManager).toString(),
                    icon = resolveInfo.loadIcon(context.packageManager)
                        .let { drawable ->
                            val bitmap = android.graphics.Bitmap.createBitmap(
                                96,
                                96,
                                android.graphics.Bitmap.Config.ARGB_8888
                            )
                            val canvas = android.graphics.Canvas(bitmap)
                            drawable.setBounds(0, 0, 96, 96)
                            drawable.draw(canvas)
                            bitmap
                        }
                )
            }
            .sortedBy { it.label.lowercase() }
    }
}
