package com.yufan.secondmall.trade.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RefundDO {

    private Long id;
    private String refundNo;
    private String orderNo;
    private String paymentNo;
    private BigDecimal amount;
    private Integer reason;
    private String reasonDesc;
    private Integer status;
    private Long applyUserId;
    private Integer orderStatusBefore;
    private String thirdRefundNo;
    private LocalDateTime refundTime;
    private Boolean deleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
