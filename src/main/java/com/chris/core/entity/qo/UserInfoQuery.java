package com.chris.core.entity.qo;

import lombok.Data;

@Data
public class UserInfoQuery {
    private Integer userId;
    private String userCode;
    private String userType;
    private String userState;
    private String userName;
    private String userPwd;
}
