# Dark Warehouse Automation Hub - 360° EWM Runbook

## 1) Functional Scope
This demo simulates SAP EWM-like warehouse orchestration in a dark warehouse setup:

- **Stock visibility** (`/api/ewm/stock-check`)
- **Task lifecycle update** (`/api/ewm/task-update`)
- **Exception management** (`/api/ewm/exception`)

## 2) Process Narrative (HR-Friendly)
The system models a complete warehouse control loop:

1. **Inventory check** is requested for a material.
2. If stock is below threshold, a **proactive webhook alert** is sent to n8n for workflow automation.
3. A robot reports task completion, and the task transitions from **PENDING -> COMPLETED**.
4. If n8n reports a physical blockage, the system marks the robot/task as **BLOCKED** and escalates through a custom exception.
5. The custom exception is centrally handled, logged, and forwarded to a **mock Telegram webhook** for operational visibility.

## 3) Data Model Mapping
- `WarehouseTask`: operational task state by bin location.
- `Stock`: material availability and replenishment threshold.
- `Robot`: robot operational status and assigned task.

## 4) Integration Points
- **n8n Webhook**: low stock event emission.
- **SAP Cloud SDK (Mocked)**: task completion sync placeholder.
- **Telegram Webhook (Mocked)**: critical blockage alerting.

## 5) Demo Sequence
Use either:
- `docs/ewm-api.postman_collection.json` in Postman, or
- `docs/ewm-api-demo.http` in VS Code REST Client.

Run in this order:
1. Stock check for `MAT-1000`.
2. Task update for `taskId=1`, `robotId=RB-01`.
3. Exception call with reason `Physical Blockage`.

## 6) Expected Outcomes
- Stock check response includes `belowThreshold=true` for low stock data.
- Task update response returns task with `status=COMPLETED`.
- Exception call returns HTTP `409 CONFLICT` with blockage payload, while logging and alert webhook handling are triggered.

## 7) Notes for Interview/HR Explanation
Position this as a **closed-loop warehouse decision engine**:
- **Sense** (stock and robot signals)
- **Decide** (lifecycle validation and exception rules)
- **Act** (status update + webhook orchestration)
- **Escalate** (exception alerting to operations channels)
