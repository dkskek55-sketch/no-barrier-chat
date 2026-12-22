package com.example.translator;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.Minecraft;
import net.minecraft.text.LiteralText;

public class SmartChatTranslator implements ClientModInitializer {
    private static SmartChatTranslator instance;
    private TranslatorConfig config;
    private TranslationService translationService;
    private SpamFilter spamFilter;

    @Override
    public void onInitializeClient() {
        instance = this;
        config = new TranslatorConfig();
        translationService = new TranslationService();
        spamFilter = new SpamFilter();
        
        Minecraft.getInstance().execute(() -> {
            // 4. Исправлено: getChat() -> getChatHud() в маппингах Yarn/Feather 1.8.9
        });
    }

    public static SmartChatTranslator getInstance() {
        return instance;
    }

    public TranslatorConfig getConfig() {
        return config;
    }

    public TranslationService getTranslationService() {
        return translationService;
    }

    public SpamFilter getSpamFilter() {
        return spamFilter;
    }
}
