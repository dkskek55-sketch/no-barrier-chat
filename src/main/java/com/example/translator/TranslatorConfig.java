package com.example.translator;

public class TranslatorConfig {
    private String targetLanguage = "ru";
    private String translationColor = "§b";
    private boolean autoTranslate = true;
    private boolean fixGlobalChat = true;
    private boolean antiSpam = true;
    private int spamThreshold = 3;
    private int spamTimeWindow = 5000;

    public String getTargetLanguage() { return targetLanguage; }
    public void setTargetLanguage(String targetLanguage) { this.targetLanguage = targetLanguage; }
    public String getTranslationColor() { return translationColor; }
    public void setTranslationColor(String translationColor) { this.translationColor = translationColor; }
    public boolean isAutoTranslate() { return autoTranslate; }
    public void setAutoTranslate(boolean autoTranslate) { this.autoTranslate = autoTranslate; }
    public boolean isFixGlobalChat() { return fixGlobalChat; }
    public void setFixGlobalChat(boolean fixGlobalChat) { this.fixGlobalChat = fixGlobalChat; }
    public boolean isAntiSpam() { return antiSpam; }
    public void setAntiSpam(boolean antiSpam) { this.antiSpam = antiSpam; }
    public int getSpamThreshold() { return spamThreshold; }
    public void setSpamThreshold(int spamThreshold) { this.spamThreshold = spamThreshold; }
    public int getSpamTimeWindow() { return spamTimeWindow; }
    public void setSpamTimeWindow(int spamTimeWindow) { this.spamTimeWindow = spamTimeWindow; }
}
