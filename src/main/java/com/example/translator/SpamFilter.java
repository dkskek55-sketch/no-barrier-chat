package com.example.translator;

import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

public class SpamFilter {
    private Map<String, Queue<Long>> messageHistory = new ConcurrentHashMap<>();

    public boolean isSpam(String playerName, int threshold, int timeWindow) {
        long now = System.currentTimeMillis();
        Queue<Long> timestamps = messageHistory.computeIfAbsent(playerName, k -> new ConcurrentLinkedQueue<>());

        timestamps.add(now);

        while (!timestamps.isEmpty() && now - timestamps.peek() > timeWindow) {
            timestamps.poll();
        }

        return timestamps.size() > threshold;
    }

    public void clearHistory() {
        messageHistory.clear();
    }
}
