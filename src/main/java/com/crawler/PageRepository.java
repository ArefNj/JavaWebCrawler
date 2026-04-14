package com.crawler;

public class PageRepository {
    private static PageRepository instance;

    public static PageRepository getInstance() {
        if (instance == null) {
            instance = new PageRepository();
        }
        return instance;
    }

    private PageRepository() {

    }

    public boolean addPages(PageContent[] pageContents){
        return false;
    }
}
