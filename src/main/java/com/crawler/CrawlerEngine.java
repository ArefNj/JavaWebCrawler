package com.crawler;

import java.util.Set;

public class CrawlerEngine {
    private final String seedUrl;
    private final String baseDomain;
    private final int maxPages;
    private final long politenessDelayMs;

    private final UrlQueue queue;
    private final UrlChecker checker;
    private final Fetcher fetcher;
    private final HtmlParser parser;
    private final HtmlBuffer buffer;
    private final RobotsTxtManager robotsManager;

    public CrawlerEngine(String seedUrl, String baseDomain, int maxPages, int bufferSize, long politenessDelayMs) {
        this.seedUrl = seedUrl;
        this.baseDomain = baseDomain;
        this.maxPages = maxPages;
        this.politenessDelayMs = politenessDelayMs;

        this.queue = UrlQueue.getInstance();
        this.checker = UrlChecker.getInstance(maxPages);
        this.fetcher = new Fetcher();
        this.parser = new HtmlParser();
        this.buffer = HtmlBuffer.getInstance(bufferSize);
        this.robotsManager = RobotsTxtManager.getInstance();
    }

    public void start() {

        CrawlerStats.addLog("Starting crawler on: " + seedUrl,
                "CrawlerEngine",
                MessageCodes.MESSAGE, true);
        queue.enqueue(seedUrl);

        while (!queue.isEmpty() && !checker.isLimitReached()) {
            String currentUrl = queue.dequeue();

            if (checker.isCrawled(currentUrl) || !currentUrl.contains(baseDomain)) {
                continue;
            }

            if (!robotsManager.isAllowed(currentUrl)) {
                CrawlerStats.addLog("Blocked by robots.txt: " + currentUrl,
                        "CrawlerEngine",
                        MessageCodes.WARNING, false);
                continue;
            }

            try {
                // fetch
                PageContent pageContent = fetcher.fetch(currentUrl);
                checker.addNewUrl(currentUrl);
                if (checker.getVisitedUrlCount() % 100 == 0) {
                    CrawlerStats.addLog("Crawled [" + checker.getVisitedUrlCount() + "/" + maxPages + "]: " + currentUrl,
                            "CrawlerEngine",
                            MessageCodes.MESSAGE, true);

                }


                Set<String> extractedLinks = parser.extractLinks(pageContent.html(), currentUrl);
                // report to CrawlerState Module
                CrawlerStats.addDiscoveredUrls(extractedLinks.size());
                for (String link : extractedLinks) {
                    if (!checker.isCrawled(link) && link.contains(baseDomain)) {
                        queue.enqueue(link);
                    }
                }

                buffer.addPage(pageContent);
                Thread.sleep(politenessDelayMs);

            } catch (Exception e) {
                if (e.getMessage().contains("Fatal Database Error")) {
                    CrawlerStats.addLog("Crawler stopped due to database failure.", "Engine", MessageCodes.CRUCIAL_ERROR, true);
                    break;
                }
                CrawlerStats.addLog("Failed to crawl: " + currentUrl + " | Reason: " + e.getMessage(),
                        "Crawler Engine", MessageCodes.ERROR, true);
            }
        }

        buffer.flushRemaining();

        System.out.println("Crawling finished! Total pages crawled: " + checker.getVisitedUrlCount());
        System.out.println("Crawled Pages Stored into: " + PageRepository.getDB_URL());
    }
}
