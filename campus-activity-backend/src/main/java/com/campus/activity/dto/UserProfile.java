package com.campus.activity.dto;

import lombok.Data;

/**
 * 用户个人信息 DTO（响应给前端）
 */
@Data
public class UserProfile {
    private Long id;
    private String username;
    private String realName;
    private String studentId;
    private String phone;
    private String email;
    private String avatar;
    private Integer role;
    private String createTime;
}
