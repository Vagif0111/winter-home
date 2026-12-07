package com.winterhome.launcher.ui

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import com.winterhome.launcher.apps.AppInfo

class AppGridAdapter(
    private val context: Context,
    private val apps: MutableList<AppInfo>
) : BaseAdapter() {

    override fun getCount(): Int = apps.size

    override fun getItem(position: Int): AppInfo = apps[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(
        position: Int,
        convertView: View?,
        parent: ViewGroup
    ): View {
        val cell = (convertView as? AppCellView)
            ?: AppCellView(context)

        cell.bind(getItem(position))

        return cell
    }

    fun updateApps(newApps: List<AppInfo>) {
        apps.clear()
        apps.addAll(newApps)
        notifyDataSetChanged()
    }
}
