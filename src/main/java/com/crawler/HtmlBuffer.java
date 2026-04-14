package com.crawler;

public class HtmlBuffer {
    private static HtmlBuffer instance;
    private final int MAX_HTML_BUFFER_SIZE = 1024;
    private final PageContent[] pageContents;
    private int index;

    private HtmlBuffer() {
        pageContents = new PageContent[MAX_HTML_BUFFER_SIZE];
        index = 0;
    }

    public static HtmlBuffer getInstance() {
        if (instance == null) {
            instance = new HtmlBuffer();
        }
        return instance;
    }

    public int bufferSize() {
        return index;
    }

    public boolean isEmpty() {
        return index == 0;
    }

    public void addHtmlUrl(PageContent pageContent) {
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

    public boolean flushRemaining(){

        return true;
    }


    public boolean batchInsert() {
        // connect to database
        // batch inset
        // if its successful return true
        // else retry 3 times
        // return false
        return true;
    }


}
