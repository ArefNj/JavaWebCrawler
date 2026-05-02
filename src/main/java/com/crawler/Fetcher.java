package com.crawler;

import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

import java.io.IOException;

public class Fetcher {
    private static final String USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36";
    private static final int TIMEOUT = 10000;


    public PageContent fetch(String url) throws IOException, NonHtmlContentException {
//        use full header to trike the anti-bots
        Connection.Response response = Jsoup.connect(url)
                .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8")
                .header("Accept-Language", "fa-IR,fa;q=0.9,en-US;q=0.8,en;q=0.7")
                .header("Connection", "keep-alive")
                .header("Upgrade-Insecure-Requests", "1")
                .userAgent(USER_AGENT)
                .timeout(TIMEOUT)
                .ignoreContentType(true)
                .execute();

        String contentType = response.contentType();
        if (contentType == null || !contentType.startsWith("text/html")) {
            throw new NonHtmlContentException(contentType);
        }


        Document document = response.parse();
        url = response.url().toString();

        return new PageContent(url, document.outerHtml());
    }

    public static class NonHtmlContentException extends Exception {
        public NonHtmlContentException(String contentType) {
            super("Non-HTML: " + contentType);
        }
    }
}
