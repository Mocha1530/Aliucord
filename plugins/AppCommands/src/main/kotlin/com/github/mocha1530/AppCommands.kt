package com.github.mocha1530

import android.app.AlertDialog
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

// Message menu hook adapted from yutaplug's MessageApps
@AliucordPlugin
class AppCommands : Plugin() {
    private val rowId = View.generateViewId()

    override fun start(context: Context) {
        patcher.patch(
            WidgetChatListActions::class.java.getDeclaredMethod(
                "configureUI",
                WidgetChatListActions.Model::class.java,
            ),
            Hook { call ->
                val actions = call.thisObject as WidgetChatListActions
                val model = call.args[0] as WidgetChatListActions.Model
                val container = actions.view?.findViewById<LinearLayout>(
                    Utils.getResId("dialog_chat_actions_container", "id"),
                ) ?: return@Hook

                val row = container.findViewById<TextView>(rowId)
                    ?: createRow(container)

                row.setOnClickListener {
                    val channel = model.channel ?: return@setOnClickListener
                    actions.dismiss()
                    openCommands(channel.i(), channel.k(), model.message.id, 3)
                }
            },
        )
    }

    private fun openCommands(guildId: Long, channelId: Long, targetId: Long, type: Int) {
        Utils.showToast("Loading commands...")
        Utils.threadPool.execute {
            try {
                val commands = CommandLoader.load(guildId, channelId, type)
                Utils.mainThread.post {
                    if (commands.isEmpty()) {
                        Utils.showToast("No commands found")
                    } else {
                        showPicker(commands, guildId, channelId, targetId)
                    }
                }
            } catch (e: Throwable) {
                logger.error("Failed to load commands", e)
                Utils.mainThread.post { Utils.showToast("Failed to load. Check the debug log.") }
            }
        }
    }

    private fun showPicker(
        commands: List<CommandInfo>,
        guildId: Long,
        channelId: Long,
        targetId: Long,
    ) {
        val labels: Array<CharSequence> = commands
            .map { "${it.raw.getString("name")} (${it.appName})" }
            .toTypedArray()

        AlertDialog.Builder(Utils.appActivity)
            .setTitle("Apps")
            .setItems(labels) { _, position ->
                send(commands[position], guildId, channelId, targetId)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun send(command: CommandInfo, guildId: Long, channelId: Long, targetId: Long) {
        Utils.threadPool.execute {
            val message = try {
                CommandLoader.execute(guildId, channelId, targetId, command)
                "Command sent"
            } catch (e: Throwable) {
                logger.error("Failed to run command", e)
                "Failed to send. Check the debug log."
            }
            Utils.mainThread.post { Utils.showToast(message) }
        }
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
