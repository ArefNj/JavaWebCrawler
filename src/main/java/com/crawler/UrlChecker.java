package com.crawler;

import java.util.HashSet;
import java.util.Set;

public class UrlChecker {

    private static UrlChecker instance;
    private final Set<String> checkedUrls;
    private final int MAX_PAGE;

    private UrlChecker(int maxPage) {
        this.checkedUrls = new HashSet<>(maxPage);
        this.MAX_PAGE = maxPage;
    }

    // singleton implementation
    public static UrlChecker getInstance(int maxPage) {
        if (instance == null) {
            instance = new UrlChecker(maxPage);
        }
        return instance;
    }

    public boolean addNewUrl(String url) {
        return checkedUrls.add(url);
    }

    public int getVisitedUrlCount() {
        return this.checkedUrls.size();
    }

    public boolean isLimitReached() {
        return checkedUrls.size() >= MAX_PAGE;
    }

    public boolean isCrawled(String currentUrl) {
        return checkedUrls.contains(currentUrl);
    }

}

