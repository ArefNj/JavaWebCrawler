package com.crawler;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.util.HashSet;
import java.util.Set;

public class HtmlParser {

    public Set<String> extractLinks(String html, String baseUrl) {
        Set<String> links = new HashSet<>();


        if (html == null || html.isBlank()) {
            return links;
        }

        try {
            Document document = Jsoup.parse(html, baseUrl);
            Elements elements = document.select("a[href]");

            for (Element element : elements) {
                // translate the relevant-address to absolute-address
                String absoluteAddress = element.absUrl("href");

                // check is a valid http(s) link or not
                if (absoluteAddress.isBlank() || !absoluteAddress.startsWith("http")) {
                    continue;
                }

                // remove the #.* part at the end of urls
                int hashIndex = absoluteAddress.indexOf("#");
                if (hashIndex != -1) {
                    absoluteAddress = absoluteAddress.substring(0, hashIndex);
                }

                if (!absoluteAddress.isBlank()) {
                    links.add(absoluteAddress);
                }
            }

        } catch (Exception e) {
            CrawlerStats.addLog("Url: " + baseUrl + "Parsing HTML Error: " + e.getMessage(),
                    this.toString(),
                    MessageCodes.ERROR, true);
        }


        return links;
    }

    @Override
    public String toString() {
        return "HtmlParser";
    }
}
