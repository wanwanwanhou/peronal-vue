package com.campus.activity.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.activity.common.Result;
import com.campus.activity.dto.AuditRequest;
import com.campus.activity.entity.Activity;
import com.campus.activity.entity.User;
import com.campus.activity.exception.BusinessException;
import com.campus.activity.mapper.ActivityMapper;
import com.campus.activity.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 管理员后台接口
 */
@Slf4j
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final ActivityMapper activityMapper;
    private final UserMapper userMapper;

    /**
     * 校验当前用户是否为管理员
     */
    private void checkAdmin(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        User user = userMapper.selectById(userId);
        if (user == null || user.getRole() == null || user.getRole() != 2) {
            throw new BusinessException(403, "无权操作，仅管理员可访问");
        }
    }

    /* ==================== 活动审核 ==================== */

    /**
     * 获取待审核活动列表
     */
    @GetMapping("/activities/pending")
    public Result<List<Activity>> getPendingActivities(HttpServletRequest request) {
        checkAdmin(request);
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Activity::getStatus, 0);
        wrapper.eq(Activity::getDeleted, 0);
        wrapper.orderByDesc(Activity::getCreateTime);
        List<Activity> list = activityMapper.selectList(wrapper);
        return Result.success(list);
    }

    /**
     * 获取所有活动（管理员用）
     */
    @GetMapping("/activities/all")
    public Result<List<Activity>> getAllActivities(HttpServletRequest request) {
        checkAdmin(request);
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Activity::getDeleted, 0);
        wrapper.orderByDesc(Activity::getCreateTime);
        List<Activity> list = activityMapper.selectList(wrapper);
        return Result.success(list);
    }

    /**
     * 审核通过
     */
    @PostMapping("/activity/approve/{id}")
    @Transactional
    public Result<Void> approveActivity(@PathVariable Long id,
                                        @RequestBody(required = false) AuditRequest auditRequest,
                                        HttpServletRequest request) {
        checkAdmin(request);
        Activity activity = activityMapper.selectById(id);
        if (activity == null) {
            throw new BusinessException("活动不存在");
        }
        if (activity.getStatus() != 0) {
            throw new BusinessException("该活动状态不是待审核，无法审核通过");
        }

        activity.setStatus(1); // 进行中
        activity.setAuditRemark(auditRequest != null ? auditRequest.getRemark() : null);
        activityMapper.updateById(activity);
        log.info("管理员审核通过活动: id={}, title={}", id, activity.getTitle());
        return Result.success("审核通过");
    }

    /**
     * 审核不通过
     */
    @PostMapping("/activity/reject/{id}")
    @Transactional
    public Result<Void> rejectActivity(@PathVariable Long id,
                                       @RequestBody(required = false) AuditRequest auditRequest,
                                       HttpServletRequest request) {
        checkAdmin(request);
        Activity activity = activityMapper.selectById(id);
        if (activity == null) {
            throw new BusinessException("活动不存在");
        }
        if (activity.getStatus() != 0) {
            throw new BusinessException("该活动状态不是待审核，无法驳回");
        }

        activity.setStatus(4); // 审核不通过
        activity.setAuditRemark(auditRequest != null ? auditRequest.getRemark() : null);
        activityMapper.updateById(activity);
        log.info("管理员驳回活动: id={}, title={}", id, activity.getTitle());
        return Result.success("已驳回");
    }

    /**
     * 管理员结束活动（仅结束报名，数据保留）
     * 只能结束进行中(1)的活动
     */
    @PostMapping("/activity/end/{id}")
    @Transactional
    public Result<Void> endActivity(@PathVariable Long id,
                                    HttpServletRequest request) {
        checkAdmin(request);
        Activity activity = activityMapper.selectById(id);
        if (activity == null || activity.getDeleted() == 1) {
            throw new BusinessException("活动不存在");
        }
        if (activity.getStatus() != 1) {
            throw new BusinessException("仅进行中的活动可以结束");
        }

        activity.setStatus(2); // 已结束
        activityMapper.updateById(activity);
        log.info("管理员结束活动: id={}, title={}", id, activity.getTitle());
        return Result.success("活动已结束");
    }

    /**
     * 删除活动（逻辑删除）
     * 使用 POST 方法以避免某些环境对 DELETE 方法的兼容性问题
     */
    @PostMapping("/activity/remove/{id}")
    @Transactional
    public Result<Void> deleteActivity(@PathVariable Long id,
                                       HttpServletRequest request) {
        checkAdmin(request);
        Activity activity = activityMapper.selectById(id);
        if (activity == null) {
            throw new BusinessException("活动不存在");
        }

        activityMapper.deleteById(id);
        log.info("管理员删除活动: id={}, title={}", id, activity.getTitle());
        return Result.success("活动已删除");
    }
}
