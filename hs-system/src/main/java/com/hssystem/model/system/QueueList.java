package com.hssystem.model.system;

import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

@Slf4j
public class QueueList<T> {

    private final  Integer capacity;

    private final LinkedList<List<T>> queue;

    public QueueList(Integer capacity){
        this.capacity = capacity;
        this.queue = new LinkedList<>();
    }

    public void offer(List<T> list){
        if (queue.size() >= capacity)queue.poll();
        queue.offer(list);
    }

    public List<T> poll(){
        return queue.poll();
    }

    public List<List<T>> getQueue() {
        return new ArrayList<>(queue);
    }

    public void logQueue() {
        log.warn("QueueSignalChainStatusList:{}",queue);
    }
}
