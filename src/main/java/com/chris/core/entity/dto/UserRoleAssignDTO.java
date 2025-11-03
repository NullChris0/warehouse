package com.chris.core.entity.dto;

import com.chris.core.entity.po.Role;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Data
public class UserRoleAssignDTO {
    private Integer userId;
    private String userCode;

    @NotNull(message = "可供选择的角色不能为空")
    private List<Role> roleList;

    private List<String> roleCheckList;

    public List<Integer> getRoleIdList() {
        Map<String, Integer> nameIdMap = roleList.stream()
                .filter(role -> role.getRoleState().equals("1"))
                .collect(Collectors.toMap(
                        Role::getRoleName,
                        Role::getRoleId,
                        (a, b) -> a
                ));
        return roleCheckList.stream()
                .map(nameIdMap::get)
                .filter(Objects::nonNull)
                .toList();
    }
}
