package com.campus.admin.vo;

import lombok.Data;

/**
 * 管理后台数据概览
 */
@Data
public class DashboardVO {
    /** 今日新增用户 */
    private Long todayNewUsers;
    /** 今日新增商品 */
    private Long todayNewGoods;
    /** 今日新增订单 */
    private Long todayNewOrders;
    /** 今日GMV */
    private String todayGmv;
    /** 总用户数 */
    private Long totalUsers;
    /** 总商品数 */
    private Long totalGoods;
    /** 总订单数 */
    private Long totalOrders;
    /** 待处理举报数 */
    private Long pendingReports;
}
