package com.mylive.web.controller;

import com.mylive.component.EsSearchComponent;
import com.mylive.component.RedisComponent;
import com.mylive.entity.constants.Constants;
import com.mylive.entity.dto.TokenUserInfoDto;
import com.mylive.entity.enums.*;
import com.mylive.entity.po.UserAction;
import com.mylive.entity.po.VideoInfo;
import com.mylive.entity.po.VideoInfoFile;
import com.mylive.entity.po.VideoInfoPost;
import com.mylive.entity.query.UserActionQuery;
import com.mylive.entity.query.VideoInfoFileQuery;
import com.mylive.entity.query.VideoInfoQuery;
import com.mylive.entity.vo.PaginationResultVO;
import com.mylive.entity.vo.ResponseVO;
import com.mylive.entity.vo.VideoInfoResultVO;
import com.mylive.exception.BusinessException;
import com.mylive.service.UserActionService;
import com.mylive.service.VideoInfoFileService;
import com.mylive.service.VideoInfoPostService;
import com.mylive.service.VideoInfoService;
import com.mylive.utils.CopyTools;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotEmpty;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/video")
@Validated
@Slf4j
public class VideoController extends ABaseController{

    @Resource
    private VideoInfoFileService videoInfoFileService;

    @Resource
    private VideoInfoPostService videoInfoPostService;

    @Resource
    private VideoInfoService videoInfoService;

    @Resource
    private UserActionService userActionService;
    @Resource
    private RedisComponent redisComponent;
    @Resource
    private EsSearchComponent esSearchComponent;


    @RequestMapping("/loadRecommendVideo")
    public ResponseVO loadRecommendVideo() {
        VideoInfoQuery videoInfoQuery = new VideoInfoQuery();
        videoInfoQuery.setQueryUserInfo( true);
        videoInfoQuery.setOrderBy("create_time desc");
        videoInfoQuery.setRecommendType(VideoRecommendTypeEnum.RECOMMEND.getType());
        List<VideoInfo> recommendVideo = videoInfoService.findListByParam(videoInfoQuery);
        return getSuccessResponseVO(recommendVideo);
    }

    @RequestMapping("/loadVideo")
    public ResponseVO loadVideo(Integer pCategoryId, Integer categoryId,Integer pageNo) {
        VideoInfoQuery videoInfoQuery = new VideoInfoQuery();
        videoInfoQuery.setpCategoryId(pCategoryId);
        videoInfoQuery.setCategoryId(categoryId);
        videoInfoQuery.setPageNo(pageNo);
        videoInfoQuery.setQueryUserInfo( true);
        videoInfoQuery.setOrderBy("create_time desc");
        videoInfoQuery.setRecommendType(VideoRecommendTypeEnum.NO_RECOMMEND.getType());
        PaginationResultVO<VideoInfo> Video = videoInfoService.findListByPage(videoInfoQuery);
        return getSuccessResponseVO(Video);
    }

    @RequestMapping("/getVideoInfo")
    public ResponseVO getVideoInfo(@NotEmpty String videoId) {
        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
        VideoInfo videoInfo = null;
        
        // 首先尝试从正式表获取已审核通过的视频
        videoInfo = videoInfoService.getVideoInfoByVideoId(videoId);
        
        // 如果正式表没有且用户已登录，检查是否是视频所有者
        if (videoInfo == null && tokenUserInfoDto != null) {
            VideoInfoPost videoInfoPost = videoInfoPostService.getVideoInfoPostByVideoId(videoId);
            // 如果是视频所有者，允许预览自己的未审核视频
            if (videoInfoPost != null && videoInfoPost.getUserId().equals(tokenUserInfoDto.getUserId())) {
                videoInfo = CopyTools.copy(videoInfoPost, VideoInfo.class);
            }
        }
        
        if (videoInfo == null){
            throw new BusinessException(ResponseCodeEnum.CODE_404);
        }
        
        List<UserAction> userActionList = new ArrayList<>();

        if (tokenUserInfoDto != null){
            UserActionQuery userActionQuery = new UserActionQuery();
            userActionQuery.setVideoId(videoId);
            userActionQuery.setUserId(tokenUserInfoDto.getUserId());
            userActionQuery.setActionTypesArray(new Integer[]{UserActionTypeEnum.VIDEO_LIKE.getType(),UserActionTypeEnum.VIDEO_COLLECT.getType(),UserActionTypeEnum.VIDEO_COIN.getType()});
            userActionList = userActionService.findListByParam(userActionQuery);
        }
        VideoInfoResultVO videoInfoResultVO = new VideoInfoResultVO(videoInfo,userActionList);
        return getSuccessResponseVO( videoInfoResultVO);
    }

    @RequestMapping("/loadVideoPList")
    public ResponseVO loadVideoPList(@NotEmpty String videoId) {
        VideoInfoFileQuery videoInfoFileQuery = new VideoInfoFileQuery();
        videoInfoFileQuery.setVideoId(videoId);
        videoInfoFileQuery.setOrderBy("file_index asc");
        List<VideoInfoFile> videoInfoFileList = videoInfoFileService.findListByParam(videoInfoFileQuery);
        return getSuccessResponseVO(videoInfoFileList);
    }

    //播放在线人数
    @RequestMapping("/reportVideoPlayOnline")
    public ResponseVO reportVideoPlayOnline(@NotEmpty String fileId, @NotEmpty String deviceId) {
        return getSuccessResponseVO(redisComponent.reportVideoPlayOnline(fileId,deviceId));
    }

    @RequestMapping("/search")
    public ResponseVO search(@NotEmpty String keyword,Integer orderType,Integer pageNo) {
        //记录搜索热词
        redisComponent.addKeyWordCount(keyword);

        PaginationResultVO resultVO = esSearchComponent.search(true,keyword,orderType,pageNo, PageSize.SIZE30.getSize());
        return getSuccessResponseVO(resultVO);
    }

    @RequestMapping("/getVideoRecommend")
    public ResponseVO getVideoRecommend(@NotEmpty String keyword, @NotEmpty String videoId ) {
        List<VideoInfo> videoInfoList = esSearchComponent.search(false, keyword, SearchOrderTypeEnum.VIDEO_PLAY.getType(),1,PageSize.SIZE10.getSize()).getList();
        videoInfoList=videoInfoList.stream().filter(item->!item.getVideoId().equals(videoId)).collect(Collectors.toList());
        return getSuccessResponseVO(videoInfoList);
    }

    @RequestMapping("/getSearchKeywordTop")
    public ResponseVO getSearchKeywordTop() {
        List<String> keywordList = redisComponent.getKeyWordTop(Constants.LENGTH_TEN);
        return getSuccessResponseVO(keywordList);
    }

    @RequestMapping("/loadHotVideoList")
    public ResponseVO loadHotVideoList(Integer pageNo) {
        VideoInfoQuery videoInfoQuery = new VideoInfoQuery();
        videoInfoQuery.setPageNo(pageNo);
        videoInfoQuery.setQueryUserInfo( true);
        videoInfoQuery.setOrderBy("play_count desc");
        videoInfoQuery.setLastPlayHour(Constants.Hour_24);
        PaginationResultVO<VideoInfo> paginationResultVO = videoInfoService.findListByPage(videoInfoQuery);
        return getSuccessResponseVO(paginationResultVO);
    }


}
