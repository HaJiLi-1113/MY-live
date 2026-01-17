package com.mylive.web.controller;


import com.mylive.annotation.RecordUserMessage;
import com.mylive.entity.constants.Constants;
import com.mylive.entity.enums.MessageTypeEnum;
import com.mylive.entity.po.UserAction;
import com.mylive.entity.vo.ResponseVO;
import com.mylive.service.UserActionService;
import com.mylive.web.annotation.GlobalInterceptor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.*;

@RestController
@RequestMapping("/userAction")
@Validated
public class UserActionController extends ABaseController{

    @Resource
    private UserActionService userActionService;


    @RequestMapping("/doAction")
    @GlobalInterceptor(checkLogin = true)
    @RecordUserMessage(type = MessageTypeEnum.LIKE)
    public ResponseVO doAction(@NotEmpty String videoId,
                               @NotNull Integer actionType,
                               @Max(value = 2)@Min(value = 1) Integer actionCount,
                               Integer commentId) {
        UserAction userAction = new UserAction();
        userAction.setUserId(getTokenUserInfoDto().getUserId());
        userAction.setVideoId(videoId);
        userAction.setActionType(actionType);
        actionCount = actionCount == null ? Constants.ONE : actionCount;
        userAction.setActionCount(actionCount);
        commentId = commentId == null ? Constants.ZERO : commentId;
        userAction.setCommentId(commentId);
        userActionService.saveAction(userAction);
        return getSuccessResponseVO(null);
    }

}
