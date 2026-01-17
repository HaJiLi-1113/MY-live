package com.mylive.aspect;


import com.mylive.annotation.RecordUserMessage;
import com.mylive.component.RedisComponent;
import com.mylive.entity.constants.Constants;
import com.mylive.entity.dto.TokenUserInfoDto;
import com.mylive.entity.enums.MessageTypeEnum;
import com.mylive.entity.enums.PageSize;
import com.mylive.entity.enums.UserActionTypeEnum;
import com.mylive.entity.vo.ResponseVO;
import com.mylive.exception.BusinessException;
import com.mylive.redis.RedisUtils;
import com.mylive.service.UserMessageService;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;

@Aspect
@Component
@Slf4j
public class UserMessageOperactionAspect {

    @Resource
    private RedisComponent redisComponent;

    @Resource
    private UserMessageService userMessageService;

    private static final String PARAMETERS_VIDEOID = "videoId";

    private static final String PARAMETERS_ACTION_TYPE = "actionType";

    private static final String PARAMETERS_REPLY_COMMENT = "replyCommentId";

    private static final String PARAMETERS_AUDIT_REJECT_REASON = "reason";

    private static final String PARAMETERS_CONTENT = "content";
    @Autowired
    private RedisUtils redisUtils;


    @Around("@annotation(com.mylive.annotation.RecordUserMessage)")
    public ResponseVO intercept(ProceedingJoinPoint joinPoint) throws Throwable {
        ResponseVO responseVO = (ResponseVO) joinPoint.proceed();

        Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
        RecordUserMessage recordUserMessage = method.getAnnotation(RecordUserMessage.class);
        if (recordUserMessage != null) {
                saveMessage( recordUserMessage,joinPoint.getArgs(),method.getParameters());
        }
        return responseVO;
    }

    private void saveMessage( RecordUserMessage recordUserMessage, Object[] args, Parameter[] parameters){
        String videoId = null;
        Integer actionType = null;
        Integer replyCommentId = null;
        String content = null;
        for (int i = 0; i < parameters.length; i++) {
            if (parameters[i].getName().equals(PARAMETERS_VIDEOID)) {
                videoId = (String) args[i];
            } else if (parameters[i].getName().equals(PARAMETERS_ACTION_TYPE)) {
                actionType = (Integer) args[i];
            } else if (parameters[i].getName().equals(PARAMETERS_REPLY_COMMENT)) {
                replyCommentId = (Integer) args[i];
            } else if (parameters[i].getName().equals(PARAMETERS_CONTENT)) {
                content = (String) args[i];
            } else if (parameters[i].getName().equals(PARAMETERS_AUDIT_REJECT_REASON)) {
                content = (String) args[i];
            }
        }

        MessageTypeEnum messageTypeEnum = recordUserMessage.type();
        if (UserActionTypeEnum.VIDEO_COLLECT.getType().equals(actionType)){
            messageTypeEnum = MessageTypeEnum.COLLECTION;
        }

        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
        userMessageService.saveUserMessage(videoId,tokenUserInfoDto==null?null:tokenUserInfoDto.getUserId(),messageTypeEnum,content,replyCommentId);
    }

    private TokenUserInfoDto getTokenUserInfoDto(){
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        String token = request.getHeader(Constants.TOKEN_KEY);
        return  redisComponent.getToken(token);
    }

}
