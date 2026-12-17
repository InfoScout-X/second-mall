package com.yufan.secondmall.trade.bo;

import java.math.BigDecimal;

public record OrderAmountBO(BigDecimal itemPrice, BigDecimal shippingFee, BigDecimal payAmount) {
}
