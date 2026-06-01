package com.example.lotterysystem.service.impl;

// 或者其他具体的验证码类，如 CircleCaptcha

import com.example.lotterysystem.common.errorcode.ServiceErrorCodeConstants;
import com.example.lotterysystem.common.exception.ServiceException;
import com.example.lotterysystem.common.utils.*;
import com.example.lotterysystem.service.VerificationCodeService;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class VerificationCodeServiceImpl implements VerificationCodeService {
    @Autowired
    private SMSUtil smsUtil;
    @Autowired
    private RedisUtil redisUtil;
    //对于redis里面的的key需要标准话：为了区分业务，我们应该定义前缀：
    private static final String VERIFICATION_CODE_PREFIX="VERIFICATION_CODE:";

    //设置过期时间60秒
    private static final Long VERIFICATION_CODE_TIMEOUT=60L;
    private static final String VERIFICATION_CODE_TEMPLATE_CODE="SMS_329280720";

    @SneakyThrows
    @Override
    public void sendVerificationCode(String phoneNumber) {
        //校验手机号
        if(!RegexUtil.checkMobile(phoneNumber)){
            throw new ServiceException(ServiceErrorCodeConstants.PHONE_NUMBER_ERROR);
        }
        //生成随机验证码
        String code= CaptchaUtil.getCaptcha(4);

        //发送验证码
        Map<String,String> map= new HashMap<>();
        map.put("code",code);
        smsUtil.sendMessage(VERIFICATION_CODE_TEMPLATE_CODE,phoneNumber,
                JacksonUtil.writeValueAsString(map));

        //缓存验证码
        redisUtil.set(VERIFICATION_CODE_PREFIX+phoneNumber,code,VERIFICATION_CODE_TIMEOUT);


    }

    @Override
    public String getVerificationCode(String phoneNumber) {
        if(!RegexUtil.checkMobile(phoneNumber)){
            throw new ServiceException(ServiceErrorCodeConstants.PHONE_NUMBER_ERROR);
        }
       return redisUtil.get(VERIFICATION_CODE_PREFIX+phoneNumber);


    }
}
