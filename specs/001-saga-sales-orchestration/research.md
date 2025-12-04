# 研究報告：SAGA 銷售編排系統

**日期**: 2025-12-05
**功能分支**: `001-saga-sales-orchestration`

## 研究項目

### 1. Camunda 7 SAGA 模式實作

**決策**: 使用 Camunda 7 BPMN 流程引擎作為 SAGA 編排器

**理由**:
- Camunda 7 原生支援 BPMN 2.0，可視覺化設計 SAGA 流程
- 內建補償事件 (Compensation Event) 與邊界逾時事件 (Boundary Timer Event)
- 提供 External Task 機制實現微服務解耦
- 完整的流程監控與歷程追蹤功能
- 參考實作: [NPDeehan/CamundaSagaPatternExample](https://github.com/NPDeehan/CamundaSagaPatternExample)

**評估的替代方案**:
| 方案 | 優點 | 缺點 | 結論 |
|------|------|------|------|
| Camunda 8 | 雲原生、更好的擴展性 | 學習曲線較陡、授權模式不同 | 未來可升級 |
| Temporal | 強大的工作流程引擎 | 非 BPMN 標準、生態系較小 | 不採用 |
| Axon Framework | 原生 Java、事件溯源 | 複雜度高、需要更多基礎設施 | 不採用 |
| 自建狀態機 | 輕量、完全控制 | 需自行實作補償、監控、重試 | 不採用 |

### 2. Spring Boot 3 + Camunda 7 整合

**決策**: 使用 `camunda-bpm-spring-boot-starter` 7.20.x 版本

**理由**:
- 官方支援的整合方式，維護良好
- 自動配置流程引擎，簡化設定
- 與 Spring Boot 3 的相容性已在 7.18+ 版本驗證

**關鍵配置**:
```yaml
camunda:
  bpm:
    auto-deployment-enabled: true
    job-execution:
      enabled: true
    history-level: full
```

### 3. 微服務通訊模式

**決策**: 採用 Camunda External Task 模式

**理由**:
- 支付與庫存微服務作為 External Task Worker 輪詢任務
- 天然支援長時間執行任務與失敗重試
- 無需額外的訊息佇列基礎設施 (MVP 階段)
- 內建 Lock 機制防止重複處理

**通訊流程**:
```
銷售微服務 (Camunda Engine)
    ↓ 建立 External Task
支付/庫存微服務 (External Task Worker)
    ↓ 輪詢 & 鎖定任務
    ↓ 執行業務邏輯
    ↓ 回報完成/失敗
銷售微服務 (繼續流程)
```

**評估的替代方案**:
| 方案 | 優點 | 缺點 | 結論 |
|------|------|------|------|
| REST 同步呼叫 | 簡單直接 | 阻塞、無內建重試 | 不採用 |
| RabbitMQ | 成熟的訊息佇列 | 額外基礎設施 | 未來可選用 |
| Kafka | 高吞吐量、事件溯源 | 過度設計 (MVP) | 未來可選用 |
| External Task | 內建於 Camunda、簡化架構 | 依賴 Camunda | 採用 |

### 4. 逾時與補償處理

**決策**: 使用 BPMN 邊界逾時事件 + 補償事件

**理由**:
- BPMN 原生支援 `boundaryEvent` 搭配 `timerEventDefinition`
- 補償處理使用 `compensateEventDefinition` 與補償活動
- 可視覺化設計，易於理解與維護

**BPMN 設計要點**:
```xml
<!-- 逾時邊界事件 -->
<boundaryEvent id="timeout" attachedToRef="reservePayment" cancelActivity="true">
  <timerEventDefinition>
    <timeDuration>PT15S</timeDuration>
  </timerEventDefinition>
</boundaryEvent>

<!-- 補償邊界事件 -->
<boundaryEvent id="compensate" attachedToRef="reservePayment">
  <compensateEventDefinition/>
</boundaryEvent>
```

### 5. 冪等性實作策略

**決策**: 訊息 ID + 處理狀態表

**理由**:
- 每個 External Task 攜帶唯一訊息 ID
- 處理前檢查訊息 ID 是否已處理
- 使用資料庫唯一約束確保一致性

**實作方式**:
```java
@Entity
public class ProcessedMessage {
    @Id
    private String messageId;
    private LocalDateTime processedAt;
    private String result;
}
```

### 6. 可觀測性實作

**決策**: Micrometer + OpenTelemetry + Camunda History

**理由**:
- Micrometer 整合 Spring Boot Actuator，提供指標
- OpenTelemetry 提供分散式追蹤
- Camunda History 提供流程執行歷程

**監控項目**:
| 類型 | 工具 | 指標/內容 |
|------|------|----------|
| 指標 | Micrometer | 訂單數量、延遲、錯誤率 |
| 追蹤 | OpenTelemetry | 跨服務請求追蹤 |
| 日誌 | Logback + JSON | 結構化日誌 |
| 流程 | Camunda History | 流程執行狀態、變數歷程 |

### 7. 死信佇列處理

**決策**: Camunda Incident + 自訂死信表

**理由**:
- Camunda 在任務重試耗盡後自動建立 Incident
- 可透過 Camunda Cockpit 監控與人工介入
- 自訂死信表儲存詳細錯誤資訊供分析

**告警機制**:
- Camunda Incident 觸發時發送告警
- 整合 Slack/Email 通知運維人員

## 技術決策摘要

| 項目 | 決策 | 理由 |
|------|------|------|
| SAGA 編排器 | Camunda 7 BPMN | 視覺化流程、內建補償 |
| 微服務通訊 | External Task | 簡化架構、內建重試 |
| 逾時處理 | BPMN Timer Event | 原生支援、可視覺化 |
| 補償處理 | BPMN Compensation | 標準化、可追蹤 |
| 冪等性 | 訊息 ID + 狀態表 | 簡單有效 |
| 可觀測性 | Micrometer + OTEL | 業界標準 |
| 死信處理 | Camunda Incident | 內建監控 |
