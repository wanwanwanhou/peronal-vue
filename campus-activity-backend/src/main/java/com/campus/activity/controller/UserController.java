package com.campus.activity.controller;

import com.campus.activity.common.Result;
import com.campus.activity.dto.UserProfile;
import com.campus.activity.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;

/**
 * 用户个人中心接口
 */
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 获取当前登录用户的个人信息
     */
    @GetMapping("/profile")
    public Result<UserProfile> getProfile(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        UserProfile profile = userService.getProfile(userId);
        return Result.success(profile);
    }

    /**
     * 上传/更换头像
     * 前端已完成裁剪压缩，直接接收裁剪后的小图
     */
    @PostMapping("/avatar")
    public Result<String> updateAvatar(HttpServletRequest request,
                                       @RequestParam("file") MultipartFile file) {
        Long userId = (Long) request.getAttribute("userId");
        String avatarUrl = userService.updateAvatar(userId, file);
        return Result.success("头像上传成功", avatarUrl);
    }
}
