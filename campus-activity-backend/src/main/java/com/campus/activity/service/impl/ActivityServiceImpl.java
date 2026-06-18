package com.campus.activity.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.activity.entity.Activity;
import com.campus.activity.entity.Category;
import com.campus.activity.entity.Registration;
import com.campus.activity.exception.BusinessException;
import com.campus.activity.mapper.ActivityMapper;
import com.campus.activity.mapper.CategoryMapper;
import com.campus.activity.mapper.RegistrationMapper;
import com.campus.activity.service.ActivityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 活动服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ActivityServiceImpl implements ActivityService {

    private final ActivityMapper activityMapper;
    private final CategoryMapper categoryMapper;
    private final RegistrationMapper registrationMapper;

    @Override
    @Transactional
    public void publish(Activity activity, Long userId) {
        // 1. 校验必填字段
        if (activity.getTitle() == null || activity.getTitle().trim().isEmpty()) {
            throw new BusinessException("活动标题不能为空");
        }
        if (activity.getTitle().length() > 200) {
            throw new BusinessException("活动标题不能超过200个字符");
        }
        if (activity.getStartTime() == null) {
            throw new BusinessException("活动开始时间不能为空");
        }
        if (activity.getEndTime() == null) {
            throw new BusinessException("活动结束时间不能为空");
        }

        // 2. 校验时间逻辑
        LocalDateTime now = LocalDateTime.now();
        if (activity.getStartTime().isBefore(now)) {
            throw new BusinessException("活动开始时间不能早于当前时间");
        }
        if (activity.getEndTime().isBefore(activity.getStartTime())) {
            throw new BusinessException("活动结束时间不能早于开始时间");
        }
        if (activity.getRegistrationStart() != null && activity.getRegistrationEnd() != null) {
            if (activity.getRegistrationEnd().isBefore(activity.getRegistrationStart())) {
                throw new BusinessException("报名截止时间不能早于报名开始时间");
            }
            if (activity.getRegistrationEnd().isAfter(activity.getStartTime())) {
                throw new BusinessException("报名截止时间不能晚于活动开始时间");
            }
        }

        // 3. 校验分类是否存在
        if (activity.getCategoryId() != null) {
            Category category = categoryMapper.selectById(activity.getCategoryId());
            if (category == null || category.getStatus() == 0 || category.getDeleted() == 1) {
                throw new BusinessException("所选活动分类不存在或已禁用");
            }
        }

        // 4. 校验地点
        if (activity.getLocation() == null || activity.getLocation().trim().isEmpty()) {
            throw new BusinessException("活动地点不能为空");
        }

        // 5. 设置默认值并保存
        activity.setPublisherId(userId);
        activity.setCurrentParticipants(0);
        activity.setStatus(0); // 待审核
        activity.setDeleted(0);

        activityMapper.insert(activity);
        log.info("活动发布成功: title={}, publisherId={}", activity.getTitle(), userId);
    }

    @Override
    public Activity getDetail(Long id) {
        Activity activity = activityMapper.selectById(id);
        if (activity == null || activity.getDeleted() == 1) {
            throw new BusinessException("活动不存在");
        }
        return activity;
    }

    @Override
    @Transactional
    public void register(Long activityId, Long userId, String remark) {
        // 1. 校验活动
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null || activity.getDeleted() == 1) {
            throw new BusinessException("活动不存在");
        }
        if (activity.getStatus() != 1) {
            throw new BusinessException("活动当前状态不可报名");
        }

        // 2. 校验报名时间
        LocalDateTime now = LocalDateTime.now();
        if (activity.getRegistrationStart() != null && now.isBefore(activity.getRegistrationStart())) {
            throw new BusinessException("报名尚未开始");
        }
        if (activity.getRegistrationEnd() != null && now.isAfter(activity.getRegistrationEnd())) {
            throw new BusinessException("报名已截止");
        }

        // 3. 校验是否已报名
        LambdaQueryWrapper<Registration> checkWrapper = new LambdaQueryWrapper<>();
        checkWrapper.eq(Registration::getActivityId, activityId);
        checkWrapper.eq(Registration::getUserId, userId);
        checkWrapper.ne(Registration::getStatus, 3); // 已取消的不算
        checkWrapper.eq(Registration::getDeleted, 0);
        Long count = registrationMapper.selectCount(checkWrapper);
        if (count > 0) {
            throw new BusinessException("您已报名该活动，请勿重复报名");
        }

        // 4. 校验人数上限（只统计已通过的报名）
        if (activity.getMaxParticipants() > 0) {
            LambdaQueryWrapper<Registration> approvedWrapper = new LambdaQueryWrapper<>();
            approvedWrapper.eq(Registration::getActivityId, activityId);
            approvedWrapper.eq(Registration::getStatus, 1); // 只统计已通过的
            approvedWrapper.eq(Registration::getDeleted, 0);
            Long approvedCount = registrationMapper.selectCount(approvedWrapper);
            if (approvedCount >= activity.getMaxParticipants()) {
                throw new BusinessException("报名人数已满");
            }
        }

        // 5. 创建报名记录（状态：待确认，不计入参与人数）
        Registration registration = new Registration();
        registration.setActivityId(activityId);
        registration.setUserId(userId);
        registration.setRemark(remark);
        registration.setStatus(0); // 待确认
        registration.setDeleted(0);
        registrationMapper.insert(registration);

        log.info("用户报名成功（待审核）: userId={}, activityId={}", userId, activityId);
    }

    @Override
    public Registration checkRegistration(Long activityId, Long userId) {
        LambdaQueryWrapper<Registration> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Registration::getActivityId, activityId);
        wrapper.eq(Registration::getUserId, userId);
        wrapper.eq(Registration::getDeleted, 0);
        wrapper.orderByDesc(Registration::getCreateTime);
        wrapper.last("LIMIT 1");
        return registrationMapper.selectOne(wrapper);
    }

    @Override
    public List<Registration> getMyRegistrations(Long userId) {
        LambdaQueryWrapper<Registration> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Registration::getUserId, userId);
        wrapper.eq(Registration::getDeleted, 0);
        wrapper.orderByDesc(Registration::getCreateTime);
        List<Registration> list = registrationMapper.selectList(wrapper);
        // 填充活动标题
        for (Registration reg : list) {
            Activity a = activityMapper.selectById(reg.getActivityId());
            if (a != null) {
                // 通过反射或临时字段传递标题；这里简单用 remark 字段存标题不合适，
                // 更好的方式在 controller 中处理返回 Map，或使用 VO。
                // 此处保留原样，前端通过 activityId 兜底显示
            }
        }
        return list;
    }

    @Override
    @Transactional
    public void cancelRegistration(Long registrationId, Long userId) {
        Registration registration = registrationMapper.selectById(registrationId);
        if (registration == null || registration.getDeleted() == 1) {
            throw new BusinessException("报名记录不存在");
        }
        if (!registration.getUserId().equals(userId)) {
            throw new BusinessException("无权取消他人的报名");
        }
        if (registration.getStatus() == 3) {
            throw new BusinessException("报名已取消");
        }

        // 记录取消前是否已通过审核
        boolean wasApproved = registration.getStatus() == 1;

        // 逻辑删除报名记录
        registration.setDeleted(1);
        registration.setStatus(3);
        registrationMapper.updateById(registration);

        // 只有已通过的报名才减少参与人数计数
        if (wasApproved) {
            Activity activity = activityMapper.selectById(registration.getActivityId());
            if (activity != null && activity.getCurrentParticipants() > 0) {
                activity.setCurrentParticipants(activity.getCurrentParticipants() - 1);
                activityMapper.updateById(activity);
                log.info("已通过的报名取消，参与人数-1: activityId={}", activity.getId());
            }
        }

        log.info("用户取消报名: userId={}, registrationId={}", userId, registrationId);
    }

    @Override
    public List<Registration> getActivityRegistrations(Long activityId, Long userId) {
        // 1. 校验活动存在
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null || activity.getDeleted() == 1) {
            throw new BusinessException("活动不存在");
        }

        // 2. 校验权限：仅活动发布者可查看
        if (!activity.getPublisherId().equals(userId)) {
            throw new BusinessException(403, "无权查看该活动的报名信息");
        }

        // 3. 查询报名记录
        LambdaQueryWrapper<Registration> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Registration::getActivityId, activityId);
        wrapper.eq(Registration::getDeleted, 0);
        wrapper.orderByDesc(Registration::getCreateTime);
        return registrationMapper.selectList(wrapper);
    }

    @Override
    @Transactional
    public void auditRegistration(Long registrationId, Long userId, Integer status, String auditRemark) {
        // 1. 校验报名记录
        Registration registration = registrationMapper.selectById(registrationId);
        if (registration == null || registration.getDeleted() == 1) {
            throw new BusinessException("报名记录不存在");
        }
        if (registration.getStatus() != 0) {
            throw new BusinessException("该报名记录已被处理，请勿重复审核");
        }

        // 2. 校验活动存在并获取发布者
        Activity activity = activityMapper.selectById(registration.getActivityId());
        if (activity == null || activity.getDeleted() == 1) {
            throw new BusinessException("活动不存在");
        }

        // 3. 校验权限：仅活动发布者可审核
        if (!activity.getPublisherId().equals(userId)) {
            throw new BusinessException(403, "无权审核该活动的报名");
        }

        // 4. 校验审核状态
        if (status == null || (status != 1 && status != 2)) {
            throw new BusinessException("审核状态无效，仅可通过(1)或拒绝(2)");
        }

        // 5. 更新报名记录
        registration.setStatus(status);
        registration.setAuditRemark(auditRemark);
        registrationMapper.updateById(registration);

        // 6. 审核通过：增加参与人数，并检查是否满员自动结束报名
        if (status == 1) {
            activity.setCurrentParticipants(activity.getCurrentParticipants() + 1);
            log.info("报名审核通过，参与人数+1: activityId={}, current={}", activity.getId(), activity.getCurrentParticipants());

            // 检查是否满员，满员则自动结束活动（关闭报名）
            if (activity.getMaxParticipants() > 0 && activity.getCurrentParticipants() >= activity.getMaxParticipants()) {
                activity.setStatus(2); // 已结束
                log.info("报名人数已满，活动自动结束: activityId={}, title={}", activity.getId(), activity.getTitle());
            }

            activityMapper.updateById(activity);
        }
        // 审核拒绝：不做任何人数变动（注册时未计入人数）

        log.info("报名审核完成: registrationId={}, status={}, auditRemark={}, operator={}",
                registrationId, status, auditRemark, userId);
    }

    @Override
    @Transactional
    public void endActivity(Long activityId, Long userId) {
        // 1. 校验活动存在
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null || activity.getDeleted() == 1) {
            throw new BusinessException("活动不存在");
        }

        // 2. 校验权限：仅活动发布者可操作
        if (!activity.getPublisherId().equals(userId)) {
            throw new BusinessException(403, "无权操作该活动");
        }

        // 3. 校验状态：仅进行中的活动可提前结束
        if (activity.getStatus() != 1) {
            throw new BusinessException("仅进行中的活动可以提前结束");
        }

        // 4. 更新状态为已结束
        activity.setStatus(2);
        activityMapper.updateById(activity);

        log.info("活动已提前结束: activityId={}, publisherId={}", activityId, userId);
    }

    @Override
    public Map<String, Object> getStats() {
        LambdaQueryWrapper<Activity> allWrapper = new LambdaQueryWrapper<>();
        allWrapper.eq(Activity::getDeleted, 0);

        List<Activity> allActivities = activityMapper.selectList(allWrapper);

        long ongoingCount = allActivities.stream().filter(a -> a.getStatus() == 1).count();
        long endedCount = allActivities.stream().filter(a -> a.getStatus() == 2).count();
        long totalParticipants = allActivities.stream()
                .filter(a -> a.getCurrentParticipants() != null)
                .mapToLong(Activity::getCurrentParticipants)
                .sum();
        long totalCount = allActivities.size();

        Map<String, Object> stats = new HashMap<>();
        stats.put("ongoingCount", ongoingCount);
        stats.put("endedCount", endedCount);
        stats.put("totalParticipants", totalParticipants);
        stats.put("totalCount", totalCount);
        return stats;
    }

    // ==================== 定时任务：自动结束报名 ====================

    /**
     * 每分钟执行一次，自动结束报名已截止或人数已满的活动
     */
    @Scheduled(fixedRate = 60000)
    @Transactional
    public void autoEndExpiredRegistrations() {
        LocalDateTime now = LocalDateTime.now();
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Activity::getStatus, 1); // 只处理进行中的活动
        wrapper.eq(Activity::getDeleted, 0);

        List<Activity> activeList = activityMapper.selectList(wrapper);
        int endedCount = 0;

        for (Activity activity : activeList) {
            boolean shouldEnd = false;
            String reason = null;

            // 条件1：报名截止时间已过
            if (activity.getRegistrationEnd() != null && now.isAfter(activity.getRegistrationEnd())) {
                shouldEnd = true;
                reason = "报名截止时间已过";
            }

            // 条件2：报名通过人数已满（补充检查，防止并发场景下遗漏）
            if (!shouldEnd && activity.getMaxParticipants() > 0
                    && activity.getCurrentParticipants() >= activity.getMaxParticipants()) {
                shouldEnd = true;
                reason = "报名通过人数已满";
            }

            if (shouldEnd) {
                activity.setStatus(2); // 已结束
                activityMapper.updateById(activity);
                endedCount++;
                log.info("活动自动结束 [{}]: id={}, title={}", reason, activity.getId(), activity.getTitle());
            }
        }

        if (endedCount > 0) {
            log.info("定时任务：本次自动结束了 {} 个活动的报名", endedCount);
        }
    }
}
