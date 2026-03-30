# Dark Warehouse Automation Hub - 360° EWM Runbook

## 1) Functional Scope
This demo simulates SAP EWM-like warehouse orchestration in a dark warehouse setup:

- **Stock visibility** (`/api/ewm/stock-check`)
- **Task lifecycle update** (`/api/ewm/task-update`)
- **Exception management** (`/api/ewm/exception`)
- **Realtime operations stream** (`/api/ewm/events`)
- **Scheduled stock monitoring** (auto low-stock checks + alert de-duplication)

## 2) Process Narrative (HR-Friendly)
The system models a complete warehouse control loop:

1. **Inventory check** is requested for a material.
2. If stock is below threshold, a **proactive webhook alert** is sent to n8n for workflow automation.
3. A scheduled monitor continuously scans stock levels and triggers low-stock alerts automatically (not only manual API calls).
4. A robot reports task completion, and the task transitions from **PENDING -> COMPLETED**.
5. If n8n reports a physical blockage, the system marks the robot/task as **BLOCKED** and escalates through a custom exception.
6. The custom exception is centrally handled, logged, and forwarded to **both n8n and mock Telegram webhooks** for operational visibility.
7. Every lifecycle stage emits realtime events to the cockpit stream for live operational tracking.

## 3) Data Model Mapping
- `WarehouseTask`: operational task state by bin location.
- `Stock`: material availability and replenishment threshold.
- `Robot`: robot operational status and assigned task.

## 4) Integration Points
- **n8n Webhook**: low stock event emission + blockage escalation forwarding.
- **SAP Cloud SDK (Mocked)**: task completion sync placeholder.
- **Telegram Webhook (Mocked)**: critical blockage alerting.
- **SSE Stream**: live process events over `text/event-stream`.

### n8n Wiring Notes
- n8n endpoint is configurable through `N8N_WEBHOOK_URL`.
- Optional shared-secret header is supported via `X-EWM-Token` (configured by `N8N_AUTH_TOKEN`).
- Stock low-threshold and blockage events are both forwarded to n8n.

## 5) Demo Sequence
Use either:
- `docs/ewm-api.postman_collection.json` in Postman, or
- `docs/ewm-api-demo.http` in VS Code REST Client.

Run in this order:
1. Stock check for `MAT-1000`.
2. Task update for `taskId=1`, `robotId=RB-01`.
3. Exception call with reason `Physical Blockage`.
4. Open `/sap-ui5.html` and observe live events in the response console.

## 6) Expected Outcomes
- Stock check response includes `belowThreshold=true` for low stock data.
- Task update response returns task with `status=COMPLETED`.
- Exception call returns HTTP `409 CONFLICT` with blockage payload, while logging and dual-channel alert webhook handling are triggered.
- Realtime stream emits `SENSE`, `DECIDE_ACT`, and `ESCALATE` events as operations execute.

## 7) Notes for Interview/HR Explanation
Position this as a **closed-loop warehouse decision engine**:
- **Sense** (stock and robot signals)
- **Decide** (lifecycle validation and exception rules)
- **Act** (status update + webhook orchestration)
- **Escalate** (exception alerting to operations channels)
