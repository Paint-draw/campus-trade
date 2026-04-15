package com.campus.common.utils;

import com.campus.common.constant.CommonConstants;
import jakarta.servlet.http.HttpServletRequest;

/**
 * 用户上下文工具类（从请求头中获取网关解析的用户信息）
 */
public class UserContext {

    private static final ThreadLocal<Long> USER_ID_TL = new ThreadLocal<>();

    public static void setUserId(Long userId) {
        USER_ID_TL.set(userId);
    }

    public static Long getUserId() {
        return USER_ID_TL.get();
    }

    public static void clear() {
        USER_ID_TL.remove();
    }

    public static Long getUserIdFromRequest(HttpServletRequest request) {
        String userIdStr = request.getHeader(CommonConstants.USER_ID_HEADER);
        if (userIdStr == null || userIdStr.isBlank()) {
            return null;
        }
        return Long.parseLong(userIdStr);
    }
}
