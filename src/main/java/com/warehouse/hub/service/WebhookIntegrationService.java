package com.warehouse.hub.service;

import com.warehouse.hub.exception.WarehouseBlockageException;
import com.warehouse.hub.model.Stock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class WebhookIntegrationService {

    private static final Logger logger = LoggerFactory.getLogger(WebhookIntegrationService.class);

    private final RestTemplate restTemplate;
    private final String n8nWebhookUrl;
    private final String telegramWebhookUrl;

    public WebhookIntegrationService(RestTemplate restTemplate,
                                     @Value("${integration.n8n.webhook-url}") String n8nWebhookUrl,
                                     @Value("${integration.telegram.webhook-url}") String telegramWebhookUrl) {
        this.restTemplate = restTemplate;
        this.n8nWebhookUrl = n8nWebhookUrl;
        this.telegramWebhookUrl = telegramWebhookUrl;
    }

    public void sendLowStockAlert(Stock stock) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("event", "LOW_STOCK");
        payload.put("materialId", stock.getMaterialId());
        payload.put("quantity", stock.getQuantity());
        payload.put("threshold", stock.getThreshold());

        postSafely(n8nWebhookUrl, payload, "n8n low stock webhook");
    }

    public void sendTelegramBlockageAlert(WarehouseBlockageException exception) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("event", "WAREHOUSE_BLOCKAGE");
        payload.put("robotId", exception.getRobotId());
        payload.put("binLocation", exception.getBinLocation());
        payload.put("message", exception.getMessage());

        postSafely(n8nWebhookUrl, payload, "n8n blockage webhook");
        postSafely(telegramWebhookUrl, payload, "Telegram blockage webhook");
    }

    private void postSafely(String url, Map<String, Object> payload, String channel) {
        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, payload, String.class);
            logger.info("Webhook sent to {}. HTTP status: {}", channel, response.getStatusCode());
        } catch (Exception ex) {
            logger.warn("Failed to send payload to {} at {}. Reason: {}", channel, url, ex.getMessage());
        }
    }
}
