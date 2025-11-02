package com.chris.core.mapper;

import com.chris.core.entity.po.Role;
import com.chris.core.entity.po.UserRole;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
* @author qiaoy
* @description 针对表【user_role(用户角色表)】的数据库操作Mapper
* @createDate 2025-08-27 09:31:34
* @Entity com.chris.core.entity.po.UserRole
*/
public interface UserRoleMapper extends BaseMapper<UserRole> {

    List<Role> selectRolesByUserId(@Param("userId") Integer userId);
}




