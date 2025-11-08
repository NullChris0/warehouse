package com.chris.core.mapper;
import java.util.List;
import org.apache.ibatis.annotations.Param;

import com.chris.core.entity.po.RoleAuth;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
* @author qiaoy
* @description 针对表【role_auth(角色权限表)】的数据库操作Mapper
* @createDate 2025-08-27 09:31:12
* @Entity com.chris.core.entity.po.RoleAuth
*/
public interface RoleAuthMapper extends BaseMapper<RoleAuth> {

    List<RoleAuth> selectAuthIdByRoleId(@Param("roleId") Integer roleId);
}




