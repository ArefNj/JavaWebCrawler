package com.crawler;

import java.util.HashSet;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.LinkedBlockingQueue;

public class UrlQueue {

    private static UrlQueue instance;
    private final Queue<String> queue;
    private final Set<String> visited;
    private int urlCount = 0;

    private UrlQueue() {
        this.queue = new LinkedBlockingQueue<>();
        this.visited = new HashSet<>(10000);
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
        urlCount++;
        if (visited.add(url)){
            queue.add(url);
        }
    }

    public String dequeue() {
        return queue.poll();
    }

    public int queueSize() {
        return queue.size();
    }

    public int getUrlCount() {
        return urlCount;
    }


}
