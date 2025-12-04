# 資料模型：SAGA 銷售編排系統

**日期**: 2025-12-05
**功能分支**: `001-saga-sales-orchestration`

## 領域模型概覽

```
┌─────────────────────────────────────────────────────────────────────┐
│                        銷售限界上下文                                 │
│  ┌─────────────┐                                                    │
│  │   Order     │ ◄─── 聚合根                                        │
│  │  (訂單)     │                                                    │
│  └──────┬──────┘                                                    │
│         │ 1                                                         │
│         │                                                           │
│         ▼ *                                                         │
│  ┌─────────────┐                                                    │
│  │ SagaEvent   │ ◄─── 領域事件                                       │
│  │(SAGA 事件)  │                                                    │
│  └─────────────┘                                                    │
└─────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────┐
│                        支付限界上下文                                 │
│  ┌──────────────────┐                                               │
│  │PaymentReservation│ ◄─── 聚合根                                   │
│  │   (支付預留)      │                                               │
│  └──────────────────┘                                               │
└─────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────┐
│                        庫存限界上下文                                 │
│  ┌────────────────────┐                                             │
│  │InventoryReservation│ ◄─── 聚合根                                  │
│  │    (庫存預留)       │                                             │
│  └────────────────────┘                                             │
└─────────────────────────────────────────────────────────────────────┘
```

## 實體定義

### 1. Order (訂單) - 銷售限界上下文

**角色**: 聚合根
**說明**: 代表一筆銷售交易，是 SAGA 流程的核心實體

| 欄位 | 類型 | 說明 | 約束 |
|------|------|------|------|
| orderId | UUID | 訂單唯一識別碼 | PK, 不可空, 系統產生 |
| customerId | String | 客戶識別碼 | 不可空 |
| productId | String | 商品識別碼 | 不可空 |
| productName | String | 商品名稱 | 不可空 |
| quantity | Integer | 數量 | 不可空, > 0 |
| amount | BigDecimal | 訂單金額 (TWD) | 不可空, > 0 |
| status | OrderStatus | 訂單狀態 | 不可空, 預設 PENDING |
| createdAt | LocalDateTime | 建立時間 | 不可空, 系統產生 |
| updatedAt | LocalDateTime | 更新時間 | 不可空, 自動更新 |
| processInstanceId | String | Camunda 流程實例 ID | 可空 |

**狀態轉換圖**:
```
                    ┌──────────────┐
                    │   PENDING    │ (待處理)
                    └──────┬───────┘
                           │ 發起訂購
              ┌────────────┼────────────┐
              ▼            ▼            ▼
      ┌──────────┐  ┌──────────┐  ┌──────────────┐
      │ CONFIRMED│  │ CANCELLED│  │CANCELLED_    │
      │ (已確認) │  │ (已取消) │  │TIMEOUT(逾時)│
      └──────────┘  └──────────┘  └──────────────┘
```

**狀態定義**:
```java
public enum OrderStatus {
    PENDING,           // 待處理 - 訂單已建立，等待處理
    CONFIRMED,         // 已確認 - 支付與庫存皆成功
    CANCELLED,         // 已取消 - 支付或庫存失敗
    CANCELLED_TIMEOUT  // 已取消（逾時） - 超過 15 秒未完成
}
```

### 2. PaymentReservation (支付預留) - 支付限界上下文

**角色**: 聚合根
**說明**: 代表信用卡額度預留記錄

| 欄位 | 類型 | 說明 | 約束 |
|------|------|------|------|
| reservationId | UUID | 預留唯一識別碼 | PK, 不可空, 系統產生 |
| orderId | UUID | 關聯訂單 ID | 不可空, 外部參照 |
| customerId | String | 客戶識別碼 | 不可空 |
| amount | BigDecimal | 預留金額 (TWD) | 不可空, > 0 |
| status | PaymentStatus | 預留狀態 | 不可空, 預設 RESERVED |
| createdAt | LocalDateTime | 建立時間 | 不可空, 系統產生 |
| updatedAt | LocalDateTime | 更新時間 | 不可空, 自動更新 |

**狀態定義**:
```java
public enum PaymentStatus {
    RESERVED,   // 已預留 - 額度已鎖定
    CONFIRMED,  // 已確認 - 交易完成，額度扣除
    RELEASED    // 已釋放 - 補償完成，額度歸還
}
```

**狀態轉換圖**:
```
┌──────────┐     確認交易     ┌──────────┐
│ RESERVED │ ───────────────► │CONFIRMED │
└────┬─────┘                  └──────────┘
     │ 補償/取消
     ▼
┌──────────┐
│ RELEASED │
└──────────┘
```

### 3. InventoryReservation (庫存預留) - 庫存限界上下文

**角色**: 聚合根
**說明**: 代表商品庫存預留記錄

