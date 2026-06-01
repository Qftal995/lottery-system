package com.example.lotterysystem.service;

import com.example.lotterysystem.controller.param.UserLoginParam;
import com.example.lotterysystem.controller.param.UserRegisterParam;
import com.example.lotterysystem.service.dto.UserDTO;
import com.example.lotterysystem.service.dto.UserLoginDTO;
import com.example.lotterysystem.service.dto.UserRegisterDTO;
import com.example.lotterysystem.service.enums.UserIdentityEnum;

import java.util.List;

public interface UserService {

    UserRegisterDTO register(UserRegisterParam param);

    //用户登录
    UserLoginDTO login(UserLoginParam param);

    //根据身份查询人员列表
    //identity:如果为空，查询各个身份人员列表
    List<UserDTO> findUserInfo(UserIdentityEnum identity);
}
