# 快速開始指南：SAGA 銷售編排系統

**日期**: 2025-12-05
**功能分支**: `001-saga-sales-orchestration`

## 先決條件

- Java 17 或更高版本
- Gradle 8.x
- Docker & Docker Compose（選用，用於生產環境資料庫）
- IDE（建議 IntelliJ IDEA）

## 專案設定

### 1. 複製專案

```bash
git clone <repository-url>
cd saga-camunda
git checkout 001-saga-sales-orchestration
```

### 2. 建置專案

```bash
# 建置所有模組
./gradlew build

# 跳過測試（快速建置）
./gradlew build -x test
```

### 3. 啟動服務

#### 開發模式（使用 H2 內嵌資料庫）

```bash
# 啟動銷售微服務（含 Camunda 引擎）
./gradlew :services:sales-service:bootRun

# 在新終端機啟動支付微服務
./gradlew :services:payment-service:bootRun

# 在新終端機啟動庫存微服務
./gradlew :services:inventory-service:bootRun
```

#### 使用 Docker Compose

```bash
# 啟動所有服務
docker-compose up -d

# 檢視日誌
docker-compose logs -f
```

## 服務端點

| 服務 | 端點 | 說明 |
|------|------|------|
| 銷售微服務 | http://localhost:8080 | SAGA 協調者 |
| 支付微服務 | http://localhost:8081 | 支付處理 |
| 庫存微服務 | http://localhost:8082 | 庫存管理 |
| Camunda Cockpit | http://localhost:8080/camunda | 流程監控 |
| H2 Console (銷售) | http://localhost:8080/h2-console | 資料庫管理 |

### H2 Console 連線設定

```
JDBC URL: jdbc:h2:mem:salesdb
User: sa
Password: (空白)
```

## 快速測試

### 1. 成功訂購流程

```bash
# 建立訂單
curl -X POST http://localhost:8080/api/v1/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "CUST-001",
    "productId": "IPHONE-17",
    "quantity": 1
  }'
```

預期回應：
```json
{
  "orderId": "550e8400-e29b-41d4-a716-446655440000",
  "customerId": "CUST-001",
  "productId": "IPHONE-17",
  "productName": "iPhone 17",
  "quantity": 1,
  "amount": 35000,
  "status": "PENDING",
  "createdAt": "2025-12-05T10:00:00"
}
```

### 2. 查詢訂單狀態

```bash
curl http://localhost:8080/api/v1/orders/{orderId}
```

等待數秒後，狀態應變更為 `CONFIRMED`。

### 3. 查詢 SAGA 事件歷程

```bash
curl http://localhost:8080/api/v1/orders/{orderId}/events
```

### 4. 測試失敗情境（額度不足）

```bash
# 設定測試客戶額度不足
curl -X POST http://localhost:8081/api/v1/test/set-credit \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "CUST-002",
    "creditLimit": 1000
  }'

# 建立超過額度的訂單
curl -X POST http://localhost:8080/api/v1/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "CUST-002",
    "productId": "IPHONE-17",
    "quantity": 1
  }'
```

預期：訂單狀態變更為 `CANCELLED`。

### 5. 測試逾時情境

```bash
# 設定支付服務延遲回應
curl -X POST http://localhost:8081/api/v1/test/set-delay \
  -H "Content-Type: application/json" \
  -d '{
    "delayMs": 20000
  }'

# 建立訂單
curl -X POST http://localhost:8080/api/v1/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "CUST-001",
    "productId": "IPHONE-17",
    "quantity": 1
  }'
```

預期：15 秒後訂單狀態變更為 `CANCELLED_TIMEOUT`。

## 監控與除錯

### Camunda Cockpit

1. 開啟 http://localhost:8080/camunda
2. 預設帳號: `admin` / `admin`
3. 功能：
   - 查看執行中的流程實例
   - 檢視流程變數
   - 處理 Incident（重試耗盡的任務）

### 應用程式日誌

```bash
# 查看銷售服務日誌
tail -f services/sales-service/logs/application.log

# Docker 模式
docker-compose logs -f sales-service
```

### 健康檢查

```bash
# 銷售服務
curl http://localhost:8080/actuator/health

# 支付服務
curl http://localhost:8081/actuator/health

# 庫存服務
curl http://localhost:8082/actuator/health
```

## 常見問題

### Q: 服務啟動失敗，埠號被佔用

```bash
# 檢查埠號使用
lsof -i :8080

# 或修改 application.yml 中的 server.port
```

### Q: Camunda 流程未自動部署

確認 BPMN 檔案位於正確位置：
```
services/sales-service/src/main/resources/bpmn/
```

### Q: External Task 未被處理

1. 確認支付/庫存微服務已啟動
2. 檢查 Worker 是否正確訂閱 Topic
3. 查看 Camunda Cockpit 中的 External Task 狀態

## 執行測試

```bash
# 執行所有測試
./gradlew test

# 執行特定服務的測試
./gradlew :services:sales-service:test

# 執行整合測試
./gradlew integrationTest

# 產生測試報告
./gradlew jacocoTestReport
```

## 下一步

1. 閱讀 [data-model.md](./data-model.md) 了解資料模型
2. 閱讀 [research.md](./research.md) 了解技術決策
3. 查看 [contracts/](./contracts/) 目錄中的 API 規格
4. 執行 `/speckit.tasks` 產生任務清單
