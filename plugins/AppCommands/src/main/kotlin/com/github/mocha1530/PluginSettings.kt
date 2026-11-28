package com.github.mocha1530

import android.os.Bundle
import android.view.View
import com.aliucord.Utils
import com.aliucord.api.SettingsAPI
import com.aliucord.widgets.BottomSheet
import com.discord.views.CheckedSetting

class PluginSettings(private val settings: SettingsAPI) : BottomSheet() {
    override fun onViewCreated(view: View, bundle: Bundle?) {
        super.onViewCreated(view, bundle)

        addSwitch("slashCommands", "Slash commands", "Restart Aliucord to apply")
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
            if (key == "slashCommands") Utils.showToast("Restart Aliucord to apply")
        }
        addView(switch)
    }
}
