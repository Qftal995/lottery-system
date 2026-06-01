package com.example.lotterysystem.dao.dataobject;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class UserDO extends BaseDO {
    private String userName;
    private String password;
    private Encrypt phoneNumber;
    private String email;
    private String identity;
}
