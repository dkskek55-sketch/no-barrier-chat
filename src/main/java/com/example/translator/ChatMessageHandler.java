package com.example.translator;

import net.minecraft.client.Minecraft;
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;

public class ChatMessageHandler {
    public static void handleIncomingMessage(Text originalText) {
        TranslatorConfig cfg = SmartChatTranslator.getInstance().getConfig();
        String raw = originalText.getString().replaceAll("§[0-9a-fk-or]", "").trim();
        if (raw.isEmpty() || raw.startsWith("↳") || raw.startsWith("[Перевод]")) return;

        if ("ru".equals(cfg.getTargetLanguage()) && raw.matches(".*[А-яЁё].*")) return;
        if (!raw.matches(".*[a-zA-Z].*")) return;
        if (raw.contains("slid into the lobby") || raw.contains("Tipping") || raw.contains("Connected.")) return;

        String playerName = null;
        String message = raw;
        int colon = raw.indexOf(": ");
        if (colon > 0) {
            playerName = raw.substring(0, colon).trim();
            message = raw.substring(colon + 2).trim();
        }
        if (message.length() < 2) return;

        if (playerName != null && cfg.isAntiSpam()) {
            if (SmartChatTranslator.getInstance().getSpamFilter().isSpam(playerName, cfg.getSpamThreshold(), cfg.getSpamTimeWindow())) {
                return;
            }
        }

        if (!cfg.isAutoTranslate()) {
            Style btnStyle = new Style()
                .setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/ct_translate " + message))
                .setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new LiteralText("§eНажми, чтобы перевести")));
            originalText.append(new LiteralText(" §8[§bT§8]").setStyle(btnStyle));
            return;
        }

        translateAndPrint(message);
    }

    public static void translateAndPrint(String cleanMsg) {
        TranslatorConfig cfg = SmartChatTranslator.getInstance().getConfig();
        new Thread(() -> {
            String translated = SmartChatTranslator.getInstance().getTranslationService()
                .translate(cleanMsg, "auto", cfg.getTargetLanguage());
            if (translated != null && !translated.equalsIgnoreCase(cleanMsg)) {
                Style style = new Style()
                    .setClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, translated))
                    .setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                        new LiteralText("§7Оригинал: §f" + cleanMsg + "\n§eНажми, чтобы скопировать")));
                Text line = new LiteralText("§7  ↳ " + cfg.getTranslationColor() + translated).setStyle(style);
                Minecraft.getInstance().execute(() -> {
                    if (Minecraft.getInstance().player != null) {
                        Minecraft.getInstance().player.sendMessage(line);
                    }
                });
            }
        }).start();
    }

    public static boolean handleOutgoingMessage(String message) {
        TranslatorConfig cfg = SmartChatTranslator.getInstance().getConfig();

        if (message.startsWith("/ct_translate ")) {
            String target = message.substring(14).trim();
            if (!target.isEmpty()) translateAndPrint(target);
            return true;
        }

        if (message.startsWith("?") || message.startsWith("!?") || message.contains(" ?")) {
            String prefix = "";
            String toTranslate = message;
            if (message.startsWith("?!") || message.startsWith("!?")) {
                prefix = "!";
                toTranslate = message.substring(2).trim();
            } else if (message.startsWith("?")) {
                toTranslate = message.substring(1).trim();
            } else if (message.startsWith("/") && message.contains(" ?")) {
                int idx = message.indexOf(" ?");
                prefix = message.substring(0, idx + 1);
                toTranslate = message.substring(idx + 2).trim();
            }

            if (!toTranslate.isEmpty()) {
                final String finalPrefix = prefix;
                final String finalText = toTranslate;
                new Thread(() -> {
                    String translated = SmartChatTranslator.getInstance().getTranslationService()
                        .translate(finalText, "ru", "en");
                    if (translated != null && !translated.isEmpty()) {
                        Minecraft.getInstance().execute(() -> {
                            PacketBypass.sendDirect(new ChatMessageC2SPacket(finalPrefix + translated));
                        });
                    }
                }).start();
                return true;
            }
        }

        if (cfg.isFixGlobalChat() && message.startsWith("!")) {
            PacketBypass.sendDirect(new ChatMessageC2SPacket(message));
            return true;
        }

        return false;
    }
}
