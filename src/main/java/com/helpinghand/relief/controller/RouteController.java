package com.helpinghand.relief.controller;

import com.helpinghand.relief.dto.OperationalDtos.ReliefHubDto;
import com.helpinghand.relief.dto.OperationalDtos.RouteEdgeDto;
import com.helpinghand.relief.dto.OperationalDtos.ShortestRouteRequest;
import com.helpinghand.relief.dto.OperationalDtos.ShortestRouteResponse;
import com.helpinghand.relief.service.RoutingService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/routes")
@Validated
public class RouteController {

    private final RoutingService routingService;

    public RouteController(RoutingService routingService) {
        this.routingService = routingService;
    }

    @GetMapping("/hubs")
    public List<ReliefHubDto> getHubs() {
        return routingService.getAllHubs();
    }

    @GetMapping("/edges")
    public List<RouteEdgeDto> getEdges() {
        return routingService.getNetworkEdges();
    }

    @GetMapping("/shortest")
    public ShortestRouteResponse getShortestRoute(
            @RequestParam @NotBlank(message = "Source hub 'from' is required") String from,
            @RequestParam @NotBlank(message = "Destination hub 'to' is required") String to) {
        return routingService.calculateShortestRoute(from, to, null);
    }

    @PostMapping("/shortest")
    public ShortestRouteResponse calculateCustomShortestRoute(
            @Valid @RequestBody ShortestRouteRequest request) {
        return routingService.calculateShortestRoute(request.from(), request.to(), request.customGraph());
    }
}
