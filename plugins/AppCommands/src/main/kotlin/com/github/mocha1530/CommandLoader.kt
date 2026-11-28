package com.github.mocha1530

import com.aliucord.Http
import com.discord.stores.StoreApplicationInteractions
import com.discord.stores.StoreStream
import com.discord.utilities.SnowflakeUtils
import com.discord.utilities.rest.RestAPI
import org.json.JSONObject

data class CommandInfo(val raw: JSONObject, val appName: String)

// CC: yutaplug's MessageApps
object CommandLoader {
    // type: 1 = slash, 2 = user, 3 = message
    fun load(guildId: Long, channelId: Long, type: Int): List<CommandInfo> {
        val routes = mutableListOf("/users/@me/application-command-index")

        if (guildId != 0L) {
            routes.add("/guilds/$guildId/application-command-index")
        } else {
            val channel = StoreStream.getChannels().getChannel(channelId)
            val hasApps = channel?.D() == 3 ||
                channel?.z()?.any { it.e() == true } == true
            if (hasApps) routes.add("/channels/$channelId/application-command-index")
        }

        val result = linkedMapOf<String, CommandInfo>()
        for (route in routes) {
            val text = Http.Request.newDiscordRNRequest(route).execute().text()
            val index = JSONObject(text)

            val appNames = mutableMapOf<String, String>()
            val apps = index.getJSONArray("applications")
            for (i in 0 until apps.length()) {
                val app = apps.getJSONObject(i)
                appNames[app.getString("id")] = app.optString("name")
            }

            val commands = index.getJSONArray("application_commands")
            for (i in 0 until commands.length()) {
                val command = commands.getJSONObject(i)
                if (command.optInt("type", 1) != type) continue
                val appName = appNames[command.getString("application_id")] ?: "Unknown app"
                result[command.getString("id")] = CommandInfo(command, appName)
            }
        }
        return result.values.toList()
    }

    fun execute(guildId: Long, channelId: Long, targetId: Long, command: CommandInfo) {
        val session = StoreApplicationInteractions
            .`access$getSessionId$p`(StoreStream.getInteractions())
        val token = RestAPI.AppHeadersProvider.INSTANCE.authToken
        val raw = command.raw

        val data = JSONObject()
            .put("id", raw.getString("id"))
            .put("version", raw.getString("version"))
            .put("name", raw.getString("name"))
            .put("type", raw.getInt("type"))
            .put("target_id", targetId.toString())
            .put("application_command", raw)

        val payload = JSONObject()
            .put("type", 2) // 2 = run an application command
            .put("application_id", raw.getString("application_id"))
            .put("channel_id", channelId.toString())
            .put("session_id", session)
            .put("nonce", SnowflakeUtils.fromTimestamp(System.currentTimeMillis()).toString())
            .put("data", data)
        if (guildId != 0L) payload.put("guild_id", guildId.toString())

        Http.Request.newDiscordRequest("/interactions", "POST").use { request ->
            request.setHeader("Authorization", token!!)
            request.setHeader("Content-Type", "application/json")
            request.executeWithBody(payload.toString()).use { response ->
                if (!response.ok()) {
                    throw IllegalStateException("HTTP ${response.statusCode}")
                }
            }
        }
    }
}
