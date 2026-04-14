package com.crawler;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        String testUrl = "https://linkdooni.site/";

        try {
            System.out.println("Connecting to: " + testUrl);

            // دانلود و پارس کردن همزمان صفحه توسط Jsoup
            Document doc = Jsoup.connect(testUrl).get();

            // استخراج عنوان صفحه
            String title = doc.title();


            System.out.println("Success! Page Title is: " + title);

        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
