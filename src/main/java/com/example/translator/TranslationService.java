package com.example.translator;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class TranslationService {
    private Map<String, CachedTranslation> cache = new ConcurrentHashMap<>();
    private static final String API_URL = "https://api.mymemory.translated.net/get?q=%s&langpair=%s|%s";

    public String translate(String text, String sourceLang, String targetLang) {
        String cacheKey = text + "|" + sourceLang + "|" + targetLang;
        
        CachedTranslation cached = cache.get(cacheKey);
        if (cached != null && !cached.isExpired()) {
            return cached.translation;
        }

        try {
            String encodedText = URLEncoder.encode(text, "UTF-8");
            String urlString = String.format(API_URL, encodedText, sourceLang, targetLang);
            
            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            if (conn.getResponseCode() == 200) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) {
                    response.append(line);
                }
                in.close();

                String translated = extractTranslation(response.toString());
                if (translated != null && !translated.isEmpty()) {
                    cache.put(cacheKey, new CachedTranslation(translated));
                    return translated;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return text;
    }

    private String extractTranslation(String jsonResponse) {
        int start = jsonResponse.indexOf("\"responseData\":{\"translatedText\":\"");
        if (start == -1) return null;
        start += 34;
        int end = jsonResponse.indexOf("\"", start);
        if (end == -1) return null;
        
        String translated = jsonResponse.substring(start, end);
        return translated.replace("\\/", "/").replace("\\\"", "\"");
    }

    public void clearCache() {
        cache.clear();
    }

    private class CachedTranslation {
        String translation;
        long timestamp;
        static final long TTL = 3600000; // 1 час

        CachedTranslation(String translation) {
            this.translation = translation;
            this.timestamp = System.currentTimeMillis();
        }

        boolean isExpired() {
            return System.currentTimeMillis() - timestamp > TTL;
        }
    }
}
