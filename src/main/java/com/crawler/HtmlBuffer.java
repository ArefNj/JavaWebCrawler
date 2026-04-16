package com.crawler;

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
            if (!batchInsert()) {
                throw new RuntimeException("cannot insert elements into the database");
            } else {
                System.out.println("batch inserted successfully");
                java.util.Arrays.fill(pageContents, null);
                index = 0;
            }
        }

    }


    public boolean batchInsert() {
        PageRepository repository = PageRepository.getInstance();
        int maxRetry = 3;

        for (int attempt = 1; attempt <= maxRetry; attempt++) {
            if (repository.addPages(pageContents, index)) return true;

            System.out.println("retry attempt " + attempt + "failed. Retrying...");
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        return false;
    }

    public boolean flushRemaining() {
        if (index > 0) {
            boolean success = batchInsert();
            if (success) {
                java.util.Arrays.fill(pageContents, null);
                index = 0;
                System.out.println("Remaining " + index + " elements flushed to database");
            }
            return success;
        }
        return true;
    }

}
