package com.yufan.secondmall.trade.manager;

import com.yufan.secondmall.trade.bo.OrderAmountBO;
import java.math.BigDecimal;

public final class RefundAmountCalculator {
    private RefundAmountCalculator() {
    }

    public static BigDecimal calculate(OrderAmountBO snapshot) {
        if (snapshot == null) {
            throw new IllegalArgumentException("订单金额快照不能为空");
        }
        BigDecimal payAmount = snapshot.payAmount();
        if (payAmount == null) {
            throw new IllegalArgumentException("应付金额不能为空");
        }
        return payAmount;
    }
}
