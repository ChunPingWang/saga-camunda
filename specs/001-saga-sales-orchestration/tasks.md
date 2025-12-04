# 任務清單：SAGA 銷售編排系統

**輸入**: 設計文件來自 `/specs/001-saga-sales-orchestration/`
**先決條件**: plan.md (必要), spec.md (必要), research.md, data-model.md, contracts/

**測試**: 依據專案憲章「測試優先開發」原則，包含測試任務。

**組織方式**: 任務依使用者故事分組，以支援獨立實作與測試。

## 格式說明: `[ID] [P?] [Story?] 描述`

- **[P]**: 可平行執行（不同檔案、無相依性）
- **[Story]**: 任務所屬的使用者故事（例如 US1, US2, US3）
- 描述中包含精確的檔案路徑

## 路徑慣例

本專案採用 Monorepo 微服務架構：
- `services/sales-service/` - 銷售微服務（SAGA 協調者）
- `services/payment-service/` - 支付微服務
- `services/inventory-service/` - 庫存微服務
- `shared/common/` - 共用模組

---

## Phase 1: 專案設定 (Setup)

**目的**: 專案初始化與基礎結構建立

- [ ] T001 建立 Monorepo 專案結構，包含 settings.gradle.kts 定義所有子專案
- [ ] T002 建立 buildSrc/ 目錄，設定共用 Gradle 建置邏輯 (Java 17, Spring Boot 3, 依賴版本管理)
- [ ] T003 [P] 建立 shared/common/ 模組的 build.gradle.kts
- [ ] T004 [P] 建立 services/sales-service/ 的 build.gradle.kts，包含 Camunda 7 依賴
- [ ] T005 [P] 建立 services/payment-service/ 的 build.gradle.kts
- [ ] T006 [P] 建立 services/inventory-service/ 的 build.gradle.kts
- [ ] T007 [P] 設定 Checkstyle 與 SpotBugs 靜態分析工具於 buildSrc/
- [ ] T008 建立 docker/docker-compose.yml 定義三個微服務與 H2 資料庫

---

## Phase 2: 基礎設施 (Foundational)

**目的**: 所有使用者故事都需要的核心基礎設施

**⚠️ 重要**: 此階段必須完成後才能開始任何使用者故事

### 共用模組

- [ ] T009 [P] 建立共用 DTO 類別於 shared/common/src/main/java/com/example/common/dto/
- [ ] T010 [P] 建立共用事件類型列舉 SagaEventType 於 shared/common/src/main/java/com/example/common/event/SagaEventType.java
- [ ] T011 [P] 建立 Money 值物件於 shared/common/src/main/java/com/example/common/domain/Money.java

### 銷售微服務基礎設施

- [ ] T012 建立 SalesServiceApplication 主類別於 services/sales-service/src/main/java/com/example/sales/SalesServiceApplication.java
- [ ] T013 設定 application.yml 包含 Camunda、H2、Actuator 配置於 services/sales-service/src/main/resources/application.yml
- [ ] T014 [P] 建立 OrderStatus 列舉於 services/sales-service/src/main/java/com/example/sales/domain/model/OrderStatus.java
- [ ] T015 [P] 建立 Order 領域模型於 services/sales-service/src/main/java/com/example/sales/domain/model/Order.java
- [ ] T016 [P] 建立 SagaEvent 領域事件於 services/sales-service/src/main/java/com/example/sales/domain/event/SagaEvent.java
- [ ] T017 建立 OrderRepository 埠介面於 services/sales-service/src/main/java/com/example/sales/domain/port/OrderRepository.java
- [ ] T018 建立 SagaEventRepository 埠介面於 services/sales-service/src/main/java/com/example/sales/domain/port/SagaEventRepository.java
- [ ] T019 建立 OrderJpaEntity 於 services/sales-service/src/main/java/com/example/sales/infrastructure/persistence/OrderJpaEntity.java
- [ ] T020 建立 SagaEventJpaEntity 於 services/sales-service/src/main/java/com/example/sales/infrastructure/persistence/SagaEventJpaEntity.java
- [ ] T021 建立 JpaOrderRepository 實作於 services/sales-service/src/main/java/com/example/sales/infrastructure/persistence/JpaOrderRepository.java
- [ ] T022 建立 JpaSagaEventRepository 實作於 services/sales-service/src/main/java/com/example/sales/infrastructure/persistence/JpaSagaEventRepository.java
- [ ] T023 建立 ProcessedMessage 冪等性實體於 services/sales-service/src/main/java/com/example/sales/infrastructure/persistence/ProcessedMessage.java

