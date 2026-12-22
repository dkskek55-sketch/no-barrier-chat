package com.example.translator;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.LiteralText;
import net.minecraft.client.Minecraft;

public class TranslatorConfigScreen extends Screen {
    private Screen parent;
    private TranslatorConfig config;

    public TranslatorConfigScreen(Screen parent) {
        super();
        this.parent = parent;
        this.config = SmartChatTranslator.getInstance().getConfig();
    }

    @Override
    public void init() {
        int centerX = this.width / 2;
        int centerY = this.height / 2;
        int buttonWidth = 200;
        int buttonHeight = 20;
        int spacing = 25;
        int y = centerY - 75;

        this.buttons.add(new ButtonWidget(0, centerX - buttonWidth / 2, y, buttonWidth, buttonHeight, 
            "Язык перевода: " + getLanguageName(config.getTargetLanguage())));
        y += spacing;
        this.buttons.add(new ButtonWidget(1, centerX - buttonWidth / 2, y, buttonWidth, buttonHeight, 
            "Цвет перевода: " + config.getTranslationColor()));
        y += spacing;
        this.buttons.add(new ButtonWidget(2, centerX - buttonWidth / 2, y, buttonWidth, buttonHeight, 
            "Авто-перевод: " + (config.isAutoTranslate() ? "§aВКЛ" : "§cВЫКЛ")));
        y += spacing;
        this.buttons.add(new ButtonWidget(3, centerX - buttonWidth / 2, y, buttonWidth, buttonHeight, 
            "Фикс глобального чата: " + (config.isFixGlobalChat() ? "§aВКЛ" : "§cВЫКЛ")));
        y += spacing;
        this.buttons.add(new ButtonWidget(4, centerX - buttonWidth / 2, y, buttonWidth, buttonHeight, 
            "Анти-спам: " + (config.isAntiSpam() ? "§aВКЛ" : "§cВЫКЛ")));
        y += spacing;
        this.buttons.add(new ButtonWidget(5, centerX - buttonWidth / 2, y, buttonWidth, buttonHeight, 
            "§eОчистить кэш переводов"));
        y += spacing;
        this.buttons.add(new ButtonWidget(6, centerX - buttonWidth / 2, y, buttonWidth, buttonHeight, 
            "§cГотово"));
    }

    @Override
    public void render(int mouseX, int mouseY, float delta) {
        this.fillGradient(0, 0, this.width, this.height, -1072689136, -804253680);
        this.drawCenteredString(this.textRenderer, "§l§6Smart Chat Translator", this.width / 2, 20, 0xFFFFFF);
        super.render(mouseX, mouseY, delta);
    }

    @Override
    protected void buttonClicked(ButtonWidget button) {
        switch (button.id) {
            case 0: cycleLanguage(); break;
            case 1: cycleColor(); break;
            case 2: config.setAutoTranslate(!config.isAutoTranslate()); break;
            case 3: config.setFixGlobalChat(!config.isFixGlobalChat()); break;
            case 4: config.setAntiSpam(!config.isAntiSpam()); break;
            case 5:
                SmartChatTranslator.getInstance().getTranslationService().clearCache();
                // 4. Исправлено: getChat() -> getChatHud()
                Minecraft.getInstance().player.sendMessage(
                    new LiteralText("§a[Smart Translator] §fКэш очищен!")
                );
                break;
            case 6:
                Minecraft.getInstance().openScreen(parent);
                return;
        }
        this.init();
    }

    private void cycleLanguage() {
        String[] languages = {"ru", "en", "es", "fr", "de", "zh"};
        String current = config.getTargetLanguage();
        int index = 0;
        for (int i = 0; i < languages.length; i++) {
            if (languages[i].equals(current)) { index = i; break; }
        }
        config.setTargetLanguage(languages[(index + 1) % languages.length]);
    }

    private void cycleColor() {
        String[] colors = {"§b", "§a", "§c", "§e", "§d", "§f"};
        String current = config.getTranslationColor();
        int index = 0;
        for (int i = 0; i < colors.length; i++) {
            if (colors[i].equals(current)) { index = i; break; }
        }
        config.setTranslationColor(colors[(index + 1) % colors.length]);
    }

    private String getLanguageName(String code) {
        switch (code) {
            case "ru": return "Русский";
            case "en": return "Английский";
            case "es": return "Испанский";
            case "fr": return "Французский";
            case "de": return "Немецкий";
            case "zh": return "Китайский";
            default: return code;
        }
    }

    @Override
    public boolean shouldPauseGame() { return false; }
}
