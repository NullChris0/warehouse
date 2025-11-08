package com.chris.core.entity.dto;

import com.chris.core.entity.po.AuthInfo;
import lombok.Data;

@Data
public class AuthInfoDTO {
    private Integer authId;  // for delete
    private Integer parentId;
    private String authCode;
    private String authName;
    private String authDesc;
    private String authUrl;
    private Integer authGrade;  // 同下
    private String authType;  // 1-模块 2-列表 3-按钮

    public AuthInfo toPo() {
        AuthInfo po = new AuthInfo();
        po.setAuthCode(this.authCode);
        po.setAuthDesc(this.authDesc);
        po.setAuthGrade(this.authGrade);
        po.setAuthName(this.authName);
        po.setAuthType(this.authType);
        po.setAuthUrl(this.authUrl);
        po.setParentId(this.parentId);
        po.setAuthOrder(0);  // 暂未使用
        return po;
    }
}
