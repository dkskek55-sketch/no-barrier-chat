package com.example.translator.mixins;

import com.example.translator.TranslatorConfigScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import org.lwjgl.input.Keyboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MixinMinecraftTick {
    @Shadow public Screen screen;
    private boolean keyPWasDown = false;

    @Inject(method = "public", at = @At("HEAD"))
    private void onClientTick(CallbackInfo ci) {
        if (this.screen == null && Keyboard.isKeyDown(Keyboard.KEY_P)) {
            if (!keyPWasDown) {
                keyPWasDown = true;
                Minecraft.getInstance().openScreen(new TranslatorConfigScreen(null));
            }
        } else {
            keyPWasDown = false;
        }
    }
}
