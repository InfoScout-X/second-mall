package com.yufan.secondmall.trade.dto;

import java.math.BigDecimal;

public record OrderAmountDTO(BigDecimal itemPrice, BigDecimal shippingFee, Integer tradeMode) {
}
