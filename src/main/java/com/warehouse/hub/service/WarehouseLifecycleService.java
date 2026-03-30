package com.warehouse.hub.service;

import com.warehouse.hub.dto.ExceptionNotificationRequest;
import com.warehouse.hub.dto.StockCheckResponse;
import com.warehouse.hub.dto.TaskUpdateRequest;
import com.warehouse.hub.exception.WarehouseBlockageException;
import com.warehouse.hub.integration.SapEwmGateway;
import com.warehouse.hub.model.Robot;
import com.warehouse.hub.model.Stock;
import com.warehouse.hub.model.TaskStatus;
import com.warehouse.hub.model.WarehouseTask;
import com.warehouse.hub.repository.RobotRepository;
import com.warehouse.hub.repository.StockRepository;
import com.warehouse.hub.repository.WarehouseTaskRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
/**
 * Core 360-degree EWM orchestration service.
 *
 * Process view:
 * - Inventory control: checks stock and raises low-stock events to n8n.
 * - Task execution: validates and completes warehouse tasks from robot updates.
 * - Exception management: blocks robot/task flow on physical disturbance and escalates.
 */
public class WarehouseLifecycleService {

    private final StockRepository stockRepository;
    private final WarehouseTaskRepository warehouseTaskRepository;
    private final RobotRepository robotRepository;
    private final WebhookIntegrationService webhookIntegrationService;
    private final SapEwmGateway sapEwmGateway;
    private final RealtimeOpsStreamService realtimeOpsStreamService;

    public WarehouseLifecycleService(StockRepository stockRepository,
                                     WarehouseTaskRepository warehouseTaskRepository,
                                     RobotRepository robotRepository,
                                     WebhookIntegrationService webhookIntegrationService,
                                     SapEwmGateway sapEwmGateway,
                                     RealtimeOpsStreamService realtimeOpsStreamService) {
        this.stockRepository = stockRepository;
        this.warehouseTaskRepository = warehouseTaskRepository;
        this.robotRepository = robotRepository;
        this.webhookIntegrationService = webhookIntegrationService;
        this.sapEwmGateway = sapEwmGateway;
        this.realtimeOpsStreamService = realtimeOpsStreamService;
    }

    @Transactional
    /**
     * Simulates EWM stock visibility.
     * Triggers an outbound n8n alert whenever quantity is below threshold.
     */
    public StockCheckResponse stockCheck(String materialId) {
        Stock stock = stockRepository.findById(materialId)
                .orElseThrow(() -> new IllegalArgumentException("Material not found: " + materialId));

        boolean belowThreshold = evaluateAndAlertLowStock(stock);

        StockCheckResponse response = new StockCheckResponse();
        response.setMaterialId(stock.getMaterialId());
        response.setQuantity(stock.getQuantity());
        response.setThreshold(stock.getThreshold());
        response.setBelowThreshold(belowThreshold);

        realtimeOpsStreamService.publish("SENSE", "STOCK_CHECK", response);
        return response;
    }

    @Scheduled(fixedDelayString = "${monitoring.stock.fixed-delay-ms:15000}")
    @Transactional
    public void monitorLowStockLevels() {
        List<Stock> stocks = stockRepository.findAll();
        for (Stock stock : stocks) {
            boolean belowThreshold = evaluateAndAlertLowStock(stock);
            if (belowThreshold) {
                Map<String, Object> payload = new LinkedHashMap<>();
                payload.put("materialId", stock.getMaterialId());
                payload.put("quantity", stock.getQuantity());
                payload.put("threshold", stock.getThreshold());
                payload.put("alertActive", stock.getLowStockAlertActive());
                realtimeOpsStreamService.publish("SENSE", "LOW_STOCK_MONITOR", payload);
            }
        }
    }

    @Transactional
    /**
     * Simulates robot confirmation of warehouse task completion.
     * Allowed lifecycle transition: PENDING -> COMPLETED.
     */
    public WarehouseTask updateTaskStatus(TaskUpdateRequest request) {
        WarehouseTask task = warehouseTaskRepository.findById(request.getTaskId())
                .orElseThrow(() -> new IllegalArgumentException("Task not found: " + request.getTaskId()));

        if (task.getStatus() != TaskStatus.PENDING) {
            throw new IllegalStateException("Task can be completed only from PENDING state");
        }

        Robot robot = robotRepository.findById(request.getRobotId())
                .orElseThrow(() -> new IllegalArgumentException("Robot not found: " + request.getRobotId()));

        if (Boolean.TRUE.equals(robot.getIsBlocked())) {
            throw new IllegalStateException("Blocked robot cannot complete task: " + robot.getRobotId());
        }

        task.setStatus(TaskStatus.COMPLETED);
        robot.setCurrentTask(task.getId());

        warehouseTaskRepository.save(task);
        robotRepository.save(robot);

        sapEwmGateway.syncTaskCompletion(task, robot.getRobotId());

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("taskId", task.getId());
        payload.put("status", task.getStatus());
        payload.put("robotId", robot.getRobotId());
        realtimeOpsStreamService.publish("DECIDE_ACT", "TASK_COMPLETED", payload);
        return task;
    }

    @Transactional
    /**
     * Handles physical blockage notifications.
     * Marks robot/task as blocked and raises a domain exception for escalation.
     */
    public void reportPhysicalBlockage(ExceptionNotificationRequest request) {
        Robot robot = robotRepository.findById(request.getRobotId())
                .orElseThrow(() -> new IllegalArgumentException("Robot not found: " + request.getRobotId()));

        robot.setIsBlocked(true);
        robotRepository.save(robot);

        if (robot.getCurrentTask() != null) {
            warehouseTaskRepository.findById(robot.getCurrentTask()).ifPresent(task -> {
                task.setStatus(TaskStatus.BLOCKED);
                warehouseTaskRepository.save(task);
            });
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("robotId", request.getRobotId());
        payload.put("binLocation", request.getBinLocation());
        payload.put("reason", request.getReason());
        realtimeOpsStreamService.publish("ESCALATE", "BLOCKAGE_REPORTED", payload);

        throw new WarehouseBlockageException(
                "Physical blockage detected: " + request.getReason(),
                request.getRobotId(),
                request.getBinLocation()
        );
    }

    private boolean evaluateAndAlertLowStock(Stock stock) {
        boolean belowThreshold = stock.getQuantity() < stock.getThreshold();
        boolean alertActive = Boolean.TRUE.equals(stock.getLowStockAlertActive());

        if (belowThreshold && !alertActive) {
            webhookIntegrationService.sendLowStockAlert(stock);
            stock.setLowStockAlertActive(true);
            stockRepository.save(stock);
        } else if (!belowThreshold && alertActive) {
            stock.setLowStockAlertActive(false);
            stockRepository.save(stock);
        }

        return belowThreshold;
    }
}