### 支付微服務基礎設施

- [ ] T024 建立 PaymentServiceApplication 主類別於 services/payment-service/src/main/java/com/example/payment/PaymentServiceApplication.java
- [ ] T025 設定 application.yml 於 services/payment-service/src/main/resources/application.yml
- [ ] T026 [P] 建立 PaymentStatus 列舉於 services/payment-service/src/main/java/com/example/payment/domain/model/PaymentStatus.java
- [ ] T027 [P] 建立 PaymentReservation 領域模型於 services/payment-service/src/main/java/com/example/payment/domain/model/PaymentReservation.java
- [ ] T028 建立 PaymentReservationRepository 埠介面於 services/payment-service/src/main/java/com/example/payment/domain/port/PaymentReservationRepository.java
- [ ] T029 建立 PaymentReservationJpaEntity 於 services/payment-service/src/main/java/com/example/payment/infrastructure/persistence/PaymentReservationJpaEntity.java
- [ ] T030 建立 JpaPaymentReservationRepository 實作於 services/payment-service/src/main/java/com/example/payment/infrastructure/persistence/JpaPaymentReservationRepository.java

### 庫存微服務基礎設施

- [ ] T031 建立 InventoryServiceApplication 主類別於 services/inventory-service/src/main/java/com/example/inventory/InventoryServiceApplication.java
- [ ] T032 設定 application.yml 於 services/inventory-service/src/main/resources/application.yml
- [ ] T033 [P] 建立 InventoryStatus 列舉於 services/inventory-service/src/main/java/com/example/inventory/domain/model/InventoryStatus.java
- [ ] T034 [P] 建立 InventoryReservation 領域模型於 services/inventory-service/src/main/java/com/example/inventory/domain/model/InventoryReservation.java
- [ ] T035 建立 InventoryReservationRepository 埠介面於 services/inventory-service/src/main/java/com/example/inventory/domain/port/InventoryReservationRepository.java
- [ ] T036 建立 InventoryReservationJpaEntity 於 services/inventory-service/src/main/java/com/example/inventory/infrastructure/persistence/InventoryReservationJpaEntity.java
- [ ] T037 建立 JpaInventoryReservationRepository 實作於 services/inventory-service/src/main/java/com/example/inventory/infrastructure/persistence/JpaInventoryReservationRepository.java

**檢查點**: 基礎設施就緒 - 可開始使用者故事實作

---

## Phase 3: 使用者故事 1 - 成功訂購商品 (優先級: P1) 🎯 MVP

**目標**: 使用者可透過 API 訂購商品，系統協調支付與庫存，成功後確認訂單

**獨立測試**: 發送訂購 API 請求，驗證訂單狀態變更為「已確認」

### 測試先行 (User Story 1)

- [ ] T038 [P] [US1] 建立 OrderService 單元測試於 services/sales-service/src/test/java/com/example/sales/unit/OrderServiceTest.java
- [ ] T039 [P] [US1] 建立 SAGA 流程整合測試於 services/sales-service/src/test/java/com/example/sales/integration/SagaHappyPathTest.java
- [ ] T040 [P] [US1] 建立訂單 API 契約測試於 services/sales-service/src/test/java/com/example/sales/contract/OrderApiContractTest.java
- [ ] T041 [P] [US1] 建立支付預留服務單元測試於 services/payment-service/src/test/java/com/example/payment/unit/PaymentReservationServiceTest.java
- [ ] T042 [P] [US1] 建立庫存預留服務單元測試於 services/inventory-service/src/test/java/com/example/inventory/unit/InventoryReservationServiceTest.java

### 銷售微服務實作 (User Story 1)

