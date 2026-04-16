package com.crawler;

import java.util.Arrays;

public class HtmlBuffer {
    private static HtmlBuffer instance;
    private final int MAX_HTML_BUFFER_SIZE;
    private final PageContent[] pageContents;
    private int index;

    private HtmlBuffer(int bufferSize) {
        MAX_HTML_BUFFER_SIZE = bufferSize <= 0 ? 1024 : bufferSize;
        pageContents = new PageContent[MAX_HTML_BUFFER_SIZE];
        index = 0;
    }

    public static HtmlBuffer getInstance(int bufferSize) {
        if (instance == null) {
            instance = new HtmlBuffer(bufferSize);
        }
        return instance;
    }

    public int bufferSize() {
        return index;
    }

    public boolean isEmpty() {
        return index == 0;
    }

    public void addPage(PageContent pageContent) {
        pageContents[index++] = pageContent;

        if (index == MAX_HTML_BUFFER_SIZE) {
            InsertIntoDatabase();
        }

    }

    private void InsertIntoDatabase() {
        if (!batchInsert()) {
            String message = "Fatal Database Error: Cannot insert batch after retries.";
            CrawlerStats.addLog(message, "Database", MessageCodes.CRUCIAL_ERROR, true);
            java.util.Arrays.fill(pageContents, null);
            index = 0;

            throw new RuntimeException(message);
        } else {
            CrawlerStats.addLog("Batch Insertion successfully",
                    "DataBase Insertion",
                    MessageCodes.MESSAGE, true);
            Arrays.fill(pageContents, null);
            index = 0;
        }
    }


    public boolean batchInsert() {
        PageRepository repository = PageRepository.getInstance();
        int maxRetry = 3;

        for (int attempt = 1; attempt <= maxRetry; attempt++) {
            if (repository.addPages(pageContents, index)) return true;

            CrawlerStats.addLog("retry attempt " + attempt + "failed. Retrying...",
                    "DataBase Insertion",
                    MessageCodes.WARNING, attempt == maxRetry);
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        return false;
    }

    public void flushRemaining() {
        if (index > 0) {
            int tempIndex = index;
            boolean success = batchInsert();
            if (success) {
                java.util.Arrays.fill(pageContents, null);
                index = 0;
                CrawlerStats.addLog("Remaining " + tempIndex + " elements flushed to database", "Flush remaining", MessageCodes.MESSAGE, true);
            } else {
                CrawlerStats.addLog("Cannot flush the Remaining " + tempIndex + " elements to database", "Flush remaining", MessageCodes.ERROR, true);
            }
        }
    }


}
