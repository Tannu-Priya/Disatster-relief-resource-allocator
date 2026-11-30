package com.helpinghand.relief.service;

import com.helpinghand.relief.dsa.DijkstraRouter;
import com.helpinghand.relief.dsa.DijkstraRouter.RoadEdge;
import com.helpinghand.relief.dsa.DijkstraRouter.ShortestPathResult;
import com.helpinghand.relief.dto.OperationalDtos.ReliefHubDto;
import com.helpinghand.relief.dto.OperationalDtos.RouteEdgeDto;
import com.helpinghand.relief.dto.OperationalDtos.ShortestRouteResponse;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.stereotype.Service;

/**
 * Manages the relief logistics graph using {@link HashMap} and calculates shortest routes
 * via {@link DijkstraRouter}.
 */
@Service
public class RoutingService {

    private final DijkstraRouter dijkstraRouter;
    private final Map<String, ReliefHubDto> hubsByName = new LinkedHashMap<>();
    private final Map<String, List<RoadEdge>> defaultNetwork = new HashMap<>();

    public RoutingService(DijkstraRouter dijkstraRouter) {
        this.dijkstraRouter = dijkstraRouter;
        initializeDefaultNetwork();
    }

    private void initializeDefaultNetwork() {
        registerHub(new ReliefHubDto("Delhi", 28.6139, 77.2090, "Delhi Shelter & Command Hub"));
        registerHub(new ReliefHubDto("Jaipur", 26.9124, 75.7873, "Jaipur Supply Depot"));
        registerHub(new ReliefHubDto("Ahmedabad", 23.0225, 72.5714, "Ahmedabad Logistics Center"));
        registerHub(new ReliefHubDto("Mumbai", 19.0760, 72.8777, "Mumbai Water Supply"));
        registerHub(new ReliefHubDto("Pune", 18.5204, 73.8567, "Pune Rapid Response"));
        registerHub(new ReliefHubDto("Hyderabad", 17.3850, 78.4867, "Hyderabad Central Warehouse"));
        registerHub(new ReliefHubDto("Chennai", 13.0827, 80.2707, "Chennai Medical Relief"));
        registerHub(new ReliefHubDto("Bengaluru", 12.9716, 77.5946, "Bengaluru Airlift Base"));
        registerHub(new ReliefHubDto("Kolkata", 22.5726, 88.3639, "Kolkata Flood Relief Hub"));
        registerHub(new ReliefHubDto("Bhopal", 23.2599, 77.4126, "Bhopal Transit Hub"));

        addBidirectionalEdge("Delhi", "Jaipur", 281);
        addBidirectionalEdge("Delhi", "Bhopal", 789);
        addBidirectionalEdge("Delhi", "Kolkata", 1530);
        addBidirectionalEdge("Jaipur", "Ahmedabad", 657);
        addBidirectionalEdge("Jaipur", "Bhopal", 595);
        addBidirectionalEdge("Ahmedabad", "Mumbai", 524);
        addBidirectionalEdge("Mumbai", "Pune", 149);
        addBidirectionalEdge("Pune", "Hyderabad", 560);
        addBidirectionalEdge("Pune", "Bengaluru", 842);
        addBidirectionalEdge("Bhopal", "Mumbai", 775);
        addBidirectionalEdge("Bhopal", "Hyderabad", 850);
        addBidirectionalEdge("Bhopal", "Kolkata", 1435);
        addBidirectionalEdge("Hyderabad", "Bengaluru", 570);
        addBidirectionalEdge("Hyderabad", "Chennai", 627);
        addBidirectionalEdge("Hyderabad", "Kolkata", 1485);
        addBidirectionalEdge("Bengaluru", "Chennai", 346);
        addBidirectionalEdge("Chennai", "Kolkata", 1665);
    }

    private void registerHub(ReliefHubDto hub) {
        hubsByName.put(hub.name(), hub);
        defaultNetwork.putIfAbsent(hub.name(), new ArrayList<>());
    }

    private void addBidirectionalEdge(String from, String to, double distanceKm) {
        defaultNetwork.computeIfAbsent(from, k -> new ArrayList<>()).add(new RoadEdge(to, distanceKm));
        defaultNetwork.computeIfAbsent(to, k -> new ArrayList<>()).add(new RoadEdge(from, distanceKm));
    }

    public List<ReliefHubDto> getAllHubs() {
        return List.copyOf(hubsByName.values());
    }

    public List<RouteEdgeDto> getNetworkEdges() {
        List<RouteEdgeDto> edges = new ArrayList<>();
        defaultNetwork.forEach((from, list) -> {
            for (RoadEdge edge : list) {
                if (from.compareTo(edge.target()) < 0) {
                    edges.add(new RouteEdgeDto(from, edge.target(), edge.weight()));
                }
            }
        });
        return edges;
    }

    public ShortestRouteResponse calculateShortestRoute(
            String from,
            String to,
            Map<String, Map<String, Double>> customGraph) {

        Map<String, List<RoadEdge>> graphToUse;
        if (customGraph != null && !customGraph.isEmpty()) {
            graphToUse = new HashMap<>();
            customGraph.forEach((node, neighbors) -> {
                List<RoadEdge> edges = new ArrayList<>();
                if (neighbors != null) {
                    neighbors.forEach((target, weight) -> {
                        if (weight != null) {
                            edges.add(new RoadEdge(target, weight));
                            graphToUse.putIfAbsent(target, new ArrayList<>());
                        }
                    });
                }
                graphToUse.put(node, edges);
            });
        } else {
            graphToUse = defaultNetwork;
        }

        ShortestPathResult result = dijkstraRouter.findShortestPath(graphToUse, from, to);
        List<ReliefHubDto> waypoints = result.path().stream()
            .map(hubsByName::get)
            .filter(Objects::nonNull)
            .toList();

        return new ShortestRouteResponse(
            result.source(),
            result.destination(),
            result.totalDistance(),
            result.path(),
            result.legs(),
            waypoints
        );
    }
}