- [ ] T043 [US1] 建立 CreateOrderUseCase 於 services/sales-service/src/main/java/com/example/sales/application/usecase/CreateOrderUseCase.java
- [ ] T044 [US1] 建立 OrderService 應用服務於 services/sales-service/src/main/java/com/example/sales/application/service/OrderService.java
- [ ] T045 [US1] 設計 BPMN 流程 order-saga.bpmn 於 services/sales-service/src/main/resources/bpmn/order-saga.bpmn
- [ ] T046 [US1] 建立 StartOrderSagaDelegate 於 services/sales-service/src/main/java/com/example/sales/infrastructure/camunda/delegate/StartOrderSagaDelegate.java
- [ ] T047 [US1] 建立 ReservePaymentDelegate 於 services/sales-service/src/main/java/com/example/sales/infrastructure/camunda/delegate/ReservePaymentDelegate.java
- [ ] T048 [US1] 建立 ReserveInventoryDelegate 於 services/sales-service/src/main/java/com/example/sales/infrastructure/camunda/delegate/ReserveInventoryDelegate.java
- [ ] T049 [US1] 建立 ConfirmOrderDelegate 於 services/sales-service/src/main/java/com/example/sales/infrastructure/camunda/delegate/ConfirmOrderDelegate.java
- [ ] T050 [US1] 建立 OrderController REST 控制器於 services/sales-service/src/main/java/com/example/sales/infrastructure/api/OrderController.java
- [ ] T051 [US1] 建立 CreateOrderRequest DTO 於 services/sales-service/src/main/java/com/example/sales/infrastructure/api/dto/CreateOrderRequest.java
- [ ] T052 [US1] 建立 OrderResponse DTO 於 services/sales-service/src/main/java/com/example/sales/infrastructure/api/dto/OrderResponse.java

### 支付微服務實作 (User Story 1)

- [ ] T053 [US1] 建立 PaymentReservationService 應用服務於 services/payment-service/src/main/java/com/example/payment/application/service/PaymentReservationService.java
- [ ] T054 [US1] 建立 ReservePaymentUseCase 於 services/payment-service/src/main/java/com/example/payment/application/usecase/ReservePaymentUseCase.java
- [ ] T055 [US1] 建立 ConfirmPaymentUseCase 於 services/payment-service/src/main/java/com/example/payment/application/usecase/ConfirmPaymentUseCase.java
- [ ] T056 [US1] 建立 PaymentExternalTaskWorker 於 services/payment-service/src/main/java/com/example/payment/infrastructure/camunda/PaymentExternalTaskWorker.java
- [ ] T057 [US1] 建立 PaymentController REST 控制器於 services/payment-service/src/main/java/com/example/payment/infrastructure/api/PaymentController.java

### 庫存微服務實作 (User Story 1)

- [ ] T058 [US1] 建立 InventoryReservationService 應用服務於 services/inventory-service/src/main/java/com/example/inventory/application/service/InventoryReservationService.java
- [ ] T059 [US1] 建立 ReserveInventoryUseCase 於 services/inventory-service/src/main/java/com/example/inventory/application/usecase/ReserveInventoryUseCase.java
- [ ] T060 [US1] 建立 ConfirmInventoryUseCase 於 services/inventory-service/src/main/java/com/example/inventory/application/usecase/ConfirmInventoryUseCase.java
- [ ] T061 [US1] 建立 InventoryExternalTaskWorker 於 services/inventory-service/src/main/java/com/example/inventory/infrastructure/camunda/InventoryExternalTaskWorker.java
- [ ] T062 [US1] 建立 InventoryController REST 控制器於 services/inventory-service/src/main/java/com/example/inventory/infrastructure/api/InventoryController.java

**檢查點**: 使用者故事 1 應可完整獨立運作與測試

---

## Phase 4: 使用者故事 2 - 支付或庫存失敗時取消交易 (優先級: P2)

**目標**: 支付或庫存失敗時，系統自動執行補償動作，取消訂單

**獨立測試**: 模擬支付/庫存失敗，驗證訂單狀態變更為「已取消」且資源被釋放

### 測試先行 (User Story 2)

