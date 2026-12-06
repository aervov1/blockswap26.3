package com.example.blockswap;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class BlockSwapMod implements ClientModInitializer {
    public static KeyBinding OPEN_KEY;
    public static KeyBinding SETTINGS_KEY;
    public static KeyBinding TOGGLE_KEY;

    @Override
    public void onInitializeClient() {
        BlockSwapConfig.load();
        DonutPrices.register();

        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("blockswap", "main"));

        OPEN_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.blockswap.open", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));

        // ' (apostrophe) opens the settings screen
        SETTINGS_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.blockswap.settings", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_APOSTROPHE, category));

        // ] toggles the whole mod on/off (rebind in Controls)
        TOGGLE_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.blockswap.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_BRACKET, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_KEY.wasPressed()) {
                client.setScreen(new SwapScreen(client.currentScreen));
            }
            while (TOGGLE_KEY.wasPressed()) {
                boolean on = BlockSwapConfig.toggleEnabled();
                if (client.player != null) {
                    client.player.sendMessage(Text.literal("Block Swap: " + (on ? "ON" : "OFF")), true);
                }
            }
            while (SETTINGS_KEY.wasPressed()) {
                client.setScreen(new SettingsScreen(client.currentScreen));
            }
        });
    }
}
