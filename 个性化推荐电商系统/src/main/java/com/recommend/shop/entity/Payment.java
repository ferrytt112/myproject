package com.recommend.shop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("payment")
public class Payment {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String paymentNo;
    private Long orderId;
    private String orderNo;
    private Long userId;
    private BigDecimal payAmount;
    private Integer payType;
    private Integer payStatus;
    private LocalDateTime payTime;
    private LocalDateTime callbackTime;
    private String callbackContent;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
