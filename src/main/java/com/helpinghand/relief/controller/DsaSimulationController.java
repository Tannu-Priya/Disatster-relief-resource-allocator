package com.helpinghand.relief.controller;

import com.helpinghand.relief.dsa.ReliefDsaSimulator;
import com.helpinghand.relief.dsa.ReliefDsaSimulator.ZoneTreeNode;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dsa")
public class DsaSimulationController {

    private final ReliefDsaSimulator simulator;

    public DsaSimulationController(ReliefDsaSimulator simulator) {
        this.simulator = simulator;
    }

    @GetMapping("/queue")
    public Map<String, Object> getQueue() {
        List<String> items = simulator.getHelpQueueSnapshot();
        return Map.of("items", items, "pending", items.size());
    }

    @PostMapping("/queue/enqueue")
    public Map<String, Object> enqueue(@RequestBody(required = false) Map<String, String> payload) {
        String label = payload != null ? payload.get("label") : null;
        List<String> items = simulator.enqueueHelpRequest(label);
        return Map.of("items", items, "pending", items.size());
    }

    @PostMapping("/queue/dequeue")
    public Map<String, Object> dequeue() {
        String served = simulator.dequeueHelpRequest();
        List<String> items = simulator.getHelpQueueSnapshot();
        return Map.of("served", served != null ? served : "", "items", items, "pending", items.size());
    }

    @GetMapping("/stack")
    public Map<String, Object> getStack() {
        return Map.of("items", simulator.getAllocationStackSnapshot());
    }

    @PostMapping("/stack/push")
    public Map<String, Object> push(@RequestBody(required = false) Map<String, String> payload) {
        String label = payload != null ? payload.get("label") : null;
        return Map.of("items", simulator.pushAllocation(label));
    }

    @PostMapping("/stack/pop")
    public Map<String, Object> pop() {
        String popped = simulator.popAllocation();
        return Map.of("popped", popped != null ? popped : "", "items", simulator.getAllocationStackSnapshot());
    }

    @GetMapping("/linked-list")
    public Map<String, Object> getResourceFlow() {
        List<String> items = simulator.getResourceFlow();
        String flowText = String.join(" -> ", items) + " -> null";
        return Map.of("items", items, "display", flowText);
    }

    @GetMapping("/tree")
    public Map<String, Object> getZoneTree() {
        ZoneTreeNode root = simulator.getZoneTree();
        return Map.of("tree", root, "display", simulator.getZoneTreeText());
    }
}
