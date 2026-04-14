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

        // جلوگیری از پردازش در صورت خالی بودن ورودی
        if (html == null || html.isBlank()) {
            return links;
        }

        try {
            Document document = Jsoup.parse(html, baseUrl);
            Elements elements = document.select("a[href]");

            for (Element element : elements) {
                String absoluteAddress = element.absUrl("href");

                // فیلتر کردن لینک‌های خالی و پروتکل‌های نامعتبر
                if (absoluteAddress.isBlank() || !absoluteAddress.startsWith("http")) {
                    continue;
                }

                // حذف قسمت Fragment (علامت # و بعد از آن) با بالاترین سرعت
                int hashIndex = absoluteAddress.indexOf("#");
                if (hashIndex != -1) {
                    absoluteAddress = absoluteAddress.substring(0, hashIndex);
                }

                // چک کردن مجدد خالی بودن پس از حذف #
                if (!absoluteAddress.isBlank()) {
                    links.add(absoluteAddress);
                }
            }

        } catch (Exception e) {
            // در برنامه‌های واقعی بهتر است از Logger استفاده شود
            System.err.println("Error parsing HTML for URL (" + baseUrl + "): " + e.getMessage());
        }

        return links;
    }
}
