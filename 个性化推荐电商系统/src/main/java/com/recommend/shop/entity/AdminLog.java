package com.recommend.shop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("admin_log")
public class AdminLog {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long adminId;
    private String adminName;
    private String module;
    private String action;
    private Long targetId;
    private String targetType;
    private String content;
    private String requestUrl;
    private String requestMethod;
    private String requestParams;
    private String ipAddress;
    private String userAgent;
    private LocalDateTime createdAt;
}
