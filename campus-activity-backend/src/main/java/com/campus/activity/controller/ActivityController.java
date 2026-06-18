package com.campus.activity.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.activity.common.Result;
import com.campus.activity.entity.Activity;
import com.campus.activity.entity.Registration;
import com.campus.activity.exception.BusinessException;
import com.campus.activity.mapper.ActivityMapper;
import com.campus.activity.mapper.RegistrationMapper;
import com.campus.activity.service.ActivityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 活动发布与操作接口
 */
@Slf4j
@RestController
@RequestMapping("/api/activity")
@RequiredArgsConstructor
public class ActivityController {

    private final ActivityService activityService;
    private final ActivityMapper activityMapper;
    private final RegistrationMapper registrationMapper;

    /**
     * 发布活动
     */
    @PostMapping("/publish")
    public Result<Void> publish(@RequestBody Activity activity, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        activityService.publish(activity, userId);
        return Result.success("活动发布成功，等待管理员审核");
    }

    /**
     * 获取审核通过的活动列表（公开接口）
     */
    @GetMapping("/list")
    public Result<List<Activity>> getApprovedActivities() {
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Activity::getStatus, 1);
        wrapper.eq(Activity::getDeleted, 0);
        wrapper.orderByDesc(Activity::getCreateTime);
        List<Activity> list = activityMapper.selectList(wrapper);
        return Result.success(list);
    }

    /**
     * 获取活动统计数据（公开接口）
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        Map<String, Object> stats = activityService.getStats();
        return Result.success(stats);
    }

    /**
     * 获取活动详情（公开接口）
     */
    @GetMapping("/detail/{id}")
    public Result<Activity> getDetail(@PathVariable Long id) {
        Activity activity = activityService.getDetail(id);
        return Result.success(activity);
    }

    /**
     * 用户报名活动
     */
    @PostMapping("/register")
    public Result<Void> register(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Long activityId = Long.valueOf(body.get("activityId").toString());
        String remark = (String) body.get("remark");
        activityService.register(activityId, userId, remark);
        return Result.success("报名成功");
    }

    /**
     * 查询当前用户对某活动的报名状态
     */
    @GetMapping("/check-registration/{activityId}")
    public Result<Registration> checkRegistration(@PathVariable Long activityId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Registration registration = activityService.checkRegistration(activityId, userId);
        return Result.success(registration);
    }

    /**
     * 获取当前用户的报名列表
     */
    @GetMapping("/my-registrations")
    public Result<List<Registration>> getMyRegistrations(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<Registration> list = activityService.getMyRegistrations(userId);
        return Result.success(list);
    }

    /**
     * 取消报名
     */
    @PostMapping("/cancel-registration/{id}")
    public Result<Void> cancelRegistration(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        activityService.cancelRegistration(id, userId);
        return Result.success("已取消报名");
    }

    /**
     * 获取当前用户发布的所有活动（含审核状态）
     */
    @GetMapping("/my")
    public Result<List<Activity>> getMyActivities(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Activity::getPublisherId, userId);
        wrapper.eq(Activity::getDeleted, 0);
        wrapper.orderByDesc(Activity::getCreateTime);
        List<Activity> list = activityMapper.selectList(wrapper);
        return Result.success(list);
    }

    /**
     * 上传活动海报
     */
    @PostMapping("/upload-poster")
    public Result<String> uploadPoster(@RequestParam("file") MultipartFile file) {
        // 1. 校验文件
        if (file.isEmpty()) {
            throw new BusinessException("请选择要上传的图片");
        }
        String contentType = file.getContentType();
        if (contentType == null || !(contentType.equals("image/jpeg")
                || contentType.equals("image/png")
                || contentType.equals("image/webp"))) {
            throw new BusinessException("仅支持 jpg、png、webp 格式的图片");
        }
        if (file.getSize() > 5 * 1024 * 1024) {
            throw new BusinessException("图片大小不能超过 5MB");
        }

        // 2. 保存文件
        String workDir = System.getProperty("user.dir");
        String dirPath = workDir + File.separator + "uploads" + File.separator + "posters" + File.separator;
        File dir = new File(dirPath);
        if (!dir.exists()) {
            boolean created = dir.mkdirs();
            if (!created) {
                throw new BusinessException("海报目录创建失败");
            }
        }

        String ext = ".jpg";
        String originalName = file.getOriginalFilename();
        if (originalName != null && originalName.contains(".")) {
            ext = originalName.substring(originalName.lastIndexOf("."));
        }
        String newFilename = UUID.randomUUID().toString() + ext;
        File dest = new File(dir, newFilename);

        try {
            file.transferTo(dest);
            log.info("海报已保存: {}", dest.getAbsolutePath());
        } catch (IOException e) {
            log.error("海报文件保存失败", e);
            throw new BusinessException("海报上传失败: " + e.getMessage());
        }

        String posterUrl = "/api/uploads/posters/" + newFilename;
        return Result.success("海报上传成功", posterUrl);
    }

    // ==================== 报名审核（活动发布者） ====================

    /**
     * 获取某活动的报名列表（仅活动发布者可查看）
     */
    @GetMapping("/registrations/{activityId}")
    public Result<List<Registration>> getActivityRegistrations(@PathVariable Long activityId,
                                                                HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<Registration> list = activityService.getActivityRegistrations(activityId, userId);
        return Result.success(list);
    }

    /**
     * 提前结束活动（仅活动发布者可操作）
     */
    @PostMapping("/end/{id}")
    public Result<Void> endActivity(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        activityService.endActivity(id, userId);
        return Result.success("活动已提前结束");
    }

    /**
     * 审核报名（仅活动发布者可操作）
     */
    @PostMapping("/audit-registration")
    public Result<Void> auditRegistration(@RequestBody Map<String, Object> body,
                                          HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Long registrationId = Long.valueOf(body.get("registrationId").toString());
        Integer status = Integer.valueOf(body.get("status").toString());
        String auditRemark = (String) body.get("auditRemark");
        activityService.auditRegistration(registrationId, userId, status, auditRemark);
        String msg = status == 1 ? "报名已通过" : "报名已拒绝";
        return Result.success(msg);
    }
}
