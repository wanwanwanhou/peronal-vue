package com.campus.activity.service;

import com.campus.activity.entity.Category;
import java.util.List;

/**
 * 活动分类服务接口
 */
public interface CategoryService {

    /**
     * 获取所有启用的分类
     */
    List<Category> getActiveCategories();
}
