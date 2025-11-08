package com.chris.core.entity.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class RoleAuthAssignDTO {

    @NotNull(message = "角色ID不能为空")
    private Integer roleId;

    @NotNull(message = "权限列表不能为空")
    private List<Integer> authIds;
}