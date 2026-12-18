package com.example.soundblocker;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import org.lwjgl.input.Keyboard;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Mod(modid = "soundblocker", name = "Sound Blocker", version = "3.1", clientSideOnly = true, 
     guiFactory = "com.example.soundblocker.SoundBlockerGuiFactory")
public class SoundBlockerMod {

    public static Configuration config;
    public static List<String> blockedSounds = new ArrayList<>();
    private static KeyBinding menuKey;

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        File configFile = new File(event.getModConfigurationDirectory(), "SoundBlocker.cfg");
        config = new Configuration(configFile);
        loadConfig();
    }

    @EventHandler
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(this);
        menuKey = new KeyBinding("Open Sound Blocker Menu", Keyboard.KEY_NONE, "Sound Blocker");
        ClientRegistry.registerKeyBinding(menuKey);
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        if (menuKey.isPressed() && Minecraft.getMinecraft().currentScreen == null) {
            Minecraft.getMinecraft().displayGuiScreen(new SoundBlockerGui());
        }
    }

    @SubscribeEvent
    public void onPlaySound(PlaySoundEvent event) {
        if (event.name != null && !event.name.isEmpty()) {
            for (String blocked : blockedSounds) {
                if (event.name.equals(blocked) || event.name.equals("minecraft:" + blocked)) {
                    // В 1.8.9 нет setResultSound, но поле result публичное.
                    // Устанавливаем его в null, чтобы звук не проигрывался.
                    event.result = null;
                    return;
                }
            }
        }
    }

    public static void loadConfig() {
        try {
            config.load();
            String[] sounds = config.getStringList("blockedSounds", "General", 
                new String[]{"random.bowhit", "random.successful_hit", "random.orb", "random.bow"}, 
                "List of sound IDs to block");
            blockedSounds = new ArrayList<>(Arrays.asList(sounds));
        } catch (Exception e) {
            System.err.println("[SoundBlocker] Error loading config!");
        } finally {
            if (config.hasChanged()) config.save();
        }
    }

    public static void saveConfig() {
        try {
            config.get("General", "blockedSounds", new String[0]).set(blockedSounds.toArray(new String[0]));
            config.save();
        } catch (Exception e) {
            System.err.println("[SoundBlocker] Error saving config!");
        }
    }
}