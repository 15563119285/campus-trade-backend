package com.suyuanbo.campus.security;

public final class UserContext {

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    public static LoginUser get() {
        return HOLDER.get();
    }

    public static Long getUserId() {
        LoginUser user = HOLDER.get();
        if (user == null) {
            throw new IllegalStateException("当前请求未登录");
        }
        return user.id();
    }

    public static void clear() {
        HOLDER.remove();
    }

    public record LoginUser(Long id, String username, String role) {
    }
}
