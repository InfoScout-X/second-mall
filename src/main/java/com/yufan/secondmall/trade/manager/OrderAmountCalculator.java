package com.yufan.secondmall.trade.manager;

import com.yufan.secondmall.common.exception.BizException;
import com.yufan.secondmall.trade.bo.OrderAmountBO;
import com.yufan.secondmall.trade.dto.OrderAmountDTO;
import java.math.BigDecimal;
import java.math.RoundingMode;

public final class OrderAmountCalculator {
    private static final BigDecimal MIN_ITEM_PRICE = new BigDecimal("0.01");
    private static final BigDecimal MAX_ITEM_PRICE = new BigDecimal("50000.00");
    private static final BigDecimal MIN_SHIPPING_FEE = new BigDecimal("0.00");
    private static final BigDecimal MAX_SHIPPING_FEE = new BigDecimal("999.00");
    private static final BigDecimal MIN_PAY_AMOUNT = new BigDecimal("0.01");
    private static final BigDecimal MAX_PAY_AMOUNT = new BigDecimal("50000.00");
    private static final int TRADE_MODE_EXPRESS = 1;
    private static final int TRADE_MODE_MEETUP = 2;

    private OrderAmountCalculator() {
    }

    public static OrderAmountBO calculate(OrderAmountDTO input) {
        if (input == null) {
            throw new IllegalArgumentException("订单金额输入不能为空");
        }
        BigDecimal itemPrice = input.itemPrice();
        BigDecimal shippingFee = input.shippingFee();
        Integer tradeMode = input.tradeMode();
        if (itemPrice == null) {
            throw new IllegalArgumentException("商品金额不能为空");
        }
        if (shippingFee == null) {
            throw new IllegalArgumentException("运费不能为空");
        }
        if (tradeMode == null) {
            throw new IllegalArgumentException("交易方式不能为空");
        }
        if (tradeMode != TRADE_MODE_EXPRESS && tradeMode != TRADE_MODE_MEETUP) {
            throw new IllegalArgumentException("交易方式无效");
        }
        if (itemPrice.compareTo(MIN_ITEM_PRICE) < 0 || itemPrice.compareTo(MAX_ITEM_PRICE) > 0) {
            throw new IllegalArgumentException("商品金额超出允许范围");
        }
        if (shippingFee.compareTo(MIN_SHIPPING_FEE) < 0 || shippingFee.compareTo(MAX_SHIPPING_FEE) > 0) {
            throw new IllegalArgumentException("运费超出允许范围");
        }
        BigDecimal effectiveShippingFee = tradeMode == TRADE_MODE_MEETUP ? BigDecimal.ZERO : shippingFee;
        BigDecimal payAmount = itemPrice.add(effectiveShippingFee);
        if (payAmount.compareTo(MIN_PAY_AMOUNT) < 0 || payAmount.compareTo(MAX_PAY_AMOUNT) > 0) {
            throw new BizException("T3006", "订单应付金额超出允许范围");
        }
        return new OrderAmountBO(
                itemPrice.setScale(2, RoundingMode.HALF_UP),
                effectiveShippingFee.setScale(2, RoundingMode.HALF_UP),
                payAmount.setScale(2, RoundingMode.HALF_UP));
    }
}
