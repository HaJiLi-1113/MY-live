package com.mylive.web.controller;

import com.mylive.entity.constants.Constants;
import com.mylive.entity.dto.TokenUserInfoDto;
import com.mylive.entity.enums.PageSize;
import com.mylive.entity.enums.UserActionTypeEnum;
import com.mylive.entity.enums.VideoOrderTypeEnum;
import com.mylive.entity.po.SerInfo;
import com.mylive.entity.query.UserActionQuery;
import com.mylive.entity.query.UserFocusQuery;
import com.mylive.entity.query.VideoInfoQuery;
import com.mylive.entity.vo.PaginationResultVO;
import com.mylive.entity.vo.ResponseVO;
import com.mylive.entity.vo.UserInfoVO;
import com.mylive.service.SerInfoService;
import com.mylive.service.UserActionService;
import com.mylive.service.UserFocusService;
import com.mylive.service.VideoInfoService;
import com.mylive.utils.CopyTools;
import com.mylive.web.annotation.GlobalInterceptor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.*;

@RestController
@RequestMapping("/uhome")
@Validated
public class UHomeController extends ABaseController{

    @Resource
    private SerInfoService serInfoService;

    @Resource
    private VideoInfoService videoInfoService;

    @Resource
    private UserFocusService userFocusService;

    @Resource
    private UserActionService userActionService;

    @RequestMapping("/getUserInfo")
    public ResponseVO getUserInfo(@NotEmpty String userId) {
        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
        SerInfo serInfo = serInfoService.getUserDetailInfo(tokenUserInfoDto==null?null:tokenUserInfoDto.getUserId(), userId);
        UserInfoVO userInfoVO = CopyTools.copy(serInfo, UserInfoVO.class);
        //因为userIndoVO中公告为noticeInfo，而serInfo中公告为notice,不能copy,所以要单独设置
        userInfoVO.setNoticeInfo(serInfo.getNotice());
        return getSuccessResponseVO(userInfoVO);
    }

    @RequestMapping("/updateUserInfo")
    @GlobalInterceptor(checkLogin = true)
    public ResponseVO updateUserinfo(@NotEmpty @Size(max = 20) String nickName,
                                     @NotEmpty @Size(max = 100) String avatar,
                                     @NotNull Integer sex,
                                     @Size(max = 10) String brithday,
                                     @Size(max = 150) String school,
                                     @Size(max = 80) String personIntroduction,
                                     @Size(max = 300)String noticeInfo) {
        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();

        SerInfo serInfo = new SerInfo();
        serInfo.setUserId(tokenUserInfoDto.getUserId());
        serInfo.setNickName(nickName);
        serInfo.setAvatar(avatar);
        serInfo.setSex(sex);
        serInfo.setBirthday(brithday);
        serInfo.setSchool(school);
        serInfo.setPersonIntroduction(personIntroduction);
        serInfo.setNotice(noticeInfo);
        serInfoService.updateUserInfo(serInfo, tokenUserInfoDto);
        return getSuccessResponseVO(null);
    }

    @RequestMapping("/saveTheme")
    @GlobalInterceptor(checkLogin = true)
    public ResponseVO saveTheme(@Min (1) @Max (10) @NotNull Integer theme) {
        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
        SerInfo serInfo = new SerInfo();
        serInfo.setTheme( theme);
        serInfoService.updateSerInfoByUserId(serInfo,tokenUserInfoDto.getUserId() );
        return getSuccessResponseVO(null);
    }

    @RequestMapping("/focus")
    @GlobalInterceptor(checkLogin = true)
    public ResponseVO focus(@NotEmpty String focusUserId) {
        userFocusService.focusUser(getTokenUserInfoDto().getUserId(), focusUserId);
        return getSuccessResponseVO(null);
    }
        @RequestMapping("/cancelFocus")
        @GlobalInterceptor(checkLogin = true)
        public ResponseVO cancelFocus(@NotEmpty String focusUserId) {
        userFocusService.cancelFocusUser(getTokenUserInfoDto().getUserId(), focusUserId);
        return getSuccessResponseVO(null);
    }

    @RequestMapping("/loadFocusList")
    @GlobalInterceptor(checkLogin = true)
    public ResponseVO loadFocusList(Integer pageNO) {
        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
        UserFocusQuery userFocusQuery = new UserFocusQuery();
        userFocusQuery.setUserId(tokenUserInfoDto.getUserId());
        userFocusQuery.setPageNo(pageNO);
        userFocusQuery.setOrderBy("focus_time desc");
        userFocusQuery.setQueryType(Constants.ZERO);
        PaginationResultVO paginationResultVO = userFocusService.findListByPage(userFocusQuery);
        return getSuccessResponseVO(paginationResultVO);
    }
    @RequestMapping("/loadFansList")
    @GlobalInterceptor(checkLogin = true)
    public ResponseVO loadFansList(Integer pageNO) {
        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
        UserFocusQuery userFocusQuery = new UserFocusQuery();
        userFocusQuery.setFocusUserId(tokenUserInfoDto.getUserId());
        userFocusQuery.setPageNo(pageNO);
        userFocusQuery.setOrderBy("focus_time desc");
        userFocusQuery.setQueryType(Constants.ONE);
        PaginationResultVO paginationResultVO = userFocusService.findListByPage(userFocusQuery);
        return getSuccessResponseVO(paginationResultVO);
    }

    @RequestMapping("/loadVideoList")
    public ResponseVO loadVideoList(@NotEmpty String userId, Integer type,Integer pageNO, String videoName,Integer orderType) {
        VideoInfoQuery videoInfoQuery = new VideoInfoQuery();
        if (type != null){
            videoInfoQuery.setPageSize(PageSize.SIZE10.getSize());
        }
        VideoOrderTypeEnum videoOrderTypeEnum = VideoOrderTypeEnum.getByType(orderType);
        if (videoOrderTypeEnum == null){
            videoOrderTypeEnum = VideoOrderTypeEnum.CREATE_TIME;
        }
        videoInfoQuery.setOrderBy(videoOrderTypeEnum.getField()+" desc");
        videoInfoQuery.setVideoNameFuzzy(videoName);
        videoInfoQuery.setPageNo(pageNO);
        videoInfoQuery.setUserId(userId);
        PaginationResultVO paginationResultVO = videoInfoService.findListByPage(videoInfoQuery);
        return getSuccessResponseVO(paginationResultVO);
    }

    @RequestMapping("/loadUserCollection")
    public ResponseVO loadUserCollection(@NotEmpty String userId, Integer pageNO) {

        UserActionQuery userActionQuery = new UserActionQuery();
        userActionQuery.setUserId(userId);
        userActionQuery.setActionType(UserActionTypeEnum.VIDEO_COLLECT.getType());
        userActionQuery.setPageNo(pageNO);
        userActionQuery.setOrderBy("action_time desc");
        userActionQuery.setQueryVideoInfo( true);
        PaginationResultVO paginationResultVO = userActionService.findListByPage(userActionQuery);
        return getSuccessResponseVO(paginationResultVO);
    }

}
