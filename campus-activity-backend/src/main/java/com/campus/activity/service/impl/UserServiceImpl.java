package com.campus.activity.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.activity.dto.LoginRequest;
import com.campus.activity.dto.LoginResponse;
import com.campus.activity.dto.RegisterRequest;
import com.campus.activity.dto.UserProfile;
import com.campus.activity.entity.User;
import com.campus.activity.exception.BusinessException;
import com.campus.activity.mapper.UserMapper;
import com.campus.activity.service.UserService;
import com.campus.activity.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * 用户服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    @Override
    @Transactional
    public void register(RegisterRequest request) {
        // 1. 检查用户名是否已存在
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, request.getUsername());
        Long count = userMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BusinessException("用户名已被注册");
        }

        // 2. 检查学号是否已被使用（如果填写了学号）
        if (request.getStudentId() != null && !request.getStudentId().isEmpty()) {
            wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(User::getStudentId, request.getStudentId());
            count = userMapper.selectCount(wrapper);
            if (count > 0) {
                throw new BusinessException("该学号已被注册");
            }
        }

        // 3. 创建用户并写入数据库
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(BCrypt.hashpw(request.getPassword(), BCrypt.gensalt())); // BCrypt加密
        user.setRealName(request.getRealName());
        user.setStudentId(request.getStudentId());
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        user.setRole(0);   // 默认普通用户
        user.setStatus(1); // 正常状态

        userMapper.insert(user);
        log.info("新用户注册: username={}", request.getUsername());
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        // 1. 查用户
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, request.getUsername());
        User user = userMapper.selectOne(wrapper);
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }

        // 2. 检查状态
        if (user.getStatus() == 0) {
            throw new BusinessException("账号已被禁用，请联系管理员");
        }

        // 3. 验证密码
        if (!BCrypt.checkpw(request.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        // 4. 生成Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());

        return new LoginResponse(user.getId(), user.getUsername(), user.getRealName(), token, user.getRole());
    }

    @Override
    public UserProfile getProfile(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        UserProfile profile = new UserProfile();
        profile.setId(user.getId());
        profile.setUsername(user.getUsername());
        profile.setRealName(user.getRealName());
        profile.setStudentId(user.getStudentId());
        profile.setPhone(user.getPhone());
        profile.setEmail(user.getEmail());
        profile.setAvatar(user.getAvatar());
        profile.setRole(user.getRole());
        profile.setCreateTime(user.getCreateTime() != null ? user.getCreateTime().format(fmt) : null);
        return profile;
    }

    @Override
    @Transactional
    public String updateAvatar(Long userId, MultipartFile file) {
        // 1. 文件校验
        validateFile(file);

        // 2. 获取当前用户信息（含旧头像路径）
        User currentUser = userMapper.selectById(userId);
        if (currentUser == null) {
            throw new BusinessException("用户不存在");
        }

        String oldAvatar = currentUser.getAvatar();

        // 3. 保存新头像
        String workDir = System.getProperty("user.dir");
        String dirPath = workDir + File.separator + "uploads" + File.separator + "avatars" + File.separator;
        File dir = new File(dirPath);
        if (!dir.exists()) {
            boolean created = dir.mkdirs();
            if (!created) {
                throw new BusinessException("头像目录创建失败: " + dirPath);
            }
        }

        String ext = ".jpg";
        String newFilename = UUID.randomUUID().toString() + ext;
        File dest = new File(dir, newFilename);

        try {
            file.transferTo(dest);
            log.info("新头像已保存: {}", dest.getAbsolutePath());
        } catch (IOException e) {
            log.error("头像文件保存失败, 目标路径: {}", dest.getAbsolutePath(), e);
            throw new BusinessException("头像上传失败: " + e.getMessage());
        }

        // 4. 更新数据库
        String avatarUrl = "/api/uploads/avatars/" + newFilename;
        User updateUser = new User();
        updateUser.setId(userId);
        updateUser.setAvatar(avatarUrl);
        userMapper.updateById(updateUser);

        // 5. 删除旧头像文件
        deleteOldAvatar(dirPath, oldAvatar);

        return avatarUrl;
    }

    /**
     * 校验上传文件
     */
    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BusinessException("请选择要上传的图片");
        }

        // 校验 MIME 类型
        String contentType = file.getContentType();
        if (contentType == null || !(contentType.equals("image/jpeg")
                || contentType.equals("image/png")
                || contentType.equals("image/webp"))) {
            throw new BusinessException("仅支持 jpg、png、webp 格式的图片");
        }

        // 校验文件大小（不能超过 5MB，与 spring 配置一致）
        if (file.getSize() > 5 * 1024 * 1024) {
            throw new BusinessException("图片大小不能超过 5MB");
        }
    }

    /**
     * 删除旧头像文件
     */
    private void deleteOldAvatar(String dirPath, String oldAvatar) {
        if (oldAvatar == null || oldAvatar.isEmpty()) {
            return;
        }
        try {
            // oldAvatar 格式为 /api/uploads/avatars/xxx.jpg
            String filename = oldAvatar.substring(oldAvatar.lastIndexOf("/") + 1);
            File oldFile = new File(dirPath, filename);
            if (oldFile.exists()) {
                boolean deleted = oldFile.delete();
                if (deleted) {
                    log.info("旧头像已删除: {}", oldFile.getAbsolutePath());
                } else {
                    log.warn("旧头像文件删除失败: {}", oldFile.getAbsolutePath());
                }
            }
        } catch (Exception e) {
            log.warn("删除旧头像时发生异常: {}", e.getMessage());
        }
    }
}
