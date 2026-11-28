package com.github.mocha1530

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import com.aliucord.Utils
import com.aliucord.annotations.AliucordPlugin
import com.aliucord.entities.Plugin
import com.aliucord.patcher.Hook
import com.discord.widgets.chat.list.actions.WidgetChatListActions

@AliucordPlugin
class AppCommands : Plugin() {
    private val rowId = View.generateViewId()

    override fun start(context: Context) {
        patcher.patch(
            WidgetChatListActions::class.java.getDeclaredMethod(
                "configuredUI",
                WidgetChatListActions.Model::class.java,
            ),
            Hook { call ->
                val actions = call.thisObject as WidgetChatListActions
                val model = call.args[0] as WidgetChatListActions.Model
                val container = actions.view?.findViewById<LinearLayout>(
                    Utils.getResId("dialog_chat_actions_container", "id"),
                ) ?: return@Hook

                val row = container.findViewById<TextView>(rowId) ?: createRow(container)

                row.setOnClickListener {
                    Utils.showToast("Message ID: ${model.message.id}")
                    actions.dismiss()
                }
            },
        )
    }

    private fun createRow(container: LinearLayout): TextView {
        val template = LayoutInflater.from(container.context).inflate(
            Utils.getResId("widget_chat_list_actions", "layout"),
            null,
        ) as ViewGroup
        val row = template.findViewById<TextView>(
            Utils.getResId("dialog_chat_actions_reply", "id"),
        )
        (row.parent as ViewGroup).removeView(row)
        row.id = rowId
        row.text = "Apps"
        row.visibility = View.VISIBLE
        row.setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, 0, 0)
        container.addView(row)
        return row
    }

    override fun stop(context: Context) {
        patcher.unpatchAll()
    }
}
