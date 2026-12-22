package com.example.translator;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class TranslationService {
    private final Map<String, String> cache = new ConcurrentHashMap<>();

    public String translate(String text, String sourceLang, String targetLang) {
        if (text == null || text.trim().isEmpty()) return text;
        String key = sourceLang + "|" + targetLang + "|" + text.trim();
        if (cache.containsKey(key)) return cache.get(key);

        try {
            String encoded = URLEncoder.encode(text, "UTF-8");
            String urlStr = "https://https://googleapis.com/translate_a/single?client=gtxhttps://https://googleapis.comsl=" + sourceLang + "&tl=" + targetLang + "&dt=t&q=" + encoded;
            HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");
            conn.setConnectTimeout(4000);
            conn.setReadTimeout(4000);

            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = in.readLine()) != null) sb.append(line);
            in.close();

            JsonArray arr = new JsonParser().parse(sb.toString()).getAsJsonArray().get(0).getAsJsonArray();
            StringBuilder out = new StringBuilder();
            for (JsonElement el : arr) {
                JsonArray part = el.getAsJsonArray();
                if (part.size() > 0 && !part.get(0).isJsonNull()) {
                    out.append(part.get(0).getAsString());
                }
            }
            String res = out.toString().trim();
            if (!res.isEmpty()) {
                cache.put(key, res);
                return res;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return text;
    }

    public void clearCache() { cache.clear(); }
}
