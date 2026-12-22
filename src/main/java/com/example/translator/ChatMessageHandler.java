package com.example.translator;

import net.minecraft.client.Minecraft;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.Style;

public class ChatMessageHandler {
    public static void handleIncomingMessage(Text originalText) {
        if (!SmartChatTranslator.getInstance().getConfig().isAutoTranslate()) {
            return;
        }

        String originalMessage = originalText.getString();
        if (!containsEnglish(originalMessage)) {
            return;
        }

        String playerName = extractPlayerName(originalMessage);
        String message = extractMessage(originalMessage);

        if (message == null || message.isEmpty()) {
            return;
        }

        if (playerName != null && SmartChatTranslator.getInstance().getConfig().isAntiSpam()) {
            if (SmartChatTranslator.getInstance().getSpamFilter().isSpam(
                playerName,
                SmartChatTranslator.getInstance().getConfig().getSpamThreshold(),
                SmartChatTranslator.getInstance().getConfig().getSpamTimeWindow()
            )) {
                return;
            }
        }

        new Thread(() -> {
            try {
                String translated = SmartChatTranslator.getInstance().getTranslationService()
                    .translate(message, "en", SmartChatTranslator.getInstance().getConfig().getTargetLanguage());

                if (translated != null && !translated.equals(message)) {
                    String color = SmartChatTranslator.getInstance().getConfig().getTranslationColor();
                    
                    Style style = new Style()
                        .setClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, translated))
                        .setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, 
                            new LiteralText("§7Оригинал: §f" + message + "\n§7Нажмите для вставки в чат")));

                    Text translatedText = new LiteralText(color + "[Перевод] " + translated).setStyle(style);
                    
                    Minecraft.getInstance().execute(() -> {
                        // 4. Исправлено: getChat() -> getChatHud()
                        Minecraft.getInstance().player.sendMessage(translatedText);
                    });
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    public static boolean handleOutgoingMessage(String message) {
        // 2. Обработка префикса ?: перевод и ОТПРАВКА на сервер
        if (message.startsWith("?")) {
            String textToTranslate = message.substring(1).trim();
            if (!textToTranslate.isEmpty()) {
                new Thread(() -> {
                    try {
                        String translated = SmartChatTranslator.getInstance().getTranslationService()
                            .translate(textToTranslate, "ru", "en");

                        if (translated != null && !translated.isEmpty()) {
                            Minecraft.getInstance().execute(() -> {
                                Minecraft.getInstance().getNetworkHandler().sendPacket(
                                    new net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket(translated)
                                );
                            });
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }).start();
                return true; // Отменяем отправку оригинала
            }
        }

        // 2. Фикс глобального чата !: отправка с самим знаком ! в начале (без substring)
        if (SmartChatTranslator.getInstance().getConfig().isFixGlobalChat() && message.startsWith("!")) {
            Minecraft.getInstance().getNetworkHandler().sendPacket(
                new net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket(message)
            );
            return true; // Отменяем стандартную отправку
        }

        return false;
    }

    private static boolean containsEnglish(String text) {
        return text.matches(".*[a-zA-Z].*");
    }

    private static String extractPlayerName(String message) {
        int colonIndex = message.indexOf(": ");
        if (colonIndex > 0) {
            return message.substring(0, colonIndex).replaceAll("§[0-9a-fk-or]", "").trim();
        }
        return null;
    }

    private static String extractMessage(String message) {
        int colonIndex = message.indexOf(": ");
        if (colonIndex > 0) {
            return message.substring(colonIndex + 2).replaceAll("§[0-9a-fk-or]", "").trim();
        }
        return message.replaceAll("§[0-9a-fk-or]", "").trim();
    }
}
