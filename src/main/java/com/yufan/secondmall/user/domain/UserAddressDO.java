package com.yufan.secondmall.user.domain;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserAddressDO {

    private Long id;
    private Long userId;
    private String receiverName;
    private String receiverMobile;
    private String province;
    private String city;
    private String district;
    private String detail;
    private Boolean defaultAddress;
    private Boolean deleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
