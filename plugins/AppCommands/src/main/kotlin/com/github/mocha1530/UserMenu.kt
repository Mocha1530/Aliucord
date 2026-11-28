package com.github.mocha1530

import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import b.a.a.d.a as UserActionsDialog
import com.aliucord.Utils
import com.aliucord.api.PatcherAPI
import com.aliucord.patcher.after
import com.discord.stores.StoreStream
import com.discord.utilities.color.ColorCompat
import com.lytefast.flexinput.R

private const val ROW_TAG = "AppCommands:userApps"
private const val EXTRA_CHANNEL_ID = "com.discord.intent.extra.EXTRA_CHANNEL_ID"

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

        // The channel the profile was opened from (0 if none)
        val arguments = (it.thisObject as? Fragment)?.arguments
        val channelId = arguments?.getLong(EXTRA_CHANNEL_ID, 0L) ?: 0L
        ScreenProbe.log(channelId)
        val channel = if (channelId != 0L) {
            StoreStream.getChannels().getChannel(channelId)
        } else {
            null
        }

        if (channel == null) {
            row.visibility = View.GONE
            row.setOnClickListener(null)
        } else {
            row.visibility = View.VISIBLE
            row.setOnClickListener {
                if (!active) return@setOnClickListener
                val userId = dialog.h().l
                val target = MessageTarget(channelId, channel.i(), userId, 2)
                val page = AppsPage(this@patchUserMenu, target)
                register(page)
                Utils.openPageWithProxy(list.context, page)
                dialog.dismiss()
            }
        }
    }
}
