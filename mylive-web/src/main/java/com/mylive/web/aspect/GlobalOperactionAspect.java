package com.mylive.web.aspect;


import com.mylive.entity.constants.Constants;
import com.mylive.entity.dto.TokenUserInfoDto;
import com.mylive.entity.enums.ResponseCodeEnum;
import com.mylive.exception.BusinessException;
import com.mylive.redis.RedisUtils;
import com.mylive.utils.StringTools;
import com.mylive.web.annotation.GlobalInterceptor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;

import static com.mylive.entity.constants.Constants.TOKEN_KEY;

@Aspect
@Component
@Slf4j
public class GlobalOperactionAspect {


    @Resource
    private RedisUtils redisUtils;

    public GlobalOperactionAspect(RedisUtils redisUtils) {
        this.redisUtils = redisUtils;
    }

    @Before("@annotation(com.mylive.web.annotation.GlobalInterceptor)")
    public void intercept(JoinPoint point) {
        Method method =((MethodSignature) point.getSignature()).getMethod();
        GlobalInterceptor interceptor= method.getAnnotation(GlobalInterceptor.class);
        if (null==interceptor){
            return;
        }
        if (interceptor.checkLogin()){
            checkLogin();
        }
    }

    private void checkLogin() {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        String token = request.getHeader(TOKEN_KEY);
        if (StringTools.isEmpty( token)){
            throw new BusinessException(ResponseCodeEnum.CODE_901);
        }
        TokenUserInfoDto tokenUserInfoDto = (TokenUserInfoDto) redisUtils.get(Constants.REDIS_KEY_TOKEN_WEB+ token);
        if (null==tokenUserInfoDto){
            throw new BusinessException(ResponseCodeEnum.CODE_901);
        }
    }
}
