package com.chris.core.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.chris.core.entity.po.Role;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
* @author qiaoy
* @description 针对表【role(角色表)】的数据库操作Mapper
* @createDate 2025-08-27 09:31:09
* @Entity com.chris.core.entity.po.Role
*/
public interface RoleMapper extends BaseMapper<Role> {

    IPage<Role> selectDefaultPage(IPage<Role> page, @Param("ew") Wrapper<Role> wrapper);

}




