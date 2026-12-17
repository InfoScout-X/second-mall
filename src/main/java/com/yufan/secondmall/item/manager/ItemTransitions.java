package com.yufan.secondmall.item.manager;

public final class ItemTransitions {
    private static final int PENDING_AUDIT = 1;
    private static final int ON_SALE = 2;
    private static final int LOCKED = 3;
    private static final int SOLD = 4;
    private static final int OFF_SHELF = 5;
    private static final int REJECTED = 6;

    private ItemTransitions() {
    }

    public static int next(int state, String event) {
        if (state < PENDING_AUDIT || state > REJECTED || event == null || event.isEmpty()) {
            throw invalidTransition();
        }
        switch (event) {
            case "AUDIT_PASS":
                if (state == PENDING_AUDIT) {
                    return ON_SALE;
                }
                break;
            case "AUDIT_REJECT":
                if (state == PENDING_AUDIT) {
                    return REJECTED;
                }
                break;
            case "RESUBMIT":
                if (state == REJECTED) {
                    return PENDING_AUDIT;
                }
                break;
            case "LOCK":
                if (state == ON_SALE) {
                    return LOCKED;
                }
                break;
            case "PAY_SUCCESS":
                if (state == LOCKED || state == SOLD) {
                    return SOLD;
                }
                break;
            case "RELEASE":
                if (state == LOCKED || state == ON_SALE) {
                    return ON_SALE;
                }
                break;
            case "OFF_SHELF":
                if (state == ON_SALE) {
                    return OFF_SHELF;
                }
                break;
            case "RE_LIST":
                if (state == OFF_SHELF) {
                    return ON_SALE;
                }
                break;
            case "REFUND_DONE":
                return state == SOLD ? ON_SALE : state;
            case "BAN":
                if (state == PENDING_AUDIT || state == ON_SALE
                        || state == OFF_SHELF || state == REJECTED) {
                    return OFF_SHELF;
                }
                break;
            default:
                break;
        }
        throw invalidTransition();
    }

    private static IllegalArgumentException invalidTransition() {
        return new IllegalArgumentException("商品状态迁移非法");
    }
}
