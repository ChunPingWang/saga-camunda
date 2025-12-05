package com.example.payment.domain.model;

/**
 * 支付預留狀態列舉.
 */
public enum PaymentStatus {
    /** 已預留 - 額度已鎖定 */
    RESERVED,

    /** 已確認 - 交易完成，額度扣除 */
    CONFIRMED,

    /** 已釋放 - 補償完成，額度歸還 */
    RELEASED
}
