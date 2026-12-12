ADMIN STREAMER (Fabric client mod for Minecraft 26.1)

What it does
  Hides the messages servers send to ops (command feedback like "[Steve: Gave 1 Diamond]",
  staff alerts, op/deop notices) from YOUR chat only. Works on any server - nothing is installed on the server.
  Player chat and action bar text are never hidden.

Commands (client side, typed in game)
  /adminstreamer          turn on / off
  /adminstreamer on|off|status|reload
  Edit config/adminstreamer.json to add your own patterns (Java regex) or set mode to PLAYER_CHAT_ONLY.

Install the finished jar
  Put adminstreamer-1.0.0.jar in your .minecraft/mods folder together with Fabric Loader and Fabric API.

Build the jar (no installs needed)
  1. Make a new GitHub repository and upload every file in this folder (keep the .github folder).
  2. Open the Actions tab. The "build" run starts by itself.
  3. When it turns green, open it and download "adminstreamer-jar" at the bottom. Unzip it: that is the mod.

If the build fails with "could not find ..." for a version
  Open https://fabricmc.net/develop, choose your exact Minecraft version, and copy
  the loader, loom and Fabric API numbers into gradle.properties. Commit, and it rebuilds.
