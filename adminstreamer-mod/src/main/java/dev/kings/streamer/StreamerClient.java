package dev.kings.streamer;

import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;

/**
 * Admin Streamer: a client-side mod. While it is on, messages that servers send to ops
 * (command feedback, staff alerts ...) are dropped before they reach your chat window.
 * Player chat and action bar text are never touched. You stay op; the server is not told anything.
 */
public class StreamerClient implements ClientModInitializer {
    private static Config config;

    @Override
    public void onInitializeClient() {
        config = Config.load(FabricLoader.getInstance().getConfigDir().resolve("adminstreamer.json"));

        // false = the message is dropped
        ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> {
            if (!config.enabled || overlay) return true;   // action bar text always shows
            if (config.blocks(message.getString())) {
                config.hidden++;
                return false;
            }
            return true;
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) -> dispatcher.register(
                ClientCommands.literal("adminstreamer")
                        .executes(c -> set(c, !config.enabled))
                        .then(ClientCommands.literal("on").executes(c -> set(c, true)))
                        .then(ClientCommands.literal("off").executes(c -> set(c, false)))
                        .then(ClientCommands.literal("status").executes(StreamerClient::status))
                        .then(ClientCommands.literal("reload").executes(StreamerClient::reload))));
    }

    private static int set(CommandContext<FabricClientCommandSource> c, boolean on) {
        config.enabled = on;
        config.save();
        c.getSource().sendFeedback(Component.literal(on
                ? "Streamer mode ON. Op and command messages are hidden from your chat. (/adminstreamer off to show them again)"
                : "Streamer mode OFF. You see everything again."));
        return 1;
    }

    private static int status(CommandContext<FabricClientCommandSource> c) {
        c.getSource().sendFeedback(Component.literal("Streamer mode is " + (config.enabled ? "ON" : "OFF")
                + " (" + config.mode + "). Hidden so far this session: " + config.hidden));
        return 1;
    }

    private static int reload(CommandContext<FabricClientCommandSource> c) {
        config = Config.load(FabricLoader.getInstance().getConfigDir().resolve("adminstreamer.json"));
        c.getSource().sendFeedback(Component.literal("Reloaded config/adminstreamer.json (" + config.patterns.size() + " patterns)."));
        for (String bad : config.badPatterns) c.getSource().sendError(Component.literal("Bad pattern skipped: " + bad));
        return 1;
    }
}
