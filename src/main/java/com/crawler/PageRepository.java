package com.crawler;

import java.sql.*;

public class PageRepository {
    private static PageRepository instance;
    private static final String DB_URL = "jdbc:sqlite:page_repository.sqlite";

    private PageRepository() {
        initDatabase();
    }

    public static PageRepository getInstance() {
        if (instance == null) {
            instance = new PageRepository();
        }
        return instance;
    }

    private void initDatabase() {
        String createTable = """
                CREATE TABLE IF NOT EXISTS `pages` (
                `url` TEXT PRIMARY KEY,
                `html_content` TEXT,
                `crawled_at` TIMESTAMP);""";

        try (Connection connection = DriverManager.getConnection(DB_URL);
             Statement statement = connection.createStatement()) {

            statement.execute(createTable);
        } catch (Exception e) {
            System.err.println("Database connection failed" + e.getMessage());
            CrawlerStats.addLog("Database connection failed" + e.getMessage(),
                    "Page Repository",
                    MessageCodes.ERROR, true);
        }
    }

    public boolean addPages(PageContent[] pageContents, int count) {
        String insertSQL = "INSERT OR IGNORE INTO pages (url, html_content, crawled_at) VALUES (?, ?, ?)";

        try (Connection connection = DriverManager.getConnection(DB_URL);
             PreparedStatement preparedStatement = connection.prepareStatement(insertSQL)) {
//
            // for maximum performance
            connection.setAutoCommit(false);

            long currentTime = System.currentTimeMillis();
            for (int i = 0; i < count; i++) {
                if (pageContents[i] == null) continue;

                preparedStatement.setString(1, pageContents[i].url());
                preparedStatement.setString(2, pageContents[i].html());
                preparedStatement.setTimestamp(3, new Timestamp(currentTime));
                preparedStatement.addBatch();
            }

            preparedStatement.executeBatch();
            connection.commit();
            return true;
        } catch (Exception e) {
            CrawlerStats.addLog("Batch insert failed" + e.getMessage(),
                    "Page Repository",
                    MessageCodes.ERROR, true);
            return false;
        }
    }

    public static String getDB_URL() {
        return DB_URL.substring(4);
    }
}
