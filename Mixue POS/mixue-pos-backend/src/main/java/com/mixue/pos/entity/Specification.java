package com.mixue.pos.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 规格实体类
 */
@Data
@TableName("specification")
public class Specification {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long productId;
    
    private String type;
    
    private String name;
    
    private BigDecimal price;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
