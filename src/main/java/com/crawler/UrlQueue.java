package com.crawler;

import java.util.Queue;
import java.util.concurrent.LinkedBlockingQueue;

public class UrlQueue {

    private static UrlQueue instance;
    private final Queue<String> queue;

    private UrlQueue() {
        this.queue = new LinkedBlockingQueue<>();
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
