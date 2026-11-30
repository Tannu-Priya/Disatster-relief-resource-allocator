package com.helpinghand.relief.dsa;

import com.helpinghand.relief.model.ResourceRequest;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.PriorityQueue;

/**
 * Priority-based request scheduler backed by Java's {@link PriorityQueue} and {@link HashMap}.
 * Orders resource requests by severity weight (descending), urgency score (descending),
 * and submission timestamp (ascending, FIFO tie-breaker).
 */
public class PriorityAllocationQueue {

    public static final Comparator<ResourceRequest> PRIORITY_COMPARATOR =
        Comparator.comparingInt((ResourceRequest r) -> r.getSeverity().getWeight()).reversed()
            .thenComparing(Comparator.comparingInt(ResourceRequest::getUrgencyScore).reversed())
            .thenComparing(ResourceRequest::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparing(ResourceRequest::getId, Comparator.nullsLast(Comparator.naturalOrder()));

    private final PriorityQueue<ResourceRequest> queue;
    private final Map<Long, ResourceRequest> lookupIndex;

    public PriorityAllocationQueue() {
        this.queue = new PriorityQueue<>(PRIORITY_COMPARATOR);
        this.lookupIndex = new HashMap<>();
    }

    public synchronized void enqueue(ResourceRequest request) {
        if (request == null) {
            return;
        }
        if (request.getId() != null && lookupIndex.containsKey(request.getId())) {
            queue.remove(lookupIndex.get(request.getId()));
        }
        queue.offer(request);
        if (request.getId() != null) {
            lookupIndex.put(request.getId(), request);
        }
    }

    public synchronized void rebuild(Collection<ResourceRequest> requests) {
        queue.clear();
        lookupIndex.clear();
        if (requests != null) {
            for (ResourceRequest req : requests) {
                enqueue(req);
            }
        }
    }

    public synchronized Optional<ResourceRequest> peekNext() {
        return Optional.ofNullable(queue.peek());
    }

    public synchronized Optional<ResourceRequest> pollNext() {
        ResourceRequest next = queue.poll();
        if (next != null && next.getId() != null) {
            lookupIndex.remove(next.getId());
        }
        return Optional.ofNullable(next);
    }

    public synchronized Optional<ResourceRequest> findById(Long id) {
        return Optional.ofNullable(lookupIndex.get(id));
    }

    public synchronized List<ResourceRequest> snapshotOrdered() {
        PriorityQueue<ResourceRequest> copy = new PriorityQueue<>(PRIORITY_COMPARATOR);
        copy.addAll(queue);
        List<ResourceRequest> ordered = new ArrayList<>(copy.size());
        while (!copy.isEmpty()) {
            ordered.add(copy.poll());
        }
        return ordered;
    }

    public synchronized int size() {
        return queue.size();
    }

    public synchronized boolean isEmpty() {
        return queue.isEmpty();
    }
}
