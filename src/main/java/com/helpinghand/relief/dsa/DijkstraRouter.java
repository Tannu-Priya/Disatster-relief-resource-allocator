package com.helpinghand.relief.dsa;

import com.helpinghand.relief.dto.OperationalDtos.RouteEdgeDto;
import com.helpinghand.relief.exception.RouteNotFoundException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import org.springframework.stereotype.Component;

/**
 * Dijkstra's Shortest Path implementation using {@link HashMap} adjacency lists
 * and a {@link PriorityQueue} min-heap.
 */
@Component
public class DijkstraRouter {

    public record RoadEdge(String target, double weight) {}

    private record NodeDistance(String node, double distance) implements Comparable<NodeDistance> {
        @Override
        public int compareTo(NodeDistance other) {
            return Double.compare(this.distance, other.distance);
        }
    }

    public record ShortestPathResult(
        String source,
        String destination,
        double totalDistance,
        List<String> path,
        List<RouteEdgeDto> legs
    ) {}

    public ShortestPathResult findShortestPath(
            Map<String, List<RoadEdge>> graph,
            String source,
            String destination) {

        if (graph == null || graph.isEmpty()) {
            throw new RouteNotFoundException("Routing network is empty.");
        }

        String resolvedSource = resolveNodeKey(graph, source);
        String resolvedDestination = resolveNodeKey(graph, destination);

        if (resolvedSource == null) {
            throw new RouteNotFoundException("Source location not found in routing network: " + source);
        }
        if (resolvedDestination == null) {
            throw new RouteNotFoundException("Destination location not found in routing network: " + destination);
        }

        Map<String, Double> distances = new HashMap<>();
        Map<String, String> previous = new HashMap<>();
        Map<String, Double> legWeightToNode = new HashMap<>();
        Set<String> visited = new HashSet<>();
        PriorityQueue<NodeDistance> minHeap = new PriorityQueue<>();

        for (String node : graph.keySet()) {
            distances.put(node, Double.POSITIVE_INFINITY);
        }
        distances.put(resolvedSource, 0.0);
        minHeap.offer(new NodeDistance(resolvedSource, 0.0));

        while (!minHeap.isEmpty()) {
            NodeDistance current = minHeap.poll();
            String currentNode = current.node();

            if (!visited.add(currentNode)) {
                continue;
            }
            if (currentNode.equals(resolvedDestination)) {
                break;
            }

            List<RoadEdge> neighbors = graph.getOrDefault(currentNode, List.of());
            for (RoadEdge edge : neighbors) {
                if (edge.weight() < 0) {
                    throw new IllegalArgumentException("Dijkstra's algorithm does not support negative edge weights.");
                }
                if (visited.contains(edge.target())) {
                    continue;
                }
                double candidateDist = distances.get(currentNode) + edge.weight();
                if (candidateDist < distances.getOrDefault(edge.target(), Double.POSITIVE_INFINITY)) {
                    distances.put(edge.target(), candidateDist);
                    previous.put(edge.target(), currentNode);
                    legWeightToNode.put(edge.target(), edge.weight());
                    minHeap.offer(new NodeDistance(edge.target(), candidateDist));
                }
            }
        }

        double totalDistance = distances.getOrDefault(resolvedDestination, Double.POSITIVE_INFINITY);
        if (Double.isInfinite(totalDistance)) {
            throw new RouteNotFoundException(
                "No reachable relief route from '%s' to '%s'.".formatted(resolvedSource, resolvedDestination)
            );
        }

        List<String> path = new ArrayList<>();
        List<RouteEdgeDto> legs = new ArrayList<>();
        String step = resolvedDestination;
        while (step != null) {
            path.add(step);
            String prev = previous.get(step);
            if (prev != null) {
                legs.add(new RouteEdgeDto(prev, step, roundTwoDecimals(legWeightToNode.get(step))));
            }
            step = prev;
        }
        Collections.reverse(path);
        Collections.reverse(legs);

        return new ShortestPathResult(
            resolvedSource,
            resolvedDestination,
            roundTwoDecimals(totalDistance),
            path,
            legs
        );
    }

    private String resolveNodeKey(Map<String, List<RoadEdge>> graph, String candidate) {
        if (candidate == null) {
            return null;
        }
        if (graph.containsKey(candidate)) {
            return candidate;
        }
        for (String key : graph.keySet()) {
            if (key.equalsIgnoreCase(candidate.trim())) {
                return key;
            }
        }
        return null;
    }

    private double roundTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
