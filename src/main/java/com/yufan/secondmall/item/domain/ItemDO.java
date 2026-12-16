package com.yufan.secondmall.item.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ItemDO {

    private Long id;
    private String itemNo;
    private Long sellerId;
    private Long categoryId;
    private String title;
    private String description;
    private BigDecimal price;
    private BigDecimal shippingFee;
    private Integer tradeMode;
    private String meetupPlace;
    private Integer conditionLevel;
    private Integer status;
    private String lockOrderNo;
    private String auditRemark;
    private String coverUrl;
    private String requestId;
    private Integer version;
    private LocalDateTime publishTime;
    private LocalDateTime soldTime;
    private Boolean deleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
