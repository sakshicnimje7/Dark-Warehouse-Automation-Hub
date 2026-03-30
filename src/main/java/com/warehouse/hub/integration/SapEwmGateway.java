package com.warehouse.hub.integration;

import com.warehouse.hub.model.WarehouseTask;

public interface SapEwmGateway {

    void syncTaskCompletion(WarehouseTask task, String robotId);
}
