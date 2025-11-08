package com.chris.core.entity.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

@Data
@Accessors(chain = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AuthInfoVO {

    // 核心字段
    private Integer authId;
    private Integer parentId;
    private String authName;
    private String authType;
    private String authUrl;
    private String authCode;
    private Integer authOrder;
    private String authState;
    private Integer authGrade;

    // 树形结构字段
    private List<AuthInfoVO> childAuth;

    // 构造方法：从 PO 转换
    public static AuthInfoVO fromPO(com.chris.core.entity.po.AuthInfo authInfo) {
        if (authInfo == null) {
            return null;
        }

        AuthInfoVO vo = new AuthInfoVO();
        vo.setAuthId(authInfo.getAuthId());
        vo.setParentId(authInfo.getParentId());
        vo.setAuthName(authInfo.getAuthName());
        vo.setAuthType(authInfo.getAuthType());
        vo.setAuthUrl(authInfo.getAuthUrl());
        vo.setAuthCode(authInfo.getAuthCode());
        vo.setAuthOrder(authInfo.getAuthOrder());
        vo.setAuthState(authInfo.getAuthState());
        vo.setAuthGrade(authInfo.getAuthGrade());

        // 递归转换子菜单
        if (authInfo.getChildAuth() != null && !authInfo.getChildAuth().isEmpty()) {
            List<AuthInfoVO> childVOs = authInfo.getChildAuth().stream()
                    .map(AuthInfoVO::fromPO)
                    .toList();
            vo.setChildAuth(childVOs);
        }

        return vo;
    }
}