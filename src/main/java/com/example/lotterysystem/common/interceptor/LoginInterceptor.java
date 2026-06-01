package com.example.lotterysystem.common.interceptor;

import com.example.lotterysystem.common.utils.JWTUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
@Slf4j
@Component
public class LoginInterceptor implements HandlerInterceptor {
    /**
     * 预处理，业务处理之前调用
     */

    @Override
    public boolean  preHandle(HttpServletRequest request, HttpServletResponse response, Object handler){
        //获取请求头
        String token = request.getHeader("user_token");
        log.info("获取token：为{}",token);
        log.info("获取路径：为{}",request.getRequestURL());
        //令牌解析
        Claims claims = JWTUtil.parseJWT(token);
        if(claims==null){
            log.info("解析JWT失败");
            response.setStatus(401);
            return false;
        }
        log.info("解析JWT成功");
        return true;

    }


}
