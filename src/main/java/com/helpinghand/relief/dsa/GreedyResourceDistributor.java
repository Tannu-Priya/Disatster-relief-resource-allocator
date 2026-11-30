package com.helpinghand.relief.dsa;

import com.helpinghand.relief.dto.AllocationDtos.GreedyZoneAllocation;
import com.helpinghand.relief.dto.AllocationDtos.GreedyZoneDemand;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Greedy Algorithm engine for disaster relief distribution.
 * Maximizes relief impact per unit of limited supply by prioritizing zones with the highest
 * severity-weighted victim impact per unit required.
 */
@Component
public class GreedyResourceDistributor {

    private record ScoredZone(GreedyZoneDemand demand, double efficiencyScore) {}

    public record GreedyOutcome(
        int totalAllocated,
        int totalUnfulfilled,
        int remainingSupply,
        List<GreedyZoneAllocation> allocations
    ) {}

    /**
     * Distributes {@code availableSupply} across competing disaster zones using a greedy strategy:
     * sort zones by (severityWeight * 100.0 * victimsCount) / neededUnits descending,
     * then allocate greedily up to each zone's demand.
     */
    public GreedyOutcome distributeAcrossZones(int availableSupply, List<GreedyZoneDemand> zones) {
        if (availableSupply < 0) {
            throw new IllegalArgumentException("Available supply cannot be negative.");
        }
        if (zones == null || zones.isEmpty()) {
            return new GreedyOutcome(0, 0, availableSupply, List.of());
        }

        List<ScoredZone> ranked = new ArrayList<>(zones.size());
        for (GreedyZoneDemand zone : zones) {
            double score = (zone.severity().getWeight() * 100.0 * zone.victimsCount()) / zone.neededUnits();
            ranked.add(new ScoredZone(zone, Math.round(score * 100.0) / 100.0));
        }

        ranked.sort(
            Comparator.comparingDouble(ScoredZone::efficiencyScore).reversed()
                .thenComparing(Comparator.comparingInt((ScoredZone z) -> z.demand().severity().getWeight()).reversed())
                .thenComparingInt(z -> z.demand().neededUnits())
        );

        int remaining = availableSupply;
        int totalAllocated = 0;
        int totalUnfulfilled = 0;
        List<GreedyZoneAllocation> allocations = new ArrayList<>(ranked.size());

        for (ScoredZone item : ranked) {
            GreedyZoneDemand demand = item.demand();
            int allocated = Math.min(remaining, demand.neededUnits());
            remaining -= allocated;
            totalAllocated += allocated;
            int deficit = demand.neededUnits() - allocated;
            totalUnfulfilled += deficit;

            allocations.add(new GreedyZoneAllocation(
                demand.zoneName(),
                demand.severity(),
                demand.victimsCount(),
                demand.neededUnits(),
                allocated,
                item.efficiencyScore(),
                deficit == 0
            ));
        }

        return new GreedyOutcome(totalAllocated, totalUnfulfilled, remaining, allocations);
    }
}
