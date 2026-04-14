package com.crawler;

import java.util.ArrayDeque;
import java.util.Queue;

public class UrlQueue {

    private static UrlQueue instance;
    private final Queue<String> queue;

    // ۱. سازنده باید private باشد تا کسی نتواند از بیرون شیء جدید بسازد
    private UrlQueue() {
        this.queue = new ArrayDeque<>();
    }

    public static UrlQueue getInstance() {
        if (instance == null) {
            instance = new UrlQueue();
        }
        return instance;
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }

    public void enqueue(String url) {
        queue.add(url);
    }

    public String dequeue() {
        return queue.poll();
    }
}
