package com.campus.admin.service;

import com.campus.admin.vo.DashboardVO;

public interface DashboardService {

    /** 管理后台首页概览数据 */
    DashboardVO getDashboard();

    /** 刷新缓存（数据变更后调用） */
    void refreshCache();
}
