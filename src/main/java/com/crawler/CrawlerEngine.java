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

    private CrawlerEngine(String seedUrl, String baseDomain, int maxPages, long politenessDelayMs, Builder builder) {
        this.seedUrl = seedUrl;
        this.baseDomain = baseDomain;
        this.maxPages = maxPages;
        this.politenessDelayMs = politenessDelayMs;

        this.queue = builder.queue;
        this.checker = builder.checker;
        this.fetcher = builder.fetcher;
        this.parser = builder.parser;
        this.buffer = builder.buffer;
        this.robotsManager = builder.robotsManager;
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
                checker.addNewUrl(pageContent.url());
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
                applyPoliteDelay();


            } catch (Fetcher.NonHtmlContentException ignored) {
            } catch (Exception e) {
                String msg = e.getMessage() != null ? e.getMessage() : "Unknown error";
                if (msg.contains("Fatal Database Error")) {
                    CrawlerStats.addLog("Crawler stopped due to database failure.", "Engine", MessageCodes.CRUCIAL_ERROR, true);
                    break;
                }
                CrawlerStats.addLog("Failed to crawl: " + currentUrl + " | Reason: " + msg,
                        "Crawler Engine", MessageCodes.ERROR, true);
            }
        }

        buffer.flushRemaining();

        System.out.println("Crawling finished! Total pages crawled: " + checker.getVisitedUrlCount());
        System.out.println("Queue Size at last : " + queue.queueSize());
        System.out.println("url visited (with duplicate): " + queue.getUrlCount());
        System.out.println("Crawled Pages Stored into: " + PageRepository.getDB_URL());
    }

    private void applyPoliteDelay() {
        try {
            // create a randomness to apply polite delay (near by zero)
            double r = Math.random() * Math.random();
//            delay -- 2*delay
            long delayMs = politenessDelayMs + (long) (r * politenessDelayMs);

            Thread.sleep(delayMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }


    public static class Builder {

        private UrlQueue queue;
        private UrlChecker checker;
        private Fetcher fetcher;
        private HtmlParser parser;
        private RobotsTxtManager robotsManager;
        private HtmlBuffer buffer;


        public Builder setQueue(UrlQueue queue) {
            this.queue = queue;
            return this;
        }

        public Builder setChecker(UrlChecker checker) {
            this.checker = checker;
            return this;
        }

        public Builder setFetcher(Fetcher fetcher) {
            this.fetcher = fetcher;
            return this;
        }

        public Builder setParser(HtmlParser parser) {
            this.parser = parser;
            return this;

        }

        public Builder setRobotsTxtManager(RobotsTxtManager robotsManager) {
            this.robotsManager = robotsManager;
            return this;
        }

        public Builder setBuffer(HtmlBuffer buffer) {
            this.buffer = buffer;
            return this;
        }

        public CrawlerEngine build(String seedUrl, String baseDomain, int maxPages, long politenessDelayMs) {
            Object[] args = {queue, checker, fetcher, parser, robotsManager};
            for (Object arg : args) {
                if (arg == null) {
                    throw new IllegalArgumentException("All dependencies must be provided");
                }
            }

            return new CrawlerEngine(seedUrl, baseDomain, maxPages, politenessDelayMs, this);


        }

    }
}
