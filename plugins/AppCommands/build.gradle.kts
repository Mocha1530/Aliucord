version = "1.0.1"
description = "Slash, message and user commands in one plugin."

aliucord {
    changelog.set(
        """
        # 1.0.1
        * Auto Updater Test

        # 1.0.0
        * Initial release
        * Includes a fix so slash commands from apps show up and run
        * Run message commands from the Apps option when you long-press a message
        * Run user commands from the Apps option in the user actions menu
        * Message and user command menus include app search
        * Turn slash, message and user commands on or off in the plugin settings
        * Turn off the matching feature if another plugin provides it
        * Restart Aliucord after installing or updating, or changing the slash command setting
        """.trimIndent(),
    )
    deploy.set(false)
}
