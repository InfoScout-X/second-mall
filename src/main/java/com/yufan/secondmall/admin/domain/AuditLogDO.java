package com.yufan.secondmall.admin.domain;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AuditLogDO {

    private Long id;
    private Integer bizType;
    private String bizNo;
    private String action;
    private Integer beforeStatus;
    private Integer afterStatus;
    private Integer operatorType;
    private Long operatorId;
    private String remark;
    private Boolean deleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
