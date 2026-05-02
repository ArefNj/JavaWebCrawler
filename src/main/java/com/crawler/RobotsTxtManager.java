package com.crawler;

import org.jsoup.Connection;
import org.jsoup.Jsoup;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public class RobotsTxtManager {

    private static final String USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/123.0.0.0 Safari/537.36";
    private static final int TIMEOUT_MS = 10000;
    private static RobotsTxtManager instance;
    private final Map<String, RobotRules> domainRulesCache = new HashMap<>();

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
            if (host == null) return false;

            domainRulesCache.computeIfAbsent(host, this::fetchAndParseRobotsTxt);
            RobotRules rules = domainRulesCache.get(host);

            String path = uri.getPath();
            if (path == null || path.isEmpty()) path = "/";
            String query = uri.getQuery();

            // check the *?* rule
            if (rules.blockAllQueries && query != null && !query.isEmpty()) {
                return false;
            }

            String fullPathToCheck = query != null ? path + "?" + query : path;

            // check the simpler rules
            for (String prefix : rules.prefixRules) {
                if (fullPathToCheck.startsWith(prefix)) {
                    return false;
                }
            }

            for (Pattern pattern : rules.regexRules) {
                if (pattern.matcher(fullPathToCheck).matches()) {
                    return false;
                }
            }

            return true;

        } catch (URISyntaxException e) {
            CrawlerStats.addLog("Invalid URI syntax: " + url, "Robots Manager", MessageCodes.WARNING, false);
            return false;
        }
    }

    private RobotRules fetchAndParseRobotsTxt(String host) {
        RobotRules rules = new RobotRules();
        String robotsUrl = "https://" + host + "/robots.txt";

        try {
            Connection.Response response = Jsoup.connect(robotsUrl)
                    .userAgent(USER_AGENT)
                    .timeout(TIMEOUT_MS)
                    .ignoreHttpErrors(true)
                    .execute();

            if (response.statusCode() == 200) {
                String body = response.body();
                boolean isTargetUserAgent = false;

                for (String line : body.split("\n")) {
                    line = line.trim();
                    String lowerLine = line.toLowerCase();

                    if (lowerLine.startsWith("user-agent:")) {
                        isTargetUserAgent = lowerLine.contains("*");
                    } else if (isTargetUserAgent && lowerLine.startsWith("disallow:")) {
                        String path = line.substring(9).trim();
                        if (!path.isEmpty()) {
                            categorizeAndAddRule(path, rules);
                        }
                    }
                }
            }
        } catch (Exception e) {
            CrawlerStats.addLog("Failed to fetch robots.txt for: " + host, "Robots Manager", MessageCodes.WARNING, false);
        }

        return rules;
    }

    private void categorizeAndAddRule(String rule, RobotRules rules) {

        if (rule.equals("*?*")) {
            rules.blockAllQueries = true;
            return;
        }

//        complex rules
        if (rule.contains("*") || rule.endsWith("$")) {
            String regexStr = convertRobotsPatternToRegex(rule);
            rules.regexRules.add(Pattern.compile(regexStr));
        } else {
//            simple rules
            rules.prefixRules.add(rule);
        }
    }

    private String convertRobotsPatternToRegex(String pattern) {
        String regex = pattern.replace(".", "\\.")
                .replace("?", "\\?")
                .replace("+", "\\+")
                .replace("$", "\\$");

        regex = regex.replace("*", ".*");

        if (!regex.startsWith(".*")) {
            regex = "^" + regex;
        }
        if (!regex.endsWith(".*") && !regex.endsWith("\\$")) {
            regex = regex + ".*";
        }
        return regex;
    }


    private static class RobotRules {
        List<String> prefixRules = new ArrayList<>();
        List<Pattern> regexRules = new ArrayList<>();
        boolean blockAllQueries = false;
    }
}
