package com.yufan.secondmall.trade.manager;

import com.yufan.secondmall.common.exception.BizException;
import com.yufan.secondmall.trade.bo.OrderAmountBO;
import java.math.BigDecimal;

public final class PaymentAmountVerifier {
    private static final String AMOUNT_PATTERN = "[0-9]+\\.[0-9]{2}";
    private static final String ERROR_CODE = "P4004";
    private static final String ERROR_MESSAGE = "支付金额与订单应付金额不一致";

    private PaymentAmountVerifier() {
    }

    public static void verify(OrderAmountBO snapshot, String amount) {
        if (snapshot == null) {
            throw new IllegalArgumentException("订单金额快照不能为空");
        }
        BigDecimal payAmount = snapshot.payAmount();
        if (payAmount == null) {
            throw new IllegalArgumentException("订单应付金额不能为空");
        }
        if (amount == null) {
            throw new IllegalArgumentException("支付金额不能为空");
        }
        if (!amount.matches(AMOUNT_PATTERN)) {
            throw new IllegalArgumentException("支付金额格式无效");
        }
        BigDecimal parsed = new BigDecimal(amount);
        if (parsed.compareTo(payAmount) != 0) {
            throw new BizException(ERROR_CODE, ERROR_MESSAGE);
        }
    }
}
