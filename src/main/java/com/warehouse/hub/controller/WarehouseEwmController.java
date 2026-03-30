package com.warehouse.hub.controller;

import com.warehouse.hub.dto.ExceptionNotificationRequest;
import com.warehouse.hub.dto.StockCheckRequest;
import com.warehouse.hub.dto.StockCheckResponse;
import com.warehouse.hub.dto.TaskUpdateRequest;
import com.warehouse.hub.model.WarehouseTask;
import com.warehouse.hub.service.RealtimeOpsStreamService;
import com.warehouse.hub.service.WarehouseLifecycleService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 360-degree EWM API facade.
 *
 * This controller exposes three key process touchpoints that emulate SAP EWM orchestration:
 * 1) Inventory visibility (stock-check),
 * 2) Task lifecycle confirmation from robot execution (task-update),
 * 3) Exception channel for warehouse disturbances via n8n (exception).
 */
@RestController
@RequestMapping("/api/ewm")
public class WarehouseEwmController {

    private final WarehouseLifecycleService warehouseLifecycleService;
    private final RealtimeOpsStreamService realtimeOpsStreamService;

    public WarehouseEwmController(WarehouseLifecycleService warehouseLifecycleService,
                                  RealtimeOpsStreamService realtimeOpsStreamService) {
        this.warehouseLifecycleService = warehouseLifecycleService;
        this.realtimeOpsStreamService = realtimeOpsStreamService;
    }

    @GetMapping
    public Map<String, Object> apiHome() {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("service", "Dark Warehouse Automation Hub");
        response.put("status", "running");
        response.put("message", "Use POST endpoints below for EWM lifecycle operations.");

        Map<String, String> endpoints = new LinkedHashMap<>();
        endpoints.put("stockCheck", "POST /api/ewm/stock-check");
        endpoints.put("taskUpdate", "POST /api/ewm/task-update");
        endpoints.put("exception", "POST /api/ewm/exception");
        endpoints.put("eventStream", "GET /api/ewm/events (text/event-stream)");
        response.put("endpoints", endpoints);

        return response;
    }

    @PostMapping("/stock-check")
    public StockCheckResponse stockCheck(@Valid @RequestBody StockCheckRequest request) {
        return warehouseLifecycleService.stockCheck(request.getMaterialId());
    }

    @PostMapping("/task-update")
    public WarehouseTask taskUpdate(@Valid @RequestBody TaskUpdateRequest request) {
        return warehouseLifecycleService.updateTaskStatus(request);
    }

    @PostMapping("/exception")
    public void reportException(@Valid @RequestBody ExceptionNotificationRequest request) {
        warehouseLifecycleService.reportPhysicalBlockage(request);
    }

    @GetMapping(value = "/events", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamEvents() {
        return realtimeOpsStreamService.subscribe();
    }
}
