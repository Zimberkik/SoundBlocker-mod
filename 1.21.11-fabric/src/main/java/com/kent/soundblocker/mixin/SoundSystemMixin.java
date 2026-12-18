package com.kent.soundblocker.mixin;

import com.kent.soundblocker.SoundBlockerConfig;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundSystem;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SoundSystem.class)
public class SoundSystemMixin {

    @Inject(method = "play(Lnet/minecraft/client/sound/SoundInstance;I)V", at = @At("HEAD"), cancellable = true)
    private void soundblocker$onPlay(SoundInstance sound, int delay, CallbackInfo ci) {
        if (sound == null || sound.getId() == null) return;

        Identifier id = sound.getId();
        String fullId = id.toString();   // например: minecraft:entity.player.levelup
        String path = id.getPath();       // например: entity.player.levelup

        if (SoundBlockerConfig.isBlocked(fullId) || SoundBlockerConfig.isBlocked(path)) {
            ci.cancel(); // звук до OpenAL не доходит
        }
    }
}