package com.chris.core.service;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.chris.core.constant.Constants;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@Slf4j
public class AutoFillMetaObjHandler implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {
        log.info("字段插入自动填充正在执行");
        Integer currentUser = TokenService.getLoginUser().getUserId();
        this.strictInsertFill(metaObject, Constants.CREATE_TIME, LocalDateTime.class, LocalDateTime.now());
        this.strictInsertFill(metaObject, Constants.UPDATE_TIME, LocalDateTime.class, LocalDateTime.now());
        this.strictInsertFill(metaObject, Constants.CREATOR, Integer.class, currentUser);
        this.strictUpdateFill(metaObject, Constants.UPDATER, Integer.class, currentUser);
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        log.info("字段更新自动填充正在执行");
        Integer currentUser = TokenService.getLoginUser().getUserId();
        this.strictUpdateFill(metaObject, Constants.UPDATE_TIME, LocalDateTime.class, LocalDateTime.now());
        this.strictUpdateFill(metaObject, Constants.UPDATER, Integer.class, currentUser);
    }
}
