package com.yufan.secondmall.user.domain;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserDO {

    private Long id;
    private String userNo;
    private String mobile;
    private String passwordHash;
    private String nickname;
    private String avatarUrl;
    private Integer role;
    private Integer status;
    private LocalDateTime lastLoginTime;
    private Boolean deleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