- [ ] T063 [P] [US2] 建立支付失敗補償測試於 services/sales-service/src/test/java/com/example/sales/integration/SagaPaymentFailureTest.java
- [ ] T064 [P] [US2] 建立庫存失敗補償測試於 services/sales-service/src/test/java/com/example/sales/integration/SagaInventoryFailureTest.java
- [ ] T065 [P] [US2] 建立支付釋放服務單元測試於 services/payment-service/src/test/java/com/example/payment/unit/ReleasePaymentServiceTest.java
- [ ] T066 [P] [US2] 建立庫存釋放服務單元測試於 services/inventory-service/src/test/java/com/example/inventory/unit/ReleaseInventoryServiceTest.java

### 銷售微服務實作 (User Story 2)

- [ ] T067 [US2] 更新 order-saga.bpmn 新增補償邊界事件與補償活動於 services/sales-service/src/main/resources/bpmn/order-saga.bpmn
- [ ] T068 [US2] 建立 CancelOrderDelegate 於 services/sales-service/src/main/java/com/example/sales/infrastructure/camunda/delegate/CancelOrderDelegate.java
- [ ] T069 [US2] 建立 CompensatePaymentDelegate 於 services/sales-service/src/main/java/com/example/sales/infrastructure/camunda/delegate/CompensatePaymentDelegate.java
- [ ] T070 [US2] 建立 CompensateInventoryDelegate 於 services/sales-service/src/main/java/com/example/sales/infrastructure/camunda/delegate/CompensateInventoryDelegate.java
- [ ] T071 [US2] 建立 CancelOrderUseCase 於 services/sales-service/src/main/java/com/example/sales/application/usecase/CancelOrderUseCase.java

### 支付微服務實作 (User Story 2)

- [ ] T072 [US2] 建立 ReleasePaymentUseCase 於 services/payment-service/src/main/java/com/example/payment/application/usecase/ReleasePaymentUseCase.java
- [ ] T073 [US2] 更新 PaymentExternalTaskWorker 新增補償任務處理於 services/payment-service/src/main/java/com/example/payment/infrastructure/camunda/PaymentExternalTaskWorker.java
- [ ] T074 [US2] 更新 PaymentController 新增釋放端點於 services/payment-service/src/main/java/com/example/payment/infrastructure/api/PaymentController.java

### 庫存微服務實作 (User Story 2)

- [ ] T075 [US2] 建立 ReleaseInventoryUseCase 於 services/inventory-service/src/main/java/com/example/inventory/application/usecase/ReleaseInventoryUseCase.java
- [ ] T076 [US2] 更新 InventoryExternalTaskWorker 新增補償任務處理於 services/inventory-service/src/main/java/com/example/inventory/infrastructure/camunda/InventoryExternalTaskWorker.java
- [ ] T077 [US2] 更新 InventoryController 新增釋放端點於 services/inventory-service/src/main/java/com/example/inventory/infrastructure/api/InventoryController.java

**檢查點**: 使用者故事 1 與 2 皆可獨立運作

---

## Phase 5: 使用者故事 3 - 逾時自動取消交易 (優先級: P3)

**目標**: 支付或庫存微服務超過 15 秒未回覆時，系統自動取消交易

**獨立測試**: 模擬微服務延遲超過 15 秒，驗證訂單自動取消

### 測試先行 (User Story 3)

- [ ] T078 [P] [US3] 建立逾時取消整合測試於 services/sales-service/src/test/java/com/example/sales/integration/SagaTimeoutTest.java
- [ ] T079 [P] [US3] 建立 Camunda Timer 事件測試於 services/sales-service/src/test/java/com/example/sales/integration/CamundaTimerEventTest.java

### 銷售微服務實作 (User Story 3)

- [ ] T080 [US3] 更新 order-saga.bpmn 新增 15 秒逾時邊界事件於 services/sales-service/src/main/resources/bpmn/order-saga.bpmn
- [ ] T081 [US3] 建立 TimeoutCancelDelegate 於 services/sales-service/src/main/java/com/example/sales/infrastructure/camunda/delegate/TimeoutCancelDelegate.java
- [ ] T082 [US3] 更新 Order 領域模型新增 CANCELLED_TIMEOUT 狀態處理於 services/sales-service/src/main/java/com/example/sales/domain/model/Order.java

**檢查點**: 所有使用者故事皆可獨立運作

---

## Phase 6: 收尾與跨領域關注點 (Polish & Cross-Cutting)

