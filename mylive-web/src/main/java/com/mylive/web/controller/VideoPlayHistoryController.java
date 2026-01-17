package com.mylive.web.controller;


import com.mylive.entity.dto.TokenUserInfoDto;
import com.mylive.entity.query.VideoPlayHistoryQuery;
import com.mylive.entity.vo.PaginationResultVO;
import com.mylive.entity.vo.ResponseVO;
import com.mylive.service.StatisticsInfoService;
import com.mylive.service.VideoPlayHistoryService;
import com.mylive.web.annotation.GlobalInterceptor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotEmpty;

@RestController
@RequestMapping("/history")
@Slf4j
public class VideoPlayHistoryController extends ABaseController{


    @Resource
    private VideoPlayHistoryService videoPlayHistoryService;
    @Resource
    private StatisticsInfoService statisticsInfoService;

    @RequestMapping("/loadHistory")
    @GlobalInterceptor(checkLogin = true)
    public ResponseVO loadHistory(Integer pageNo){
        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
        VideoPlayHistoryQuery query = new VideoPlayHistoryQuery();
        query.setUserId(tokenUserInfoDto.getUserId());
        query.setOrderBy("last_update_time desc");
        query.setPageNo(pageNo);
        query.setQueryVideoDetail( true);
        PaginationResultVO result = videoPlayHistoryService.findListByPage(query);
        return getSuccessResponseVO(result);
    }

    @RequestMapping("/cleanHistory")
    @GlobalInterceptor(checkLogin = true)
    public ResponseVO cleanHistory(){
        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
        VideoPlayHistoryQuery query = new VideoPlayHistoryQuery();
        query.setUserId(tokenUserInfoDto.getUserId());
        videoPlayHistoryService.deleteByParam(query);
        return getSuccessResponseVO(null);
    }

    @RequestMapping("/delHistory")
    @GlobalInterceptor(checkLogin = true)
    public ResponseVO delHistory(@NotEmpty String videoId){
        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
        videoPlayHistoryService.deleteVideoPlayHistoryByUserIdAndVideoId(tokenUserInfoDto.getUserId(),videoId);
        return getSuccessResponseVO(null);
    }

    @RequestMapping("/test")
    public ResponseVO test(){
        statisticsInfoService.statisticsData();
        return getSuccessResponseVO(null);
    }
}
