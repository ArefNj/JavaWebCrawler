package com.crawler;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.LinkedList;
import java.util.List;

public class CrawlerStats {
    private static CrawlerStats instance;


    private  int totalDiscoveredUrls = 0;
    private  int errorCount = 0;
    private final List<String> logs;

    private CrawlerStats() {
        logs = new LinkedList<>();
    }

    public static CrawlerStats getInstance() {
        if (instance == null) {
            instance = new CrawlerStats();
        }
        return instance;
    }

    public static void addLog(String message, String moduleName, MessageCodes code, boolean show) {
        CrawlerStats stats = getInstance();
        String logEntry = String.format("[%s] at : %s | Reason: %s", code.name(), moduleName, message);
        switch (code) {
            case ERROR -> {
                stats.errorCount++;
                if (show) System.err.println(logEntry);
            }
            case CRUCIAL_ERROR -> {
                stats.errorCount++;
                System.err.println("**" + logEntry + "**");
            }
            case WARNING, MESSAGE  -> {
                if (show) System.out.println(logEntry);
                System.out.println(logEntry);
            }
        }

        stats.logs.add(logEntry);
    }


    public static void addDiscoveredUrls(int count) {
        getInstance().totalDiscoveredUrls += count;
    }


    public int getTotalDiscoveredUrls() {
        return totalDiscoveredUrls;
    }

    public int getErrorCount() {
        return errorCount;
    }


    public void exportLogsToFile(String filePath, long totalTime) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            writer.println("=== Crawler Error Logs ===");
            writer.println("Total Errors: " + errorCount);
            writer.println("==========================");
            for (String log : logs) {
                writer.println(log);
            }
            writer.println("==========================");
            writer.println("Total Discovered Urls: " + totalDiscoveredUrls);
            writer.println("==========================");
            writer.println("Total time: " + totalTime);
            System.out.println("Error logs exported to: " + filePath);
        } catch (IOException e) {
            System.err.println("Failed to write log file: " + e.getMessage());
        }
    }
}
