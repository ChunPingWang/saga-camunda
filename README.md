# SAGA 銷售編排系統

以 Camunda 7 實作 SAGA Pattern 的微服務銷售系統，展示分散式交易的編排式協調機制。

## 目錄

- [專案架構](#專案架構)
- [循序圖](#循序圖)
- [ER Diagram](#er-diagram)
- [技術棧](#技術棧)
- [快速開始](#快速開始)
- [Camunda 使用教學](#camunda-使用教學)
- [API 文件](#api-文件)

---

## 專案架構

### 整體架構圖

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                              Client (REST API)                               │
└─────────────────────────────────────────────────────────────────────────────┘
                                       │
                                       ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                         Sales Service (Orchestrator)                         │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────────────────────────────┐  │
│  │   REST API  │  │  Order      │  │         Camunda BPM Engine          │  │
│  │  Controller │──│  Service    │──│  ┌─────────────────────────────┐    │  │
│  └─────────────┘  └─────────────┘  │  │    order-saga.bpmn          │    │  │
│                                     │  │  (SAGA Orchestration)       │    │  │
│                                     │  └─────────────────────────────┘    │  │
│                                     └─────────────────────────────────────┘  │
│                                            │                │                │
└────────────────────────────────────────────┼────────────────┼────────────────┘
                                             │                │
                    ┌────────────────────────┘                └────────────────────────┐
                    │ External Task                            External Task           │
                    ▼                                                                  ▼
┌─────────────────────────────────────┐              ┌─────────────────────────────────────┐
│         Payment Service             │              │         Inventory Service           │
│  ┌─────────────────────────────┐    │              │  ┌─────────────────────────────┐    │
│  │  External Task Worker       │    │              │  │  External Task Worker       │    │
│  │  - reserve-payment          │    │              │  │  - reserve-inventory        │    │
│  │  - release-payment          │    │              │  │  - release-inventory        │    │
│  └─────────────────────────────┘    │              │  └─────────────────────────────┘    │
│  ┌─────────────────────────────┐    │              │  ┌─────────────────────────────┐    │
│  │  PaymentReservation         │    │              │  │  InventoryReservation       │    │
│  │  Repository                 │    │              │  │  Repository                 │    │
│  └─────────────────────────────┘    │              │  └─────────────────────────────┘    │
└─────────────────────────────────────┘              └─────────────────────────────────────┘
```

### Monorepo 目錄結構

```
saga-camunda/
├── buildSrc/                          # Gradle 共用建置邏輯
│   └── src/main/kotlin/
│       ├── saga.java-conventions.gradle.kts
│       ├── saga.library-conventions.gradle.kts
│       └── saga.quality-conventions.gradle.kts
├── shared/
│   └── common/                        # 共用模組
│       └── src/main/java/com/example/common/
│           ├── domain/Money.java      # 金額值物件
│           ├── dto/ErrorResponse.java # 錯誤回應 DTO
│           └── event/SagaEventType.java
├── services/
│   ├── sales-service/                 # 銷售微服務 (SAGA 協調者)
│   │   └── src/main/
│   │       ├── java/com/example/sales/
│   │       │   ├── domain/            # 領域層
│   │       │   │   ├── model/         # Order, OrderStatus
│   │       │   │   ├── event/         # SagaEvent
│   │       │   │   └── port/          # Repository 介面
│   │       │   ├── application/       # 應用層
│   │       │   │   ├── service/       # OrderService
│   │       │   │   └── usecase/       # CreateOrderUseCase
│   │       │   └── infrastructure/    # 基礎設施層
│   │       │       ├── api/           # REST Controller
│   │       │       ├── camunda/       # Camunda Delegates
│   │       │       ├── persistence/   # JPA Entities
│   │       │       ├── retry/         # 重試機制
│   │       │       └── dlq/           # 死信佇列
│   │       └── resources/
│   │           ├── bpmn/order-saga.bpmn  # BPMN 流程定義
│   │           └── application.yml
│   ├── payment-service/               # 支付微服務
│   │   └── src/main/java/com/example/payment/
│   │       ├── domain/model/          # PaymentReservation
│   │       ├── application/           # PaymentReservationService
│   │       └── infrastructure/
│   │           ├── api/               # PaymentController
│   │           └── camunda/           # PaymentExternalTaskWorker
│   └── inventory-service/             # 庫存微服務
│       └── src/main/java/com/example/inventory/
│           ├── domain/model/          # InventoryReservation
│           ├── application/           # InventoryReservationService
│           └── infrastructure/
│               ├── api/               # InventoryController
│               └── camunda/           # InventoryExternalTaskWorker
├── docker/
│   └── docker-compose.yml             # Docker 容器編排
├── config/
│   └── checkstyle/checkstyle.xml      # 程式碼風格檢查
└── settings.gradle.kts                # Gradle 多專案設定
```

### 六角架構 (Hexagonal Architecture)

每個微服務皆採用六角架構設計：

```
┌────────────────────────────────────────────────────────────────┐
│                        Infrastructure                          │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────────────┐  │
│  │  REST API    │  │   Camunda    │  │    JPA Repository    │  │
│  │  Controller  │  │   Delegate   │  │    Implementation    │  │
│  └──────┬───────┘  └──────┬───────┘  └──────────┬───────────┘  │
│         │                 │                      │              │
│  ┌──────┴─────────────────┴──────────────────────┴───────────┐  │
│  │                      Application Layer                     │  │
│  │  ┌─────────────────┐  ┌─────────────────────────────────┐  │  │
│  │  │    Use Cases    │  │          Services               │  │  │
│  │  └────────┬────────┘  └────────────────┬────────────────┘  │  │
│  └───────────┼────────────────────────────┼───────────────────┘  │
│              │                            │                      │
│  ┌───────────┴────────────────────────────┴───────────────────┐  │
│  │                       Domain Layer                          │  │
│  │  ┌─────────────┐  ┌─────────────┐  ┌─────────────────────┐  │  │
│  │  │   Entities  │  │   Events    │  │   Repository Ports  │  │  │
│  │  │   (Order)   │  │ (SagaEvent) │  │   (Interfaces)      │  │  │
│  │  └─────────────┘  └─────────────┘  └─────────────────────┘  │  │
│  └─────────────────────────────────────────────────────────────┘  │
└────────────────────────────────────────────────────────────────┘
```

---

## 循序圖

### 成功訂購流程 (Happy Path)

```mermaid
sequenceDiagram
    autonumber
    participant Client
    participant SalesAPI as Sales Service<br/>(REST API)
    participant Camunda as Camunda Engine
    participant PaymentWorker as Payment Service<br/>(External Task)
    participant InventoryWorker as Inventory Service<br/>(External Task)
    participant DB as Databases

    Client->>SalesAPI: POST /api/v1/orders
    SalesAPI->>DB: 建立訂單 (PENDING)
    SalesAPI->>Camunda: 啟動 order-saga 流程
    Camunda-->>SalesAPI: 返回 Process Instance ID
    SalesAPI-->>Client: 202 Accepted (Order ID)

    par 平行執行
        Camunda->>PaymentWorker: External Task: reserve-payment
        PaymentWorker->>DB: 建立 PaymentReservation (RESERVED)
        PaymentWorker-->>Camunda: 完成任務 (paymentReserved=true)
    and
        Camunda->>InventoryWorker: External Task: reserve-inventory
        InventoryWorker->>DB: 建立 InventoryReservation (RESERVED)
        InventoryWorker-->>Camunda: 完成任務 (inventoryReserved=true)
    end

    Camunda->>Camunda: Parallel Gateway Join
    Camunda->>DB: 更新訂單狀態 (CONFIRMED)
    Camunda->>Camunda: 流程結束 (OrderConfirmed)
```

### 支付失敗補償流程

```mermaid
sequenceDiagram
    autonumber
    participant Client
    participant SalesAPI as Sales Service
    participant Camunda as Camunda Engine
    participant PaymentWorker as Payment Service
    participant InventoryWorker as Inventory Service
    participant DB as Databases

    Client->>SalesAPI: POST /api/v1/orders
    SalesAPI->>DB: 建立訂單 (PENDING)
    SalesAPI->>Camunda: 啟動 order-saga 流程

    par 平行執行
        Camunda->>PaymentWorker: External Task: reserve-payment
        PaymentWorker--xCamunda: 拋出 BPMN Error (PAYMENT_FAILED)
    and
        Camunda->>InventoryWorker: External Task: reserve-inventory
        InventoryWorker->>DB: 建立 InventoryReservation (RESERVED)
        InventoryWorker-->>Camunda: 完成任務 (inventoryReserved=true)
    end

    Note over Camunda: 捕獲 Payment Error<br/>觸發補償流程

    Camunda->>Camunda: 檢查 inventoryReserved?
    Camunda->>InventoryWorker: External Task: release-inventory
    InventoryWorker->>DB: 更新 InventoryReservation (RELEASED)
    InventoryWorker-->>Camunda: 補償完成

    Camunda->>DB: 更新訂單狀態 (CANCELLED)
    Camunda->>Camunda: 流程結束 (OrderCancelled)
```

### 逾時取消流程

```mermaid
sequenceDiagram
    autonumber
    participant Client
    participant SalesAPI as Sales Service
    participant Camunda as Camunda Engine
    participant PaymentWorker as Payment Service
    participant InventoryWorker as Inventory Service
    participant DB as Databases

    Client->>SalesAPI: POST /api/v1/orders
    SalesAPI->>DB: 建立訂單 (PENDING)
    SalesAPI->>Camunda: 啟動 order-saga 流程

    par 平行執行
        Camunda->>PaymentWorker: External Task: reserve-payment
        Note over PaymentWorker: 服務無回應...
        Note over Camunda: 15 秒 Timer 觸發
        Camunda--xPaymentWorker: 取消任務
    and
        Camunda->>InventoryWorker: External Task: reserve-inventory
        InventoryWorker->>DB: 建立 InventoryReservation (RESERVED)
        InventoryWorker-->>Camunda: 完成任務 (inventoryReserved=true)
    end

    Note over Camunda: Timer Boundary Event<br/>觸發逾時補償流程

    Camunda->>Camunda: 檢查 inventoryReserved?
    Camunda->>InventoryWorker: External Task: release-inventory
    InventoryWorker->>DB: 更新 InventoryReservation (RELEASED)

    Camunda->>DB: 更新訂單狀態 (CANCELLED_TIMEOUT)
    Camunda->>Camunda: 流程結束 (OrderCancelled - Timeout)
```

---

## ER Diagram

### 資料模型關係圖

```mermaid
erDiagram
    ORDER ||--o{ SAGA_EVENT : generates
    ORDER ||--o| PAYMENT_RESERVATION : has
    ORDER ||--o| INVENTORY_RESERVATION : has

    ORDER {
        UUID order_id PK
        string customer_id
        string product_id
        string product_name
        int quantity
        decimal amount
        string currency
        enum status "PENDING|CONFIRMED|CANCELLED|CANCELLED_TIMEOUT"
        string process_instance_id
        timestamp created_at
        timestamp updated_at
    }

    PAYMENT_RESERVATION {
        UUID reservation_id PK
        UUID order_id FK
        string customer_id
        decimal amount
        string currency
        enum status "RESERVED|CONFIRMED|RELEASED"
        timestamp created_at
        timestamp updated_at
    }

    INVENTORY_RESERVATION {
        UUID reservation_id PK
        UUID order_id FK
        string product_id
        int quantity
        enum status "RESERVED|CONFIRMED|RELEASED"
        timestamp created_at
        timestamp updated_at
    }

    SAGA_EVENT {
        UUID event_id PK
        UUID order_id FK
        enum event_type
        string source_service
        string payload
        timestamp created_at
    }

    PROCESSED_MESSAGE {
        string message_id PK
        timestamp processed_at
    }
```

### 狀態轉換圖

#### Order Status

```
┌─────────┐
│ PENDING │
└────┬────┘
     │
     ├─────────────────┬─────────────────┐
     │                 │                 │
     ▼                 ▼                 ▼
┌───────────┐   ┌───────────┐   ┌─────────────────┐
│ CONFIRMED │   │ CANCELLED │   │CANCELLED_TIMEOUT│
└───────────┘   └───────────┘   └─────────────────┘
```

#### Payment/Inventory Status

```
┌──────────┐
│ RESERVED │
└────┬─────┘
     │
     ├─────────────────┐
     │                 │
     ▼                 ▼
┌───────────┐   ┌──────────┐
│ CONFIRMED │   │ RELEASED │
└───────────┘   └──────────┘
```

---

## 技術棧

### 核心框架

| 技術 | 版本 | 用途 |
|------|------|------|
| Java | 17 | 程式語言 |
| Spring Boot | 3.2.1 | 應用框架 |
| Camunda BPM | 7.21.0 | 工作流程引擎 |
| Gradle | 8.5 | 建置工具 |

### 資料存取

| 技術 | 版本 | 用途 |
|------|------|------|
| Spring Data JPA | 3.2.1 | ORM 框架 |
| H2 Database | 2.2.x | 開發/測試資料庫 |
| PostgreSQL | 15+ | 生產資料庫 (選用) |

### 可觀測性

| 技術 | 版本 | 用途 |
|------|------|------|
| Micrometer | 1.12.x | 指標收集 |
| Prometheus | - | 指標儲存 |
| OpenTelemetry | 1.32.0 | 分散式追蹤 |
| Logback | 1.4.x | 結構化日誌 |

### 測試

| 技術 | 版本 | 用途 |
|------|------|------|
| JUnit 5 | 5.10.x | 單元測試 |
| Mockito | 5.x | Mock 框架 |
| Camunda BPM Assert | 15.0.0 | BPMN 流程測試 |
| Spring Boot Test | 3.2.1 | 整合測試 |

### 程式碼品質

| 技術 | 用途 |
|------|------|
| Checkstyle | 程式碼風格檢查 |
| SpotBugs | 靜態分析 |
| Lombok | 減少樣板程式碼 |

---

## 快速開始

### 環境需求

- JDK 17+
- Gradle 8.5+ (或使用 Gradle Wrapper)

### 本機執行

```bash
# 1. 克隆專案
git clone https://github.com/ChunPingWang/saga-camunda.git
cd saga-camunda

# 2. 建置專案
./gradlew build

# 3. 啟動 Sales Service (含 Camunda)
./gradlew :services:sales-service:bootRun

# 4. 在另一個終端機啟動 Payment Service
./gradlew :services:payment-service:bootRun

# 5. 在另一個終端機啟動 Inventory Service
./gradlew :services:inventory-service:bootRun
```

### Docker 執行

```bash
cd docker
docker-compose up -d
```

### 測試訂單 API

```bash
# 建立訂單
curl -X POST http://localhost:8080/api/v1/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "CUST-001",
    "productId": "IPHONE-17",
    "quantity": 1
  }'

# 查詢訂單
curl http://localhost:8080/api/v1/orders/{orderId}

# 查詢訂單事件
curl http://localhost:8080/api/v1/orders/{orderId}/events
```

### 存取 Camunda 管理介面

- URL: http://localhost:8080/camunda
- 帳號: admin
- 密碼: admin

---

## Camunda 使用教學

### 1. BPMN 流程設計

本專案的 SAGA 流程定義於 `services/sales-service/src/main/resources/bpmn/order-saga.bpmn`。

#### 關鍵元素說明

```xml
<!-- 1. External Task - 外部任務，由微服務的 Worker 執行 -->
<bpmn:serviceTask id="Task_ReservePayment" name="Reserve Payment"
                  camunda:type="external"
                  camunda:topic="reserve-payment">
</bpmn:serviceTask>

<!-- 2. Service Task with Delegate - 內部任務，由 Delegate 執行 -->
<bpmn:serviceTask id="Task_ConfirmOrder" name="Confirm Order"
                  camunda:delegateExpression="${confirmOrderDelegate}">
</bpmn:serviceTask>

<!-- 3. Error Boundary Event - 錯誤邊界事件 -->
<bpmn:boundaryEvent id="BoundaryEvent_PaymentError"
                    attachedToRef="Task_ReservePayment">
    <bpmn:errorEventDefinition errorRef="Error_PaymentFailed"/>
</bpmn:boundaryEvent>

<!-- 4. Timer Boundary Event - 逾時邊界事件 (15秒) -->
<bpmn:boundaryEvent id="BoundaryEvent_PaymentTimeout"
                    attachedToRef="Task_ReservePayment"
                    cancelActivity="true">
    <bpmn:timerEventDefinition>
        <bpmn:timeDuration>PT15S</bpmn:timeDuration>
    </bpmn:timerEventDefinition>
</bpmn:boundaryEvent>

<!-- 5. Parallel Gateway - 平行閘道 (同時執行支付與庫存) -->
<bpmn:parallelGateway id="Gateway_ParallelFork"/>
```

### 2. 實作 JavaDelegate (內部任務)

```java
@Component("confirmOrderDelegate")
public class ConfirmOrderDelegate implements JavaDelegate {

    private final OrderService orderService;

    public ConfirmOrderDelegate(OrderService orderService) {
        this.orderService = orderService;
    }

    @Override
    public void execute(DelegateExecution execution) throws Exception {
        String orderId = (String) execution.getVariable("orderId");

        // 執行業務邏輯
        orderService.confirmOrder(UUID.fromString(orderId));

        // 設定流程變數
        execution.setVariable("orderConfirmed", true);
    }
}
```

### 3. 實作 External Task Worker (外部任務)

```java
@Component
public class PaymentExternalTaskWorker {

    private final ExternalTaskClient taskClient;
    private final PaymentReservationService paymentService;

    @PostConstruct
    public void subscribe() {
        taskClient.subscribe("reserve-payment")
            .lockDuration(10000)
            .handler((externalTask, externalTaskService) -> {
                try {
                    String orderId = externalTask.getVariable("orderId");
                    BigDecimal amount = externalTask.getVariable("amount");

                    // 執行業務邏輯
                    paymentService.reserve(UUID.fromString(orderId), amount);

                    // 完成任務並回傳變數
                    Map<String, Object> variables = new HashMap<>();
                    variables.put("paymentReserved", true);
                    externalTaskService.complete(externalTask, variables);

                } catch (PaymentException e) {
                    // 拋出 BPMN Error 觸發補償
                    externalTaskService.handleBpmnError(
                        externalTask,
                        "PAYMENT_FAILED",
                        e.getMessage()
                    );
                }
            })
            .open();
    }
}
```

### 4. 啟動流程實例

```java
@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final RuntimeService runtimeService;
    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@RequestBody CreateOrderRequest request) {
        // 1. 建立訂單
        Order order = orderService.createOrder(...);

        // 2. 準備流程變數
        Map<String, Object> variables = new HashMap<>();
        variables.put("orderId", order.getOrderId().toString());
        variables.put("customerId", request.customerId());
        variables.put("amount", order.getAmount());
        variables.put("paymentReserved", false);
        variables.put("inventoryReserved", false);

        // 3. 啟動流程
        ProcessInstance processInstance = runtimeService.startProcessInstanceByKey(
            "order-saga",                    // BPMN Process ID
            order.getOrderId().toString(),   // Business Key
            variables                        // 流程變數
        );

        return ResponseEntity.accepted().body(OrderResponse.from(order));
    }
}
```

### 5. 流程變數管理

```java
// 讀取流程變數
String orderId = (String) execution.getVariable("orderId");
Boolean paymentReserved = (Boolean) execution.getVariable("paymentReserved");

// 設定流程變數
execution.setVariable("paymentReserved", true);

// 在 BPMN 條件表達式中使用
// ${paymentReserved == true}
// ${inventoryReserved == false}
```

### 6. 錯誤處理與補償

```java
// 在 External Task Worker 中拋出 BPMN Error
externalTaskService.handleBpmnError(
    externalTask,
    "PAYMENT_FAILED",      // Error Code (對應 BPMN 中的 errorRef)
    "信用卡額度不足"        // Error Message
);

// 或拋出 Failure (會觸發重試)
externalTaskService.handleFailure(
    externalTask,
    "連線逾時",             // Error Message
    "無法連接到支付閘道",    // Error Details
    3,                      // 剩餘重試次數
    10000                   // 重試間隔 (毫秒)
);
```

### 7. 查詢流程狀態

```java
@Autowired
private RuntimeService runtimeService;

@Autowired
private HistoryService historyService;

// 查詢執行中的流程
ProcessInstance instance = runtimeService
    .createProcessInstanceQuery()
    .processInstanceBusinessKey(orderId)
    .singleResult();

// 查詢歷史流程
HistoricProcessInstance historicInstance = historyService
    .createHistoricProcessInstanceQuery()
    .processInstanceBusinessKey(orderId)
    .singleResult();

// 查詢流程變數
Map<String, Object> variables = runtimeService
    .getVariables(instance.getProcessInstanceId());
```

### 8. 單元測試 BPMN 流程

```java
@SpringBootTest
@ActiveProfiles("test")
class SagaHappyPathTest {

    @Autowired
    private RuntimeService runtimeService;

    @Test
    @Deployment(resources = "bpmn/order-saga.bpmn")
    void happyPath_orderShouldBeConfirmed() {
        // Given
        Map<String, Object> variables = new HashMap<>();
        variables.put("orderId", UUID.randomUUID().toString());
        variables.put("paymentReserved", false);
        variables.put("inventoryReserved", false);

        // When
        ProcessInstance processInstance = runtimeService.startProcessInstanceByKey(
            "order-saga",
            variables
        );

        // Then
        assertThat(processInstance).isNotNull();
        assertThat(processInstance).isStarted();
    }
}
```

---

## API 文件

### 訂單 API

#### 建立訂單

```
POST /api/v1/orders
Content-Type: application/json

{
    "customerId": "CUST-001",
    "productId": "IPHONE-17",
    "quantity": 1
}

Response: 202 Accepted
{
    "orderId": "550e8400-e29b-41d4-a716-446655440000",
    "customerId": "CUST-001",
    "productId": "IPHONE-17",
    "productName": "iPhone 17",
    "quantity": 1,
    "amount": 35000,
    "currency": "TWD",
    "status": "PENDING",
    "createdAt": "2025-12-06T00:00:00"
}
```

#### 查詢訂單

```
GET /api/v1/orders/{orderId}

Response: 200 OK
{
    "orderId": "550e8400-e29b-41d4-a716-446655440000",
    "status": "CONFIRMED",
    ...
}
```

#### 查詢訂單事件

```
GET /api/v1/orders/{orderId}/events

Response: 200 OK
[
    {
        "eventId": "...",
        "eventType": "ORDER_CREATED",
        "sourceService": "sales-service",
        "createdAt": "2025-12-06T00:00:00"
    },
    {
        "eventId": "...",
        "eventType": "PAYMENT_RESERVED",
        "sourceService": "payment-service",
        "createdAt": "2025-12-06T00:00:01"
    }
]
```

---

## 授權

MIT License
