package com.crawler;

import org.jsoup.Connection;
import org.jsoup.Jsoup;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RobotsTxtManager {

    // Connection settings
    private static final String USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36";
    private static final int TIMEOUT_MS = 10000;
    private static RobotsTxtManager instance;


    private final Map<String, List<String>> domainRulesCache = new HashMap<>();


    private RobotsTxtManager() {
    }

    public static RobotsTxtManager getInstance() {
        if (instance == null) {
            instance = new RobotsTxtManager();
        }
        return instance;
    }


    public boolean isAllowed(String url) {
        try {
            URI uri = new URI(url);
            String host = uri.getHost();
            if (host == null) {
                return false;
            }

            domainRulesCache.computeIfAbsent(host, this::fetchAndParseRobotsTxt);

            List<String> disallowedPaths = domainRulesCache.get(host);


            if (disallowedPaths.isEmpty()) {
                return true;
            }

            // استخراج مسیر (Path) از URL
            String path = uri.getPath();
            if (path == null || path.isEmpty()) {
                path = "/";
            }

            // استراتژی محدودکننده: بررسی مسیرهای غیرمجاز
            for (String disallowedPath : disallowedPaths) {
                if (path.startsWith(disallowedPath)) {
                    return false; // مسیر مسدود شده است
                }
            }

            return true;

        } catch (URISyntaxException e) {
            CrawlerStats.addLog("Invalid URI syntax: " + url,
                    "Robots Manager",
                    MessageCodes.WARNING,
                    false);
            return false;
        }
    }

    /**
     * دانلود و استخراج قوانین مربوط به User-agent: *
     */
    private List<String> fetchAndParseRobotsTxt(String host) {
        List<String> disallowedPaths = new ArrayList<>();
        String robotsUrl = "https://" + host + "/robots.txt";

        try {

            Connection.Response response = Jsoup.connect(robotsUrl).userAgent(USER_AGENT).timeout(TIMEOUT_MS).ignoreHttpErrors(true).execute();


            if (response.statusCode() == 200) {
                String body = response.body();
                boolean isTargetUserAgent = false;

                for (String line : body.split("\n")) {
                    line = line.trim().toLowerCase();

                    if (line.startsWith("user-agent:")) {
                        isTargetUserAgent = line.contains("*");
                    } else if (isTargetUserAgent && line.startsWith("disallow:")) {
                        // استخراج مسیر مسدود شده
                        String path = line.substring(9).trim();
                        if (!path.isEmpty()) {
                            disallowedPaths.add(path);
                        }
                    }
                }
            }
        } catch (Exception e) {
            CrawlerStats.addLog("Failed to fetch robots.txt for: " + host + " - " + e.getMessage(),
                    "Robots Manager",
                    MessageCodes.WARNING, false);

        }


        return disallowedPaths;
    }
}
