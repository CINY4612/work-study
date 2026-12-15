package dev.workhard;

import java.util.HashSet;
import java.util.Set;

/** 노드 메모리만 보고 한도를 검사하는 방식 (전체 한도를 지키지 못한다). */
public class NodeLimiter {
    private final int max;
    private final Set<String> jobs = new HashSet<>();

    public NodeLimiter(int max) {
        this.max = max;
    }

    public synchronized boolean tryStart(String jobId) {
        if (jobs.size() >= max) {
            return false; // 이 노드의 개수만 본다
        }
        return jobs.add(jobId);
    }

    public synchronized int count() {
        return jobs.size();
    }
}
