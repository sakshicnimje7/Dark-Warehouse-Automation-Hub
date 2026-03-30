# Dark Warehouse Automation Hub

Java 17 + Spring Boot 3 demo that simulates a 360° SAP EWM warehouse lifecycle.

## Run (Windows PowerShell)

```powershell
$env:JAVA_HOME="C:\Program Files\Java\jdk-21"
.\mvnw.cmd clean spring-boot:run
```

App URL: `http://localhost:8081`
H2 Console: `http://localhost:8081/h2-console`

Use these H2 login values:
- JDBC URL: `jdbc:h2:mem:ewmdb`
- User Name: `sa`
- Password: *(leave blank)*

## Core APIs

### 1) Stock Check
`POST /api/ewm/stock-check`

```json
{
  "materialId": "MAT-1000"
}
```

### 2) Task Update
`POST /api/ewm/task-update`

```json
{
  "taskId": 1,
  "robotId": "RB-01"
}
```

### 3) Exception (Physical Blockage)
`POST /api/ewm/exception`

```json
{
  "robotId": "RB-01",
  "binLocation": "BIN-A1-01",
  "reason": "Physical Blockage"
}
```

### 4) Realtime Event Stream
`GET /api/ewm/events`

Returns a live `text/event-stream` feed with lifecycle events (`SENSE`, `DECIDE_ACT`, `ESCALATE`).

## Proactive Monitoring

- Scheduled stock monitoring runs every 15 seconds by default.
- First low-stock detection triggers webhook alert and sets an alert-active flag.
- Duplicate low-stock alerts are suppressed until stock recovers above threshold.
- Blockage escalation is forwarded to both n8n and Telegram webhook channels.

## n8n Integration Setup

1. Create an n8n workflow with a Webhook trigger (method: `POST`, path: `warehouse-events`).
2. Add optional token validation in n8n by checking header `X-EWM-Token`.
3. Set environment variables before running Spring Boot:

```powershell
$env:N8N_WEBHOOK_URL="http://localhost:5678/webhook/warehouse-events"
$env:N8N_AUTH_TOKEN="your-shared-secret"
$env:TELEGRAM_WEBHOOK_URL="https://your-telegram-adapter/webhook"
```

4. Run the app and trigger:
  - `POST /api/ewm/stock-check` for low stock workflow
  - `POST /api/ewm/exception` for blockage escalation workflow

## Quick Test (PowerShell)

```powershell
Invoke-RestMethod -Uri http://localhost:8081/api/ewm/stock-check -Method Post -ContentType "application/json" -Body '{"materialId":"MAT-1000"}'
```

This is a Maven/Spring Boot project. Use `mvnw` commands, not npm.

## Demo Assets

- Postman: `docs/ewm-api.postman_collection.json`
- REST Client: `docs/ewm-api-demo.http`
- Runbook: `docs/EWM-360-RUNBOOK.md`
