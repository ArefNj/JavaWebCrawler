package com.crawler;

public class Main {
    public static void main(String[] args) {
        // 4 hours caching the IP (DNS resolving bottleneck)
        java.security.Security.setProperty("networkaddress.cache.ttl", "14400");

        // initial settings
        CrawlerEngine engine = getCrawlerEngine();

        long startTime = System.currentTimeMillis();

        // شروع فرآیند
        engine.start();

        long endTime = System.currentTimeMillis();
        long totalTimeSeconds = (endTime - startTime) / 1000;
        System.out.println("Total Execution Time: " + totalTimeSeconds + " seconds.");
    }

    private static CrawlerEngine getCrawlerEngine() {
        String seedUrl = "https://www.varzesh3.com/";
        String baseDomain = "varzesh3.com";
        int maxPages = 10000;
        int bufferSize = -1; // default 1024 page
        long politenessDelayMs = 800;

        // راه‌اندازی موتور کراولر

        return new CrawlerEngine(
                seedUrl,
                baseDomain,
                maxPages,
                bufferSize,
                politenessDelayMs
        );
    }
}
