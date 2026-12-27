package com.frogyfyy.giveaway;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public final class FrogyGiveawayClient implements ClientModInitializer {
    private boolean bWasDown = false;
    private boolean openRequested = false;

    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommandManager.literal("win")
                .executes(context -> { PlayerStats.win(); return 1; })
            )
        );
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommandManager.literal("lose")
                .executes(context -> { PlayerStats.lose(); return 1; })
            )
        );
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommandManager.literal("frogy")
                .executes(context -> {
                    openRequested = true;
                    return 1;
                })
            )
        );

        // Global B hotkey: open/close the panel without title-bar controls.
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.getWindow() == null) return;
            if (openRequested && client.screen == null) {
                openRequested = false;
                client.setScreen(new GiveawayScreen());
            }
            boolean down = GLFW.glfwGetKey(client.getWindow().handle(), GLFW.GLFW_KEY_B) == GLFW.GLFW_PRESS;
            if (down && !bWasDown) {
                if (client.screen instanceof GiveawayScreen) {
                    client.setScreen(null);
                } else if (client.screen == null) {
                    client.setScreen(new GiveawayScreen());
                }
            }
            bWasDown = down;
        });
    }
}
