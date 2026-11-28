package com.github.mocha1530

import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import b.a.a.d.a as UserActionsDialog
import com.aliucord.Utils
import com.aliucord.api.PatcherAPI
import com.aliucord.patcher.after
import com.discord.stores.StoreStream
import com.discord.utilities.color.ColorCompat
import com.lytefast.flexinput.R

private const val ROW_TAG = "AppCommands:userApps"

// Menu hook based on the IgnoreFeature plugin
internal fun AppCommands.patchUserMenu(patcher: PatcherAPI) {
    patcher.after<UserActionsDialog>("onViewBound", View::class.java) {
        val dialog = it.thisObject as UserActionsDialog
        val list: LinearLayout = dialog.g().a

        val row = list.findViewWithTag<TextView>(ROW_TAG)
            ?: TextView(list.context, null, 0, R.i.UiKit_ListItem_Icon).also { view ->
                view.tag = ROW_TAG
                view.text = "Apps"
                val icon = ContextCompat.getDrawable(
                    list.context,
                    Utils.getResId("ic_slash_command_24dp", "drawable"),
                )?.mutate()
                icon?.setTint(
                    ColorCompat.getThemedColor(
                        list.context,
                        Utils.getResId("colorInteractiveNormal", "attr"),
                    ),
                )
                val arrow = ContextCompat.getDrawable(
                    list.context,
                    Utils.getResId("exo_ic_chevron_right", "drawable"),
                )
                view.setCompoundDrawablesRelativeWithIntrinsicBounds(icon, null, arrow, null)
                list.addView(view)
                rows.add(view)
            }

        row.setOnClickListener {
            if (!active) return@setOnClickListener
            val channel = StoreStream.getChannelsSelected().selectedChannel
            if (channel == null) {
                Utils.showToast("Open a server channel or DM first")
                return@setOnClickListener
            }
            val userId = dialog.h().l
            val page = AppsPage(this, MessageTarget(channel.k(), channel.i(), userId, 2))
            register(page)
            Utils.openPageWithProxy(list.context, page)
            dialog.dismiss()
        }
    }
}
