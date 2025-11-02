package com.chris.core.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.chris.core.entity.po.UserInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;


/**
* @author qiaoy
* @description 针对表【user_info(用户表)】的数据库操作Mapper
* @createDate 2025-08-27 09:31:29
* @Entity com.chris.core.entity.po.UserInfo
*/
public interface UserInfoMapper extends BaseMapper<UserInfo> {

    // 针对创建人字段，重写默认查询
    IPage<UserInfo> selectDefaultPage(IPage<UserInfo> page, @Param("ew") Wrapper<UserInfo> wrapper);
}




