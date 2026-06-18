package com.campus.activity.service;

import com.campus.activity.entity.Activity;
import com.campus.activity.entity.Registration;

import java.util.List;
import java.util.Map;

/**
 * 活动服务接口
 */
public interface ActivityService {

    /**
     * 发布活动
     */
    void publish(Activity activity, Long userId);

    /**
     * 获取活动详情（含发布者姓名）
     */
    Activity getDetail(Long id);

    /**
     * 用户报名活动
     */
    void register(Long activityId, Long userId, String remark);

    /**
     * 查询用户对某活动的报名状态
     */
    Registration checkRegistration(Long activityId, Long userId);

    /**
     * 获取用户的报名列表（含活动信息）
     */
    List<Registration> getMyRegistrations(Long userId);

    /**
     * 取消报名
     */
    void cancelRegistration(Long registrationId, Long userId);

    /**
     * 获取某活动的所有报名记录（仅活动发布者可查看）
     */
    List<Registration> getActivityRegistrations(Long activityId, Long userId);

    /**
     * 审核报名（仅活动发布者可操作）
     */
    void auditRegistration(Long registrationId, Long userId, Integer status, String auditRemark);

    /**
     * 提前结束活动（仅活动发布者可操作）
     */
    void endActivity(Long activityId, Long userId);

    /**
     * 获取活动统计数据（公开接口）
     */
    Map<String, Object> getStats();
}
