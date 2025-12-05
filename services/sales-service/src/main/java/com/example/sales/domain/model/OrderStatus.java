package com.example.sales.domain.model;

/**
 * 訂單狀態列舉.
 */
public enum OrderStatus {
    /** 待處理 - 訂單已建立，等待處理 */
    PENDING,

    /** 已確認 - 支付與庫存皆成功 */
    CONFIRMED,

    /** 已取消 - 支付或庫存失敗 */
    CANCELLED,

    /** 已取消（逾時） - 超過 15 秒未完成 */
    CANCELLED_TIMEOUT
}
