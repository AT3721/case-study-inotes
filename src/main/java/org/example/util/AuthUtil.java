package org.example.util;

import org.example.model.User;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Helper lấy thông tin user đã đăng nhập từ session.
 * Dùng chung trong các controller thay vì lặp lại 3 dòng giống nhau.
 */
public final class AuthUtil {
    private AuthUtil() {
    }

    /**
     * Lấy id của user đang đăng nhập.
     * Chỉ gọi khi AuthFilter đã đảm bảo session có user (URL /admin/*).
     */
    public static int getUserId(HttpServletRequest req) {
        User user = (User) req.getSession().getAttribute("user");
        return user.getId();
    }
}