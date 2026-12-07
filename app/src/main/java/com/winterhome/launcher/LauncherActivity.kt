package com.winterhome.launcher

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.GridView
import android.widget.LinearLayout
import android.widget.TextView
import com.winterhome.launcher.apps.AppInfo
import com.winterhome.launcher.apps.AppRepository
import com.winterhome.launcher.apps.PackageChangeReceiver
import com.winterhome.launcher.data.LayoutStore
import com.winterhome.launcher.ui.AppGridAdapter

class LauncherActivity : Activity() {

    private lateinit var gridView: GridView
    private lateinit var adapter: AppGridAdapter
    private lateinit var repository: AppRepository
    private lateinit var layoutStore: LayoutStore

    private val apps = mutableListOf<AppInfo>()

    private val packageReceiver = PackageChangeReceiver {
        runOnUiThread {
            loadApps()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        repository = AppRepository(this)
        layoutStore = LayoutStore(this)

        createHomeScreen()
        loadApps()
    }

    private fun createHomeScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(12, 20, 36))
            setPadding(12, 24, 12, 12)
        }

        val title = TextView(this).apply {
            text = "Winter Home ❄"
            textSize = 26f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 20, 0, 28)
        }

        gridView = GridView(this).apply {
            numColumns = 4
            verticalSpacing = 16
            horizontalSpacing = 8
            stretchMode = GridView.STRETCH_COLUMN_WIDTH
        }

        adapter = AppGridAdapter(this, apps)
        gridView.adapter = adapter

        gridView.setOnItemClickListener { _, _, position, _ ->
            launchApp(adapter.getItem(position))
        }

        gridView.setOnItemLongClickListener { _, _, position, _ ->
            showAppOptions(adapter.getItem(position))
            true
        }

        root.addView(
            title,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        root.addView(
            gridView,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        setContentView(root)
    }

    private fun loadApps() {
        val loadedApps = repository.loadApps()

        val savedOrder = layoutStore.loadLayout()

        val sortedApps = if (savedOrder.isEmpty()) {
            loadedApps
        } else {
            loadedApps.sortedBy {
                val index = savedOrder.indexOf(it.key)
                if (index == -1) Int.MAX_VALUE else index
            }
        }

        adapter.updateApps(sortedApps)

        if (savedOrder.isEmpty()) {
            layoutStore.saveLayout(sortedApps.map { it.key })
        }
    }

    private fun launchApp(app: AppInfo) {
        val intent = Intent().apply {
            component = app.component
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        try {
            startActivity(intent)
        } catch (_: Exception) {
            showMessage("Uygulama açılamadı.")
        }
    }

    private fun showAppOptions(app: AppInfo) {
        val options = arrayOf(
            "Uygulamayı aç",
            "Uygulama bilgileri"
        )

        AlertDialog.Builder(this)
            .setTitle(app.label)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> launchApp(app)
                    1 -> openAppSettings(app)
                }
            }
            .show()
    }

    private fun openAppSettings(app: AppInfo) {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS
        ).apply {
            data = android.net.Uri.parse(
                "package:${app.packageName}"
            )
        }

        startActivity(intent)
    }

    private fun showMessage(message: String) {
        AlertDialog.Builder(this)
            .setMessage(message)
            .setPositiveButton("Tamam", null)
            .show()
    }

    override fun onResume() {
        super.onResume()

        val filter = android.content.IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        }

        if (android.os.Build.VERSION.SDK_INT >= 33) {
            registerReceiver(
                packageReceiver,
                filter,
                RECEIVER_NOT_EXPORTED
            )
        } else {
            @Suppress("DEPRECATION")
            registerReceiver(packageReceiver, filter)
        }

        if (::adapter.isInitialized) {
            loadApps()
        }
    }

    override fun onPause() {
        super.onPause()

        try {
            unregisterReceiver(packageReceiver)
        } catch (_: IllegalArgumentException) {
        }
    }
}
