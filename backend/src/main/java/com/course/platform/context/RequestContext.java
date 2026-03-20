package com.course.platform.context;

import com.course.platform.model.User;

public final class RequestContext {

    private static final ThreadLocal<User> HOLDER = new ThreadLocal<>();

    private RequestContext() {
    }

    public static void setUser(User user) {
        HOLDER.set(user);
    }

    public static User getUser() {
        return HOLDER.get();
    }

    public static Long getUserId() {
        User user = HOLDER.get();
        return user == null ? null : user.getId();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
