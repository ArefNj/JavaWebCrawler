package com.crawler;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

import java.io.IOException;

public class Fetcher {


    public PageContent fetch(String url) throws IOException {
        Document document = Jsoup.connect(url).get();
        return new PageContent(url, document.body().text());
    }
}
