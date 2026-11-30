package com.helpinghand.relief.dsa;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import org.springframework.stereotype.Component;

/**
 * Java Collections-backed DSA simulator powering interactive Queue, Stack, LinkedList, and Tree demos.
 */
@Component
public class ReliefDsaSimulator {

    public static class ZoneTreeNode {
        private final String name;
        private final List<ZoneTreeNode> children = new ArrayList<>();

        public ZoneTreeNode(String name) {
            this.name = name;
        }

        public ZoneTreeNode addChild(ZoneTreeNode child) {
            children.add(child);
            return this;
        }

        public String getName() {
            return name;
        }

        public List<ZoneTreeNode> getChildren() {
            return List.copyOf(children);
        }

        public String renderIndented(int level) {
            StringBuilder sb = new StringBuilder();
            sb.append("  ".repeat(level)).append("- ").append(name).append('\n');
            for (ZoneTreeNode child : children) {
                sb.append(child.renderIndented(level + 1));
            }
            return sb.toString();
        }
    }

    private final Queue<String> helpQueue = new ArrayDeque<>();
    private final Deque<String> allocationStack = new ArrayDeque<>();
    private final LinkedList<String> resourceFlow = new LinkedList<>(
        List.of("Food", "Water", "Medical Supplies", "Emergency Shelter")
    );
    private final ZoneTreeNode rootZone;
    private int nextRequestId = 1;
    private int nextAllocationId = 1;

    public ReliefDsaSimulator() {
        ZoneTreeNode zoneA = new ZoneTreeNode("Zone A (North & West)")
            .addChild(new ZoneTreeNode("Subzone A1 - Delhi"))
            .addChild(new ZoneTreeNode("Subzone A2 - Mumbai"));
        ZoneTreeNode zoneB = new ZoneTreeNode("Zone B (South & East)")
            .addChild(new ZoneTreeNode("Subzone B1 - Chennai"))
            .addChild(new ZoneTreeNode("Subzone B2 - Kolkata"));
        this.rootZone = new ZoneTreeNode("National Relief Center")
            .addChild(zoneA)
            .addChild(zoneB);
    }

    public synchronized List<String> enqueueHelpRequest(String label) {
        String entry = (label == null || label.isBlank())
            ? "Request " + (nextRequestId++)
            : label.trim();
        helpQueue.offer(entry);
        return List.copyOf(helpQueue);
    }

    public synchronized String dequeueHelpRequest() {
        return helpQueue.poll();
    }

    public synchronized List<String> getHelpQueueSnapshot() {
        return List.copyOf(helpQueue);
    }

    public synchronized List<String> pushAllocation(String label) {
        String entry = (label == null || label.isBlank())
            ? "Allocation " + (nextAllocationId++)
            : label.trim();
        allocationStack.push(entry);
        return List.copyOf(allocationStack);
    }

    public synchronized String popAllocation() {
        return allocationStack.isEmpty() ? null : allocationStack.pop();
    }

    public synchronized List<String> getAllocationStackSnapshot() {
        return List.copyOf(allocationStack);
    }

    public synchronized List<String> getResourceFlow() {
        return List.copyOf(resourceFlow);
    }

    public synchronized List<String> appendResourceFlow(String item) {
        if (item != null && !item.isBlank()) {
            resourceFlow.addLast(item.trim());
        }
        return List.copyOf(resourceFlow);
    }

    public ZoneTreeNode getZoneTree() {
        return rootZone;
    }

    public String getZoneTreeText() {
        return rootZone.renderIndented(0);
    }
}