| 欄位 | 類型 | 說明 | 約束 |
|------|------|------|------|
| reservationId | UUID | 預留唯一識別碼 | PK, 不可空, 系統產生 |
| orderId | UUID | 關聯訂單 ID | 不可空, 外部參照 |
| productId | String | 商品識別碼 | 不可空 |
| quantity | Integer | 預留數量 | 不可空, > 0 |
| status | InventoryStatus | 預留狀態 | 不可空, 預設 RESERVED |
| createdAt | LocalDateTime | 建立時間 | 不可空, 系統產生 |
| updatedAt | LocalDateTime | 更新時間 | 不可空, 自動更新 |

**狀態定義**:
```java
public enum InventoryStatus {
    RESERVED,   // 已預留 - 庫存已鎖定
    CONFIRMED,  // 已確認 - 交易完成，庫存扣除
    RELEASED    // 已釋放 - 補償完成，庫存歸還
}
```

### 4. SagaEvent (SAGA 事件) - 銷售限界上下文

**角色**: 領域事件
**說明**: 記錄 SAGA 流程中的每個步驟，用於審計與追蹤

| 欄位 | 類型 | 說明 | 約束 |
|------|------|------|------|
| eventId | UUID | 事件唯一識別碼 | PK, 不可空, 系統產生 |
| orderId | UUID | 關聯訂單 ID | 不可空, 索引 |
| eventType | SagaEventType | 事件類型 | 不可空 |
| sourceService | String | 來源微服務 | 不可空 |
| payload | String | 事件內容 (JSON) | 可空 |
| timestamp | LocalDateTime | 事件時間 | 不可空, 系統產生 |

**事件類型定義**:
```java
public enum SagaEventType {
    // 訂單相關
    ORDER_CREATED,
    ORDER_CONFIRMED,
    ORDER_CANCELLED,
    ORDER_CANCELLED_TIMEOUT,

    // 支付相關
    PAYMENT_RESERVE_REQUESTED,
    PAYMENT_RESERVED,
    PAYMENT_RESERVE_FAILED,
    PAYMENT_CONFIRM_REQUESTED,
    PAYMENT_CONFIRMED,
    PAYMENT_RELEASE_REQUESTED,
    PAYMENT_RELEASED,

    // 庫存相關
    INVENTORY_RESERVE_REQUESTED,
    INVENTORY_RESERVED,
    INVENTORY_RESERVE_FAILED,
    INVENTORY_CONFIRM_REQUESTED,
    INVENTORY_CONFIRMED,
    INVENTORY_RELEASE_REQUESTED,
    INVENTORY_RELEASED,

    // 系統相關
    SAGA_TIMEOUT,
    SAGA_COMPENSATION_STARTED,
    SAGA_COMPENSATION_COMPLETED
}
```

### 5. ProcessedMessage (已處理訊息) - 共用

**角色**: 冪等性支援
**說明**: 確保訊息不被重複處理

| 欄位 | 類型 | 說明 | 約束 |
|------|------|------|------|
| messageId | String | 訊息唯一識別碼 | PK, 不可空 |
| processedAt | LocalDateTime | 處理時間 | 不可空, 系統產生 |
| result | String | 處理結果 | 可空 |

## 值物件

### Money (金額)

```java
public record Money(BigDecimal amount, String currency) {
    public Money {
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("金額不可為負數");
        }
        if (currency == null || currency.isBlank()) {
            throw new IllegalArgumentException("幣別不可為空");
        }
    }
}
```

### OrderItem (訂單項目)

```java
public record OrderItem(
    String productId,
    String productName,
    int quantity,
    Money unitPrice
) {
    public Money totalPrice() {
        return new Money(
            unitPrice.amount().multiply(BigDecimal.valueOf(quantity)),
            unitPrice.currency()
        );
    }
}
```

## 跨限界上下文關係

```
銷售限界上下文          支付限界上下文          庫存限界上下文
     │                      │                      │
     │  orderId (參照)      │                      │
     │ ────────────────────►│                      │
     │                      │                      │
     │  orderId (參照)                             │
     │ ─────────────────────────────────────────►  │
     │                                             │
```

**說明**:
- 支付預留與庫存預留透過 `orderId` 參照訂單，而非直接的外鍵關聯
- 這是跨限界上下文的最終一致性設計
- 每個限界上下文維護自己的資料，透過事件保持一致

## 索引策略

### Order 表
- `orderId` - 主鍵
- `customerId` - 查詢客戶訂單
- `status` - 狀態查詢
- `createdAt` - 時間範圍查詢

### PaymentReservation 表
- `reservationId` - 主鍵
- `orderId` - 唯一索引，確保一訂單一預留
- `status` - 狀態查詢

### InventoryReservation 表
- `reservationId` - 主鍵
- `orderId` - 唯一索引，確保一訂單一預留
- `productId` - 商品查詢
- `status` - 狀態查詢

### SagaEvent 表
- `eventId` - 主鍵
- `orderId` - 訂單事件查詢
- `eventType` - 事件類型查詢
- `timestamp` - 時間範圍查詢

### ProcessedMessage 表
- `messageId` - 主鍵（唯一約束確保冪等性）
