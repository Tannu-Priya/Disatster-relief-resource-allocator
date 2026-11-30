package com.helpinghand.relief;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.helpinghand.relief.dsa.DijkstraRouter;
import com.helpinghand.relief.dsa.DijkstraRouter.RoadEdge;
import com.helpinghand.relief.dsa.DijkstraRouter.ShortestPathResult;
import com.helpinghand.relief.dsa.GreedyResourceDistributor;
import com.helpinghand.relief.dsa.GreedyResourceDistributor.GreedyOutcome;
import com.helpinghand.relief.dsa.PriorityAllocationQueue;
import com.helpinghand.relief.dto.AllocationDtos.GreedyZoneDemand;
import com.helpinghand.relief.exception.RouteNotFoundException;
import com.helpinghand.relief.model.ResourceRequest;
import com.helpinghand.relief.model.enums.SeverityLevel;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class DsaAlgorithmsTest {

    @Test
    void priorityQueueOrdersBySeverityThenUrgencyThenTimestamp() {
        PriorityAllocationQueue pq = new PriorityAllocationQueue();

        ResourceRequest low = new ResourceRequest();
        low.setId(1L);
        low.setRequesterName("Zone Low");
        low.setSeverity(SeverityLevel.LOW);
        low.setUrgencyScore(120);
        low.setCreatedAt(Instant.parse("2026-01-01T10:00:00Z"));

        ResourceRequest critical = new ResourceRequest();
        critical.setId(2L);
        critical.setRequesterName("Zone Critical");
        critical.setSeverity(SeverityLevel.CRITICAL);
        critical.setUrgencyScore(480);
        critical.setCreatedAt(Instant.parse("2026-01-01T10:05:00Z"));

        ResourceRequest high = new ResourceRequest();
        high.setId(3L);
        high.setRequesterName("Zone High");
        high.setSeverity(SeverityLevel.HIGH);
        high.setUrgencyScore(350);
        high.setCreatedAt(Instant.parse("2026-01-01T10:02:00Z"));

        pq.enqueue(low);
        pq.enqueue(critical);
        pq.enqueue(high);

        assertEquals("Zone Critical", pq.pollNext().orElseThrow().getRequesterName());
        assertEquals("Zone High", pq.pollNext().orElseThrow().getRequesterName());
        assertEquals("Zone Low", pq.pollNext().orElseThrow().getRequesterName());
    }

    @Test
    void greedyDistributorMaximizesHighImpactZones() {
        GreedyResourceDistributor distributor = new GreedyResourceDistributor();
        List<GreedyZoneDemand> demands = List.of(
            new GreedyZoneDemand("Low Priority Big", SeverityLevel.LOW, 50, 50),
            new GreedyZoneDemand("Critical Compact", SeverityLevel.CRITICAL, 300, 30),
            new GreedyZoneDemand("High Priority Mid", SeverityLevel.HIGH, 200, 40)
        );

        GreedyOutcome outcome = distributor.distributeAcrossZones(50, demands);

        assertEquals(50, outcome.totalAllocated());
        assertEquals(0, outcome.remainingSupply());
        assertEquals("Critical Compact", outcome.allocations().get(0).zoneName());
        assertEquals(30, outcome.allocations().get(0).allocatedUnits());
        assertTrue(outcome.allocations().get(0).fullySatisfied());
        assertEquals("High Priority Mid", outcome.allocations().get(1).zoneName());
        assertEquals(20, outcome.allocations().get(1).allocatedUnits());
    }

    @Test
    void dijkstraFindsShortestPathAndRejectsInvalidRoutes() {
        DijkstraRouter router = new DijkstraRouter();
        Map<String, List<RoadEdge>> graph = Map.of(
            "A", List.of(new RoadEdge("B", 2), new RoadEdge("C", 4)),
            "B", List.of(new RoadEdge("C", 1), new RoadEdge("D", 7)),
            "C", List.of(new RoadEdge("E", 3)),
            "D", List.of(new RoadEdge("F", 1)),
            "E", List.of(new RoadEdge("D", 2), new RoadEdge("F", 5)),
            "F", List.of(),
            "Z", List.of()
        );

        ShortestPathResult result = router.findShortestPath(graph, "A", "F");
        assertEquals(9.0, result.totalDistance());
        assertEquals(List.of("A", "B", "C", "E", "D", "F"), result.path());

        assertThrows(RouteNotFoundException.class, () -> router.findShortestPath(graph, "A", "Z"));
        assertThrows(RouteNotFoundException.class, () -> router.findShortestPath(graph, "A", "UNKNOWN"));
    }
}