**目的**: 影響多個使用者故事的改進項目

### 可觀測性

- [ ] T083 [P] 設定 Micrometer 指標收集於所有微服務的 application.yml
- [ ] T084 [P] 整合 OpenTelemetry 分散式追蹤於 services/sales-service/
- [ ] T085 [P] 設定 Logback JSON 結構化日誌於所有微服務

### 韌性與錯誤處理

- [ ] T086 建立指數退避重試機制於 services/sales-service/src/main/java/com/example/sales/infrastructure/retry/ExponentialBackoffRetry.java
- [ ] T087 建立死信佇列處理機制於 services/sales-service/src/main/java/com/example/sales/infrastructure/dlq/DeadLetterQueueHandler.java
- [ ] T088 設定 Camunda Incident 告警整合

### 文件與驗證

- [ ] T089 [P] 執行 quickstart.md 驗證流程
- [ ] T090 [P] 執行完整測試套件並確保覆蓋率達 80%
- [ ] T091 更新 API 文件，確保與 contracts/ 規格一致

---

## 相依性與執行順序

### 階段相依性

- **Phase 1 (Setup)**: 無相依性 - 可立即開始
- **Phase 2 (Foundational)**: 相依於 Setup 完成 - **阻擋**所有使用者故事
- **Phase 3-5 (User Stories)**: 相依於 Foundational 完成
  - 使用者故事可平行進行（若人力允許）
  - 或依優先順序進行 (P1 → P2 → P3)
- **Phase 6 (Polish)**: 相依於所有目標使用者故事完成

### 使用者故事相依性

- **使用者故事 1 (P1)**: Foundational 完成後可開始 - 無其他故事相依
- **使用者故事 2 (P2)**: 相依於 US1 完成（需要基礎 SAGA 流程）
- **使用者故事 3 (P3)**: 相依於 US2 完成（需要補償機制）

### 各使用者故事內部順序

1. 測試先行（確保測試失敗）
2. 領域模型
3. 應用服務
4. 基礎設施（Camunda Delegate、Controller）
5. 整合驗證

### 平行執行機會

- Phase 1: T003-T008 可平行
- Phase 2: T009-T011, T014-T016, T026-T027, T033-T034 可平行
- Phase 3 內: T038-T042 測試可平行
- Phase 4 內: T063-T066 測試可平行
- Phase 5 內: T078-T079 測試可平行
- Phase 6: T083-T085, T089-T090 可平行

---

## 平行執行範例

```bash
# Phase 1 - 平行建立各微服務 build.gradle.kts:
Task: "T003 建立 shared/common/ 模組的 build.gradle.kts"
Task: "T004 建立 services/sales-service/ 的 build.gradle.kts"
Task: "T005 建立 services/payment-service/ 的 build.gradle.kts"
Task: "T006 建立 services/inventory-service/ 的 build.gradle.kts"

# Phase 3 - 平行建立 US1 測試:
Task: "T038 建立 OrderService 單元測試"
Task: "T039 建立 SAGA 流程整合測試"
Task: "T040 建立訂單 API 契約測試"
```

---

## 實作策略

### MVP 優先 (僅使用者故事 1)

1. 完成 Phase 1: Setup
2. 完成 Phase 2: Foundational（**關鍵** - 阻擋所有故事）
3. 完成 Phase 3: User Story 1
4. **停下並驗證**: 獨立測試 User Story 1
5. 可部署/展示

### 增量交付

1. Setup + Foundational → 基礎就緒
2. 新增 User Story 1 → 獨立測試 → 部署/展示 (MVP!)
3. 新增 User Story 2 → 獨立測試 → 部署/展示
4. 新增 User Story 3 → 獨立測試 → 部署/展示
5. 每個故事都能獨立增加價值

---

## 備註

- [P] 任務 = 不同檔案、無相依性，可平行執行
- [Story] 標籤對應特定使用者故事以便追溯
- 每個使用者故事應可獨立完成與測試
- 實作前確認測試失敗
- 每個任務或邏輯群組後提交
- 可在任何檢查點停下驗證故事獨立性
- 避免：模糊任務、同檔案衝突、破壞獨立性的跨故事相依
