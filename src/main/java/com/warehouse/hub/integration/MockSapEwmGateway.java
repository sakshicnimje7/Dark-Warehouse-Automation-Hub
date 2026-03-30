package com.warehouse.hub.integration;

import com.warehouse.hub.model.WarehouseTask;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class MockSapEwmGateway implements SapEwmGateway {

    private static final Logger logger = LoggerFactory.getLogger(MockSapEwmGateway.class);

    @Override
    public void syncTaskCompletion(WarehouseTask task, String robotId) {
        logger.info("[MOCK SAP SDK] Syncing task {} with status {} from robot {}", task.getId(), task.getStatus(), robotId);
    }
}
