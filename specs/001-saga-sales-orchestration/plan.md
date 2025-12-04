# 實作計畫：SAGA 銷售編排系統

**分支**: `001-saga-sales-orchestration` | **日期**: 2025-12-05 | **規格**: [spec.md](./spec.md)
**輸入**: 功能規格書 `/specs/001-saga-sales-orchestration/spec.md`

## 摘要

實作以 Camunda 7 為核心的 SAGA 編排式銷售系統，採用 Spring Boot 3 微服務架構，包含銷售、支付、庫存三個微服務。系統透過 Camunda BPMN 流程引擎作為中央協調者，實現分散式交易的編排、補償與逾時處理。

## 技術背景

**語言/版本**: Java 17
**主要依賴**: Spring Boot 3, Camunda 7 (camunda-bpm-spring-boot-starter), Spring Data JPA
**訊息佇列**: Camunda External Task (內建) 或可選用 RabbitMQ/Kafka
**儲存**: H2 (開發) / PostgreSQL (生產)
**測試**: JUnit 5, Mockito, Camunda BPM Assert, Testcontainers
**建置工具**: Gradle (Kotlin DSL)
**目標平台**: Linux 伺服器 (Docker/Kubernetes)
**專案類型**: Monorepo 微服務架構
**效能目標**: 正常情況下訂購流程 < 5 秒，100 筆併發訂購
**約束條件**: API 回應 < 200ms (p95)，逾時閾值 15 秒
**規模**: MVP 階段，單一商品 (iPhone 17)，單一幣別 (TWD)

## 憲章檢查

*閘道：必須在 Phase 0 研究前通過。Phase 1 設計後需重新檢查。*

| 原則 | 狀態 | 說明 |
|------|------|------|
| I. 程式碼品質卓越 | ✅ 符合 | 採用 Checkstyle、SpotBugs 進行靜態分析 |
| II. 測試優先開發 | ✅ 符合 | JUnit 5 + Camunda BPM Assert，TDD 流程 |
| III. 行為驅動開發 | ✅ 符合 | 規格已使用 Given-When-Then 格式定義驗收情境 |
| IV. 領域驅動設計 | ✅ 符合 | 訂單、支付預留、庫存預留為聚合根，SAGA 事件為領域事件 |
| V. SOLID 原則 | ✅ 符合 | 依賴注入透過 Spring 實現，介面分離設計 |
| VI. 框架隔離 | ✅ 符合 | Camunda/Spring 僅在基礎設施層，領域層純 Java |
| VII. 使用者體驗一致性 | ✅ 符合 | API 設計遵循 RESTful 規範，錯誤回應標準化 |
| VIII. 效能需求 | ✅ 符合 | 定義明確效能指標，Micrometer 監控 |
| 文件語言要求 | ✅ 符合 | 規格與計畫以繁體中文撰寫 |

## 專案結構

### 文件 (本功能)

```text
specs/001-saga-sales-orchestration/
├── plan.md              # 本檔案 (/speckit.plan 指令輸出)
├── research.md          # Phase 0 輸出
├── data-model.md        # Phase 1 輸出
├── quickstart.md        # Phase 1 輸出
├── contracts/           # Phase 1 輸出 (OpenAPI 規格)
└── tasks.md             # Phase 2 輸出 (/speckit.tasks 指令)
```

### 原始碼 (儲存庫根目錄)

```text
services/
├── sales-service/                    # 銷售微服務 (SAGA 協調者)
│   ├── src/main/java/
│   │   └── com/example/sales/
│   │       ├── domain/               # 領域層
│   │       │   ├── model/            # 訂單聚合根、值物件
│   │       │   ├── event/            # 領域事件
│   │       │   └── port/             # 埠 (介面)
│   │       ├── application/          # 應用層
│   │       │   ├── service/          # 應用服務
│   │       │   └── usecase/          # 使用案例
│   │       └── infrastructure/       # 基礎設施層
│   │           ├── adapter/          # 轉接器實作
│   │           ├── camunda/          # Camunda 工作流程
│   │           │   ├── delegate/     # Service Task 委派
│   │           │   └── bpmn/         # BPMN 流程定義
│   │           ├── persistence/      # JPA 實體與儲存庫
│   │           └── api/              # REST 控制器
│   ├── src/main/resources/
│   │   ├── bpmn/                     # BPMN 流程檔案
│   │   └── application.yml
│   └── src/test/java/
│       └── com/example/sales/
│           ├── unit/                 # 單元測試
│           ├── integration/          # 整合測試
│           └── contract/             # 契約測試
│
├── payment-service/                  # 支付微服務
│   ├── src/main/java/
│   │   └── com/example/payment/
│   │       ├── domain/
│   │       ├── application/
│   │       └── infrastructure/
│   └── src/test/java/
│
└── inventory-service/                # 庫存微服務
    ├── src/main/java/
    │   └── com/example/inventory/
    │       ├── domain/
    │       ├── application/
    │       └── infrastructure/
    └── src/test/java/

shared/
└── common/                           # 共用模組
    └── src/main/java/
        └── com/example/common/
            ├── event/                # 共用事件定義
            └── dto/                  # 共用 DTO

buildSrc/                             # Gradle 共用建置邏輯
docker/                               # Docker 相關設定
└── docker-compose.yml
```

**結構決策**: 採用 Monorepo 微服務架構，三個微服務各自獨立部署，透過 Camunda External Task 機制通訊。銷售微服務作為 SAGA 協調者，內嵌 Camunda 流程引擎。

## 複雜度追蹤

> 目前無需違反憲章原則，設計符合所有要求。

| 違反項目 | 需要原因 | 拒絕更簡單替代方案的原因 |
|----------|----------|--------------------------|
| 無 | - | - |
