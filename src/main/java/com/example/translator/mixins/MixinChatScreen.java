package com.example.translator.mixins;

import com.example.translator.ChatMessageHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// 3. Исправлено: добавлен priority = 2147483647 для перехвата раньше других модов
@Mixin(value = ChatScreen.class, priority = 2147483647)
public class MixinChatScreen {
    // 3. Исправлено: использование @Shadow вместо прямого обращения chatScreen.chatField
    @Shadow protected TextFieldWidget chatField;

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void onKeyPressed(char typedChar, int keyCode, CallbackInfo ci) {
        if (keyCode == 28 || keyCode == 156) { // Enter
            String message = this.chatField.getText().trim();
            
            if (!message.isEmpty()) {
                if (message.equals("/translator")) {
                    Minecraft.getInstance().openScreen(
                        new com.example.translator.TranslatorConfigScreen(null)
                    );
                    ci.cancel();
                    return;
                }

                if (ChatMessageHandler.handleOutgoingMessage(message)) {
                    ci.cancel();
                    this.chatField.setText(""); Minecraft.getInstance().openScreen(null);
                }
            }
        }
    }
}
