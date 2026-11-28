package com.github.mocha

import android.content.Context
import com.aliucord.Utils
import com.aliucord.annotations.AliucordPlugin
import com.aliucord.entities.Plugin

@AliucordPlugin
class AppCommands : Plugin() {
    override fun start(context: Context) {
        Utils.showToast("AppCommands loaded!")
    }

    override fun stop(context: Context) {
        patcher.unpatchAll()
    }
}
