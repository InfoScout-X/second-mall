package com.yufan.secondmall.trade.manager;

import com.yufan.secondmall.common.exception.BizException;

public final class OrderTransitions {
    private static final int CREATED = 0;
    private static final int PAID = 1;
    private static final int DELIVERED = 2;
    private static final int COMPLETED = 3;
    private static final int CANCELLED = 4;
    private static final int REFUNDING = 5;
    private static final int REFUNDED = 6;

    private static final String ERR_INVALID_TRANSITION = "T3004";
    private static final String ERR_REFUND_REJECT = "P4005";
    private static final String MSG_INVALID_TRANSITION = "订单当前状态不允许该操作";
    private static final String MSG_REFUND_REJECT = "退款状态已变化，请刷新";

    private OrderTransitions() {
    }

    public static int next(int state, String event, int before) {
        if (state < CREATED || state > REFUNDED || event == null || event.isEmpty()) {
            throw invalidTransition();
        }
        switch (event) {
            case "PAY_SUCCESS":
                if (state == CREATED || state == PAID) {
                    return PAID;
                }
                break;
            case "CANCEL_BUYER":
            case "CANCEL_SELLER":
                if (state == CREATED) {
                    return CANCELLED;
                }
                break;
            case "TIMEOUT":
                if (state == CREATED) {
                    return CANCELLED;
                }
                if (state == PAID) {
                    return PAID;
                }
                break;
            case "DELIVER":
                if (state == PAID) {
                    return DELIVERED;
                }
                break;
            case "CONFIRM":
                if (state == DELIVERED) {
                    return COMPLETED;
                }
                break;
            case "APPLY_REFUND":
                if (state == PAID || state == DELIVERED) {
                    return REFUNDING;
                }
                break;
            case "REFUND_SUCCESS":
                if (state == REFUNDING || state == REFUNDED) {
                    return REFUNDED;
                }
                break;
            case "REFUND_REJECT":
                if (state != REFUNDING) {
                    break;
                }
                if (before == PAID || before == DELIVERED) {
                    return before;
                }
                throw new BizException(ERR_REFUND_REJECT, MSG_REFUND_REJECT);
            default:
                break;
        }
        throw invalidTransition();
    }

    private static BizException invalidTransition() {
        return new BizException(ERR_INVALID_TRANSITION, MSG_INVALID_TRANSITION);
    }
}
