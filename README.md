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

## Quick Test (PowerShell)

```powershell
Invoke-RestMethod -Uri http://localhost:8081/api/ewm/stock-check -Method Post -ContentType "application/json" -Body '{"materialId":"MAT-1000"}'
```

This is a Maven/Spring Boot project. Use `mvnw` commands, not npm.

## Demo Assets

- Postman: `docs/ewm-api.postman_collection.json`
- REST Client: `docs/ewm-api-demo.http`
- Runbook: `docs/EWM-360-RUNBOOK.md`
