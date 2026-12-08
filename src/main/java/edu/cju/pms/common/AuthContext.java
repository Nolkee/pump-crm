package edu.cju.pms.common;

import edu.cju.pms.entity.sys.SysUser;

public class AuthContext {
    private static final ThreadLocal<SysUser> HOLDER = new ThreadLocal<>();

    public static void set(SysUser user) {
        HOLDER.set(user);
    }

    public static SysUser get() {
        return HOLDER.get();
    }

    public static String getCurrentRealName() {
        SysUser u = HOLDER.get();
        return u != null ? u.getRealName() : "系统管理员";
    }

    public static String getCurrentUsername() {
        SysUser u = HOLDER.get();
        return u != null ? u.getUsername() : "system";
    }

    public static Long getCurrentUserId() {
        SysUser u = HOLDER.get();
        return u != null ? u.getId() : 1L;
    }

    public static void clear() {
        HOLDER.remove();
    }
}
