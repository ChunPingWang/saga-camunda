package com.example.inventory.domain.model;

/**
 * 庫存預留狀態列舉.
 */
public enum InventoryStatus {
    /** 已預留 - 庫存已鎖定 */
    RESERVED,

    /** 已確認 - 交易完成，庫存扣除 */
    CONFIRMED,

    /** 已釋放 - 補償完成，庫存歸還 */
    RELEASED
}
