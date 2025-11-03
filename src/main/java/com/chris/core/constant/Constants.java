package com.chris.core.constant;

/**
 * 常量类:
 */
public interface Constants {
    // 自定义业务异常模块名
    String M_AUTH = "auth-module";
    String M_USER = "user-module";
    String M_ROLE = "role-module";

    // MetaObjectHandler
    String CREATE_TIME = "createTime";
    String UPDATE_TIME = "updateTime";

    String CREATOR = "createBy";
    String UPDATER = "updateBy";

    //用户未审核
    String USER_STATE_NOT_PASS = "0";

    //用户已审核
    String USER_STATE_PASS = "1";

    long ONE_SECOND_MILLIS = 1000;

    long ONE_MINUTE_MILLIS = 60 * ONE_SECOND_MILLIS;

    // 自动识别json对象白名单配置（仅允许解析的包名，范围越小越安全）
    String[] JSON_WHITELIST_STR = {"com.chris"};

    String REDIS_KEY_PREFIX = "WAREHOUSE:";
    //JWT TOKEN KEY
    String REDIS_TOKEN_KEY = REDIS_KEY_PREFIX + "TOKEN:";
    // 验证码KEY
    String REDIS_AUTH_KEY = REDIS_KEY_PREFIX + "AUTH:";
    // MENU KEY
    String REDIS_MENU_KEY = REDIS_KEY_PREFIX + "MENU:";
}
