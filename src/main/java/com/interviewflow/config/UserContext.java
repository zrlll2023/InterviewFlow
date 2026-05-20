package com.interviewflow.config;

public class UserContext {
    private static final ThreadLocal<Long> USER_ID = new ThreadLocal<>();
    private static final Long DEFAULT_USER_ID = 1L;

    public static void setUserId(Long userId) {
        USER_ID.set(userId);
    }

    public static Long getUserId() {
        Long userId = USER_ID.get();
        return userId != null ? userId : DEFAULT_USER_ID;
    }

    public static Long requireUserId() {
        Long userId = USER_ID.get();
        return userId != null ? userId : DEFAULT_USER_ID;
    }

    public static void clear() {
        USER_ID.remove();
    }
}
