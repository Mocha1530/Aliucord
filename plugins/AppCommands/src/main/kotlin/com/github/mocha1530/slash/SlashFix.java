/*
 * Entry point adapted from SlashCommandsFix.java (Awoocord)
 * Copyright (c) 2021 Juby210 & Vendicated
 * Licensed under the Open Software License version 3.0
 * Modified for AppCommands: moved package, no standalone plugin class or conflict dialog
 */

package com.github.mocha1530.slash;

import android.content.Context;

import com.aliucord.Logger;

import de.robv.android.xposed.XposedBridge;

public final class SlashFix {
    private SlashFix() {}

    public static void start(Context context, Logger logger) throws Throwable {
        XposedBridge.makeClassInheritable(com.discord.models.commands.Application.class);
        XposedBridge.makeClassInheritable(com.discord.models.commands.RemoteApplicationCommand.class);

        new Patches(logger).loadPatches(context);
    }
}
