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
        System.out.println("Starting crawler on: " + seedUrl);
        queue.enqueue(seedUrl);

        while (!queue.isEmpty() && !checker.isLimitReached()) {
            String currentUrl = queue.dequeue();

            // ۱. بررسی تکراری بودن یا خارج از دامنه بودن
            if (checker.isCrawled(currentUrl) || !currentUrl.contains(baseDomain)) {
                continue;
            }

            // ۲. بررسی اجازه دسترسی در robots.txt
            if (!robotsManager.isAllowed(currentUrl)) {
                System.out.println("Blocked by robots.txt: " + currentUrl);
                continue;
            }

            try {
                // ۳. دانلود صفحه
                PageContent pageContent = fetcher.fetch(currentUrl);
                checker.addNewUrl(currentUrl); // ثبت در لیست ویزیت شده‌ها
                if (checker.getVisitedUrlCount() % 100 == 0){
                    System.out.println("Crawled [" + checker.getVisitedUrlCount() + "/" + maxPages + "]: " + currentUrl);
                }

                // ۴. استخراج لینک‌ها و اضافه کردن به صف
                Set<String> extractedLinks = parser.extractLinks(pageContent.html(), currentUrl);
                for (String link : extractedLinks) {
                    if (!checker.isCrawled(link) && link.contains(baseDomain)) {
                        queue.enqueue(link);
                    }
                }

                // ۵. ارسال به بافر برای ذخیره در دیتابیس
                buffer.addPage(pageContent);

                // ۶. تأخیر مؤدبانه جهت جلوگیری از بلاک شدن
                Thread.sleep(politenessDelayMs);

            } catch (Exception e) {
                System.err.println("Failed to crawl: " + currentUrl + " | Reason: " + e.getMessage());
            }
        }

        // ۷. ذخیره داده‌های باقی‌مانده در بافر پس از اتمام حلقه
        buffer.flushRemaining();
        System.out.println("Crawling finished! Total pages crawled: " + checker.getVisitedUrlCount());
        System.out.println("Crawled Pages Stored into: " + PageRepository.getDB_URL());
    }
}
