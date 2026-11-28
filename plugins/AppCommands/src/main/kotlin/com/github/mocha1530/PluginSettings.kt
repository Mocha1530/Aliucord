package com.github.mocha1530

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import com.aliucord.Utils
import com.aliucord.api.SettingsAPI
import com.aliucord.fragments.ConfirmDialog
import com.aliucord.widgets.BottomSheet
import com.discord.views.CheckedSetting
import kotlin.system.exitProcess

class PluginSettings(private val settings: SettingsAPI) : BottomSheet() {
    override fun onViewCreated(view: View, bundle: Bundle?) {
        super.onViewCreated(view, bundle)

        addSwitch("slashCommands", "Slash commands", "Requires a restart")
        addSwitch("messageCommands", "Message commands", "Apps in the message menu")
        addSwitch("userCommands", "User commands", "Apps in the user menu")
    }

    private fun addSwitch(key: String, title: String, subtitle: String) {
        val switch = Utils.createCheckedSetting(
            requireContext(),
            CheckedSetting.ViewType.SWITCH,
            title,
            subtitle,
        )
        switch.isChecked = settings.getBool(key, true)
        switch.setOnCheckedListener { checked ->
            settings.setBool(key, checked)
            if (key == "slashCommands") promptRestart()
        }
        addView(switch)
    }

    private fun promptRestart() {
        ConfirmDialog()
            .setTitle("Restart required")
            .setDescription("Restart Aliucord now to apply this change?")
            .setOnOkListener { restart(it.context) }
            .show(Utils.appActivity.supportFragmentManager, "AppCommands restart")
    }

    private fun restart(context: Context) {
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
        Utils.appActivity.startActivity(Intent.makeRestartActivityTask(intent!!.component))
        exitProcess(0)
    }
}
