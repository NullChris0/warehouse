package com.chris.core.mapper;

import com.chris.core.entity.po.AuthInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
* @author qiaoy
* @description 针对表【auth_info(权限表)】的数据库操作Mapper
* @createDate 2025-08-27 09:30:41
* @Entity com.chris.core.entity.po.AuthInfo
*/
public interface AuthInfoMapper extends BaseMapper<AuthInfo> {

    /**
     * 三表查询，根据用户id查询用户的权限信息，涉及到的表有：auth_info、user_role、role_auth
     */
    List<AuthInfo> selectAuthInfoByUserId(Integer userId);
}




