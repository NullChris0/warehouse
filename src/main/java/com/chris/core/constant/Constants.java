package com.chris.core.constant;

/**
 * 常量类:
 */
public interface Constants {

    // ==================== 自定义业务异常 相关 ====================

    String M_AUTH = "auth-module";
    String M_USER = "user-module";
    String M_ROLE = "role-module";
    String M_TRANS = "transship-module";

    // ==================== MetaObjectHandler 相关 ====================

    String CREATE_TIME = "createTime";
    String UPDATE_TIME = "updateTime";

    String CREATOR = "createBy";
    String UPDATER = "updateBy";

    // ==================== Domain 相关 ====================

    //用户未审核
    String USER_STATE_NOT_PASS = "0";

    //用户已审核
    String USER_STATE_PASS = "1";

    // ==================== Time 相关 ====================

    long ONE_SECOND_MILLIS = 1000;

    long ONE_MINUTE_MILLIS = 60 * ONE_SECOND_MILLIS;

    // ==================== Redis Key 相关 ====================

    String REDIS_KEY_PREFIX = "WAREHOUSE:";
    //JWT TOKEN KEY
    String REDIS_TOKEN_KEY = REDIS_KEY_PREFIX + "TOKEN:";
    // 验证码KEY
    String REDIS_AUTH_KEY = REDIS_KEY_PREFIX + "AUTH:";

    // ==================== Spring Cache 相关 ====================

    // 系统展示的完整权限树信息
    String CACHE_SYS_AUTHS = "sysAuths";
    // 登录用户拥有的权限树
    String CACHE_USER_MENUS = "userMenus";
}
