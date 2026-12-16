package com.yufan.secondmall.trade.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderDO {

    private Long id;
    private String orderNo;
    private Long itemId;
    private String itemNo;
    private String itemTitle;
    private Long buyerId;
    private Long sellerId;
    private BigDecimal itemPrice;
    private BigDecimal shippingFee;
    private BigDecimal payAmount;
    private Integer tradeMode;
    private Integer status;
    private String requestId;
    private Integer cancelReason;
    private String receiverName;
    private String receiverMobile;
    private String receiverAddress;
    private String deliverChannel;
    private String deliverNo;
    private LocalDateTime payDeadline;
    private LocalDateTime paidTime;
    private LocalDateTime deliveredTime;
    private LocalDateTime completedTime;
    private LocalDateTime cancelTime;
    private Integer version;
    private Boolean deleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
