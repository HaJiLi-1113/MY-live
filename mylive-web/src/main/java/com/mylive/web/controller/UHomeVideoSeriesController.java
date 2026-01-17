package com.mylive.web.controller;

import com.mylive.entity.dto.TokenUserInfoDto;
import com.mylive.entity.enums.ResponseCodeEnum;
import com.mylive.entity.po.UserVideoSeries;
import com.mylive.entity.po.UserVideoSeriesVideo;
import com.mylive.entity.po.VideoInfo;
import com.mylive.entity.query.UserVideoSeriesQuery;
import com.mylive.entity.query.UserVideoSeriesVideoQuery;
import com.mylive.entity.query.VideoInfoQuery;
import com.mylive.entity.vo.ResponseVO;
import com.mylive.entity.vo.UserVideoSeriesDetailVO;
import com.mylive.exception.BusinessException;
import com.mylive.service.*;
import com.mylive.web.annotation.GlobalInterceptor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.*;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/uhome/series")
@Validated
public class UHomeVideoSeriesController extends ABaseController{



    @Resource
    private VideoInfoService videoInfoService;
    @Resource
    private UserVideoSeriesService userVideoSeriesService;
    @Resource
    private UserVideoSeriesVideoService userVideoSeriesVideoService;


    @RequestMapping("/loadVideoSeries")
    public ResponseVO loadVideoSeries(@NotEmpty String userId){
        List<UserVideoSeries> videoSeries = userVideoSeriesService.getUserAllSeries(userId);
        return getSuccessResponseVO(videoSeries);
    }

    @RequestMapping("/saveVideoSeries")
    @GlobalInterceptor(checkLogin = true)
    public ResponseVO saveVideoSeries(Integer seriesId,
                                      @NotEmpty @Size (max = 100) String seriesName,
                                      @Size(max = 200) String seriesDescription,
                                      String videoIds){
        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
        UserVideoSeries userVideoSeries = new UserVideoSeries();
        userVideoSeries.setSeriesId(seriesId);
        userVideoSeries.setSeriesName(seriesName);
        userVideoSeries.setSeriesDescription(seriesDescription);
        userVideoSeries.setUserId(tokenUserInfoDto.getUserId());

        this.userVideoSeriesService.saveUserVideoSeries(userVideoSeries,videoIds);

        return getSuccessResponseVO(userVideoSeries);
    }

    @RequestMapping("/loadAllVideo")
    @GlobalInterceptor(checkLogin = true)
    public ResponseVO loadAllVideo(Integer seriesId){
        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
        VideoInfoQuery videoInfoQuery = new VideoInfoQuery();
        if (seriesId != null){
            UserVideoSeriesVideoQuery userVideoSeriesVideoQuery = new UserVideoSeriesVideoQuery();
            userVideoSeriesVideoQuery.setSeriesId(seriesId);
            userVideoSeriesVideoQuery.setUserId(tokenUserInfoDto.getUserId());
            List<UserVideoSeriesVideo> userVideoSeriesVideos = userVideoSeriesVideoService.findListByParam(userVideoSeriesVideoQuery);
            List<String> videoIdList = userVideoSeriesVideos.stream().map(item->item.getVideoId()).collect(Collectors.toList());
            videoInfoQuery.setExcludeVideoIdArray(videoIdList.toArray(new String[videoIdList.size()]));
        }
        videoInfoQuery.setUserId(tokenUserInfoDto.getUserId());
        List<VideoInfo> videoInfoList = videoInfoService.findListByParam(videoInfoQuery);
        return getSuccessResponseVO(videoInfoList);
    }

    @RequestMapping("/getVideoSeriesDetail")
    public ResponseVO getVideoSeriesDetail(@NotNull Integer seriesId){
        UserVideoSeries videoSeries = userVideoSeriesService.getUserVideoSeriesBySeriesId(seriesId);
        if (videoSeries == null){
            throw new BusinessException(ResponseCodeEnum.CODE_404);
        }
        UserVideoSeriesVideoQuery query = new UserVideoSeriesVideoQuery();
        query.setSeriesId(seriesId);
        query.setOrderBy("sort asc");
        query.setQueryVideoInfo(true);
        List<UserVideoSeriesVideo> seriesVideoList = userVideoSeriesVideoService.findListByParam(query);
        return getSuccessResponseVO(new UserVideoSeriesDetailVO(videoSeries,seriesVideoList));
    }

    @RequestMapping("/saveSeriesVideo")
    @GlobalInterceptor(checkLogin = true)
    public ResponseVO saveSeriesVideo(@NotNull Integer seriesId,
                                      @NotEmpty  String videoIds){
        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
        this.userVideoSeriesService.saveSeriesVideo(tokenUserInfoDto.getUserId(),seriesId,videoIds);
        return getSuccessResponseVO(null);
    }

    @RequestMapping("/delSeriesVideo")
    @GlobalInterceptor(checkLogin = true)
    public ResponseVO delSeriesVideo(@NotNull Integer seriesId,
                                     @NotEmpty  String videoId){
        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
        this.userVideoSeriesService.delSeriesVideo(tokenUserInfoDto.getUserId(),seriesId,videoId);
        return getSuccessResponseVO(null);
    }

    @RequestMapping("/delVideoSeries")
    @GlobalInterceptor(checkLogin = true)
    public ResponseVO delVideoSeries(@NotNull Integer seriesId){
        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
        this.userVideoSeriesService.delVideoSeries(tokenUserInfoDto.getUserId() ,seriesId);
        return getSuccessResponseVO(null);
    }

    @RequestMapping("/changeVideoSeriesSort")
    @GlobalInterceptor(checkLogin = true)
    public ResponseVO changeVideoSeriesSort(@NotNull String seriesIds){
        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
        this.userVideoSeriesService.changeVideoSeriesSort(tokenUserInfoDto.getUserId(), seriesIds);
        return getSuccessResponseVO(null);
    }

    @RequestMapping("/loadVideoSeriesWithVideo")
    public ResponseVO loadVideoSeriesWithVideo(@NotEmpty String userId){
        UserVideoSeriesQuery query=new UserVideoSeriesQuery();
        query.setUserId(userId);
        query.setOrderBy("sort asc");
        List<UserVideoSeries> videoSeries = userVideoSeriesService.findListWithVideoList(query);
        return getSuccessResponseVO(videoSeries);
    }

}
