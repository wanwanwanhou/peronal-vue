package com.campus.activity.service;

import com.campus.activity.dto.LoginRequest;
import com.campus.activity.dto.LoginResponse;
import com.campus.activity.dto.RegisterRequest;
import com.campus.activity.dto.UserProfile;
import org.springframework.web.multipart.MultipartFile;

/**
 * 用户服务接口
 */
public interface UserService {

    /**
     * 用户注册
     */
    void register(RegisterRequest request);

    /**
     * 用户登录
     */
    LoginResponse login(LoginRequest request);

    /**
     * 获取用户个人信息
     */
    UserProfile getProfile(Long userId);

    /**
     * 上传/更换头像
     * 前端已完成裁剪压缩，后端直接保存
     * @return 头像URL
     */
    String updateAvatar(Long userId, MultipartFile file);
}
