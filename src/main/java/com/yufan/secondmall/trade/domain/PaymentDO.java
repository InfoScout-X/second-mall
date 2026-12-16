package com.yufan.secondmall.trade.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PaymentDO {

    private Long id;
    private String paymentNo;
    private String orderNo;
    private String channel;
    private BigDecimal amount;
    private Integer status;
    private String thirdTradeNo;
    private LocalDateTime paidTime;
    private String failReason;
    private Boolean deleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
