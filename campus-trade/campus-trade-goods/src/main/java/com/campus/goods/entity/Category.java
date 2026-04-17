package com.campus.goods.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("tb_category")
public class Category implements Serializable {

    /**
     * 分类ID（固定1-7，不使用雪花算法）
     * 1-数码电子, 2-教材书籍, 3-生活用品, 4-交通工具, 5-服装配饰, 6-运动健身, 7-其他
     */
    @TableId(type = IdType.INPUT)
    private Long id;

    private String name;

    private Integer sort;

    private Integer status;
}
