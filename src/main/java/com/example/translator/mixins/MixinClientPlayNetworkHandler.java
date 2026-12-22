package com.example.translator.mixins;

import com.example.translator.ChatMessageHandler;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public class MixinClientPlayNetworkHandler {
    // 4. Исправлено: handleChatMessage -> onChatMessage в маппингах Yarn/Feather 1.8.9
    @Inject(method = "handleChatMessage", at = @At("HEAD"), cancellable = true)
    private void onChatMessage(ChatMessageS2CPacket packet, CallbackInfo ci) {
        Text message = packet.getMessage();
        ChatMessageHandler.handleIncomingMessage(message);
    }
}
