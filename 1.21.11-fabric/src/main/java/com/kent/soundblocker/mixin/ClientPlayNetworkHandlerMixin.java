package com.kent.soundblocker.mixin;

import com.kent.soundblocker.SoundBlockerConfig;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public class ClientPlayNetworkHandlerMixin {

    @Inject(method = "onPlaySound", at = @At("HEAD"), cancellable = true)
    private void soundblocker$onPlaySound(PlaySoundS2CPacket packet, CallbackInfo ci) {
        if (packet != null && packet.getSound() != null) {
            // Получаем полное имя, например minecraft:entity.player.levelup
            String fullId = packet.getSound().getKey().map(k -> k.getValue().toString()).orElse("");
            
            // Отрезаем "minecraft:" для проверки короткого варианта
            String path = fullId.startsWith("minecraft:") ? fullId.substring(10) : fullId;

            if (SoundBlockerConfig.isBlocked(fullId) || SoundBlockerConfig.isBlocked(path)) {
                ci.cancel(); // Пакет уничтожен, звука не будет!
            }
        }
    }
}