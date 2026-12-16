package com.yufan.secondmall.item.domain;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CategoryDO {

    private Long id;
    private Long parentId;
    private String name;
    private Integer sortNo;
    private Boolean deleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
