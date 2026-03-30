package com.warehouse.hub.controller;

import com.warehouse.hub.exception.WarehouseBlockageException;
import com.warehouse.hub.service.WebhookIntegrationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private final WebhookIntegrationService webhookIntegrationService;

    public GlobalExceptionHandler(WebhookIntegrationService webhookIntegrationService) {
        this.webhookIntegrationService = webhookIntegrationService;
    }

    @ExceptionHandler(WarehouseBlockageException.class)
    public ResponseEntity<Map<String, Object>> handleWarehouseBlockage(WarehouseBlockageException ex) {
        logger.error("WAREHOUSE BLOCKAGE | robot={} | bin={} | message={}", ex.getRobotId(), ex.getBinLocation(), ex.getMessage());

        webhookIntegrationService.sendTelegramBlockageAlert(ex);

        Map<String, Object> response = new HashMap<>();
        response.put("error", "WAREHOUSE_BLOCKAGE");
        response.put("robotId", ex.getRobotId());
        response.put("binLocation", ex.getBinLocation());
        response.put("message", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public ResponseEntity<Map<String, String>> handleBusinessErrors(RuntimeException ex) {
        Map<String, String> response = new HashMap<>();
        response.put("error", ex.getClass().getSimpleName());
        response.put("message", ex.getMessage());
        return ResponseEntity.badRequest().body(response);
    }
}
