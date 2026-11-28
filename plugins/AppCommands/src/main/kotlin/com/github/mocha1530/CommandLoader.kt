package com.github.mocha1530

import com.aliucord.Http
import com.discord.stores.StoreStream
import org.json.JSONObject

// CC: yutaplug's MessageApp
object CommandLoader {
    // type: 1 = slash, 2 = user, 3 = message
    fun load(guildId: Long, channelId: Long, type: Int): List<String> {
        val routes = mutableListOf("/users/@me/application-command-index")

        if (guildId != 0L) {
            routes.add("/guilds/$guildId/application-command-index")
        } else {
            // Only bot DMs and group DMs need the channel's commands
            val channel = StoreStream.getChannels().getChannel(channelId)
            val hasApps = channel?.D() == 3 ||
                channel?.z()?.any { it.e() == true } == true
            if (hasApps) routes.add("/channels/$channelId/application-command-index")
        }

        val names = linkedMapOf<String, String>()
        for (route in routes) {
            val text = Http.Request.newDiscordRNRequest(route).execute().text()
            val commands = JSONObject(text).getJSONArray("application_commands")

            for (i in 0 until commands.length()) {
                val command = commands.getJSONObject(i)
                if (command.optInt("type", 1) != type) continue
                // Using the ID as the key removes duplicates
                names[command.getString("id")] = command.getString("name")
            }
        }
        return names.values.toList()
    }
}
