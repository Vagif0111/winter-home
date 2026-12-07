package com.winterhome.launcher.data

import android.content.Context

class LayoutStore(context: Context) {

    private val preferences = context.getSharedPreferences(
        "winter_home_layout",
        Context.MODE_PRIVATE
    )

    fun saveLayout(keys: List<String>) {
        preferences.edit()
            .putString("app_order", keys.joinToString("|"))
            .apply()
    }

    fun loadLayout(): List<String> {
        val saved = preferences.getString("app_order", "") ?: ""

        return if (saved.isEmpty()) {
            emptyList()
        } else {
            saved.split("|")
        }
    }
}
