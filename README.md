# Crystal Macro (Minecraft 26.2, Fabric) - not yet compiled or tested

Needs JDK 25 and Gradle 9.5.1. No Gradle wrapper is included.

    gradle runClient    # test
    gradle build        # jar in build/libs

K: menu. V: macro (hold by default). Turn the macro ON in the menu first.
By default, "Allow all servers" is ON, so the client-side macro can be used in multiplayer
worlds without adding each server address to a whitelist. Toggle it in the K menu.
When OFF, the mod falls back to the exact-address "allowedServers" list in
config/crystalmacro.json. This changes only the mod's local client-side gate; it does not
override server rules, permissions, or anti-cheat checks.
