package com.kent.soundblocker;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class SoundBlockerMod implements ClientModInitializer {
    public static KeyBinding toggleKey;

    private static final KeyBinding.Category CATEGORY = KeyBinding.Category.create(
        Identifier.of("soundblocker", "main")
    );

    @Override
    public void onInitializeClient() {
        SoundBlockerConfig.load();

        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.soundblocker.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_UNKNOWN,
                CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) {
                // Если в данный момент нет другого открытого экрана, открываем наше меню
                if (client.currentScreen == null) {
                    client.setScreen(new SoundBlockerConfigScreen(null));
                }
            }
        });
    }
}