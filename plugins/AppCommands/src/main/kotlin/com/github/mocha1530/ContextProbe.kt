package com.github.mocha1530

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import b.a.a.d.a as UserActionsDialog
import com.aliucord.Logger
import com.aliucord.api.PatcherAPI
import com.aliucord.patcher.Hook
import com.aliucord.patcher.after
import com.discord.stores.StoreStream
import java.lang.reflect.Modifier

// Temporary: delete once the channel is fixed
internal object ContextProbe {
    fun run(patcher: PatcherAPI, logger: Logger) {
        // The user actions menu
        patcher.after<UserActionsDialog>("onViewBound", View::class.java) {
            try {
                val dialog = it.thisObject as UserActionsDialog
                val selected = StoreStream.getChannelsSelected().selectedChannel
                logger.info("MENU selected channel=${selected?.k()} guild=${selected?.i()}")
                logger.info("MENU arguments: ${describe((it.thisObject as? Fragment)?.arguments)}")
                logger.info("MENU state: ${fields(dialog.h())}")
            } catch (e: Throwable) {
                logger.error("Menu probe failed", e)
            }
        }

        // The profile popup (class name not confirmed yet)
        try {
            val sheet = Class.forName("com.discord.widgets.user.usersheet.WidgetUserSheet")
            patcher.patch(
                sheet.getDeclaredMethod("onViewBound", View::class.java),
                Hook { call ->
                    try {
                        val args = (call.thisObject as? Fragment)?.arguments
                        logger.info("SHEET arguments: ${describe(args)}")
                    } catch (e: Throwable) {
                        logger.error("Sheet probe failed", e)
                    }
                },
            )
        } catch (e: Throwable) {
            logger.error("Could not hook the profile popup", e)
        }
    }

    // Shows numbers and true/false values; hides everything else
    private fun safe(value: Any?): String = when (value) {
        null -> "null"
        is Number, is Boolean -> value.toString()
        else -> "<${value.javaClass.name}>"
    }

    private fun describe(bundle: Bundle?): String {
        if (bundle == null) return "none"
        return bundle.keySet().joinToString { "$it=${safe(bundle.get(it))}" }
    }

    private fun fields(target: Any?): String {
        if (target == null) return "null"
        val lines = mutableListOf(target.javaClass.name)
        target.javaClass.declaredFields.forEach { field ->
            if (!Modifier.isStatic(field.modifiers)) {
                field.isAccessible = true
                lines.add("${field.name} (${field.type.name}) = ${safe(field.get(target))}")
            }
        }
        return lines.joinToString("\n")
    }
}
