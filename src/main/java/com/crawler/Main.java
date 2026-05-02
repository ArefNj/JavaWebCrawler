package com.crawler;

public class Main {
    public static void main(String[] args) {
        // 4 hours caching the IP (DNS resolving bottleneck)
        java.security.Security.setProperty("networkaddress.cache.ttl", "14400");

        // initial settings
        CrawlerEngine engine = getCrawlerEngine();

        long startTime = System.currentTimeMillis();

        // Start Crawling
        engine.start();

        long endTime = System.currentTimeMillis();
        long totalTimeSeconds = (endTime - startTime) / 1000;

        System.out.println("\n=== Final Crawler Statistics ===");
        System.out.println("Total Time: " + totalTimeSeconds + " seconds");
        System.out.println("Total Discovered URLs : " + CrawlerStats.getInstance().getTotalDiscoveredUrls());
        System.out.println("Total Errors: " + CrawlerStats.getInstance().getErrorCount());

        // generate the logs

        CrawlerStats.getInstance().exportLogsToFile("crawler_error_logs.txt", totalTimeSeconds);
    }

    private static CrawlerEngine getCrawlerEngine() {
        String seedUrl = "https://www.technolife.com/";
        String baseDomain = "technolife.com";
        int maxPages = 10_000; // maximum pages that want to crawl
        int bufferSize = 1024; // buffer size for pages then Batch insertion into database
        long politenessDelayMs = 1200;

        UrlQueue queue = UrlQueue.getInstance();
        UrlChecker checker = UrlChecker.getInstance(maxPages);
        Fetcher fetcher = new Fetcher();
        HtmlParser parser = new HtmlParser();
        RobotsTxtManager robotManager = RobotsTxtManager.getInstance();
        HtmlBuffer buffer = HtmlBuffer.getInstance(bufferSize);


        return new CrawlerEngine.Builder()
                .setQueue(queue)
                .setChecker(checker)
                .setBuffer(buffer)
                .setParser(parser)
                .setRobotsTxtManager(robotManager)
                .setFetcher(fetcher)
                .build(seedUrl,baseDomain,maxPages,politenessDelayMs);
    }
}