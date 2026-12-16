package com.yufan.secondmall.item.domain;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ItemImageDO {

    private Long id;
    private Long itemId;
    private String imageUrl;
    private Integer sortNo;
    private Boolean deleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
