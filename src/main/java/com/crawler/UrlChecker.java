package com.crawler;

import java.util.HashSet;
import java.util.Set;

public class UrlChecker {

    private static UrlChecker instance;
    private final Set<String> checkedUrls;


    private UrlChecker() {
        this.checkedUrls = new HashSet<>();
    }

    // singleton implementation
    public static UrlChecker getInstance() {
        if (instance == null) {
            instance = new UrlChecker();
        }
        return instance;
    }

    public boolean addNewUrl(String url) {
        return checkedUrls.add(url);
    }

    public int getVisitedUrlCount() {
        return this.checkedUrls.size();
    }
}

