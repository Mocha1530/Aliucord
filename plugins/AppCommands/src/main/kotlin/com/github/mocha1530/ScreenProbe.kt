package com.github.mocha1530

import androidx.fragment.app.Fragment
import com.aliucord.Logger
import com.aliucord.Utils
import com.discord.stores.StoreStream

// Temporary: delete after we compare the two paths
internal object ScreenProbe {
    fun log(menuChannelId: Long) {
        val logger = Logger("AppCommands")
        try {
            val selected = StoreStream.getChannelsSelected().selectedChannel
            val lines = mutableListOf(
                "SCREEN menu=$menuChannelId selected=${selected?.k()}",
                "activity=${Utils.appActivity.javaClass.name}",
            )
            Utils.appActivity.supportFragmentManager.fragments.forEach { add(it, 0, lines) }
            logger.info(lines.joinToString("\n"))
        } catch (e: Throwable) {
            logger.error("Screen probe failed", e)
        }
    }

    private fun add(fragment: Fragment, depth: Int, lines: MutableList<String>) {
        lines.add(
            "$depth ${fragment.javaClass.name} resumed=${fragment.isResumed} " +
                "hidden=${fragment.isHidden} shown=${fragment.view?.isShown}",
        )
        if (fragment.isAdded) {
            fragment.childFragmentManager.fragments.forEach { add(it, depth + 1, lines) }
        }
    }
}
