package com.mylive.web.controller;

import com.mylive.entity.dto.TokenUserInfoDto;
import com.mylive.entity.enums.ResponseCodeEnum;
import com.mylive.entity.enums.VideoStatusEnum;
import com.mylive.entity.po.VideoInfoFilePost;
import com.mylive.entity.po.VideoInfoPost;
import com.mylive.entity.query.VideoInfoFilePostQuery;
import com.mylive.entity.query.VideoInfoPostQuery;
import com.mylive.entity.vo.PaginationResultVO;
import com.mylive.entity.vo.ResponseVO;
import com.mylive.entity.vo.VideoPostEditInfoVO;
import com.mylive.entity.vo.VideoStatusCountInfoVO;
import com.mylive.exception.BusinessException;
import com.mylive.service.VideoInfoFilePostService;
import com.mylive.service.VideoInfoFileService;
import com.mylive.service.VideoInfoPostService;
import com.mylive.service.VideoInfoService;
import com.mylive.utils.JsonUtils;
import com.mylive.web.annotation.GlobalInterceptor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;

@RestController
@RequestMapping("/ucenter")
@Validated
@Slf4j
public class UcenterVideoPostController extends ABaseController{

    @Resource
    private VideoInfoFileService videoInfoFileService;

    @Resource
    private VideoInfoPostService videoInfoPostService;

    @Resource
    private VideoInfoFilePostService videoInfoFilePostService;
    @Resource
    private VideoInfoService videoInfoService;

    @RequestMapping("/postVideo")
    @GlobalInterceptor(checkLogin = true)
    public ResponseVO postVideo(String videoId,
                                @NotEmpty String videoCover,
                                @NotEmpty @Size (max = 100) String videoName,
                                @NotNull Integer pCategoryId,
                                Integer categoryId,
                                @NotNull Integer postType,
                                @NotEmpty @Size (max = 300) String tags,
                                @Size (max = 1000) String introduction,
                                @Size (max = 3) String interaction,
                                @NotEmpty String uploadFileList) {
        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
        List<VideoInfoFilePost> videoInfoFileList = JsonUtils.convertJsonArray2List(uploadFileList, VideoInfoFilePost.class);
        VideoInfoPost videoInfoPost = new VideoInfoPost();
        videoInfoPost.setVideoId(videoId);
        videoInfoPost.setVideoName(videoName);
        videoInfoPost.setVideoCover(videoCover);
        videoInfoPost.setpCategoryId(pCategoryId);
        videoInfoPost.setCategoryId(categoryId);
        videoInfoPost.setPostType(postType);
        videoInfoPost.setTags(tags);
        videoInfoPost.setIntroduction(introduction);
        videoInfoPost.setInteraction(interaction);
        videoInfoPost.setUserId(tokenUserInfoDto.getUserId());

        videoInfoPostService.saveVideoInfo(videoInfoPost, videoInfoFileList);
        return getSuccessResponseVO(null);
    }

    @RequestMapping("/loadVideoList")
    @GlobalInterceptor(checkLogin = true)
    public ResponseVO loadVideoList(Integer status,Integer pageNo,String videoNameFuzzy) {
        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
        VideoInfoPostQuery query = new VideoInfoPostQuery();
        query.setUserId(tokenUserInfoDto.getUserId());
        query.setPageNo(pageNo);
        query.setOrderBy("v.create_time desc");
        if (status != null){
            if (status == -1){
                query.setGetExcludeStatusArray(new Integer[]{VideoStatusEnum.STATUS3.getStatus(),VideoStatusEnum.STATUS4.getStatus()});
            }else {
                query.setStatus(status);
            }
        }
        query.setVideoNameFuzzy(videoNameFuzzy);
        query.setQueryCountInfo(true);
        PaginationResultVO resultVO = videoInfoPostService.findListByPage(query);
        return getSuccessResponseVO(resultVO);
    }

    @RequestMapping("/getVideoCountInfo")
    @GlobalInterceptor(checkLogin = true)
    public ResponseVO loadVideoList() {
        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
        VideoInfoPostQuery query = new VideoInfoPostQuery();
        query.setUserId(tokenUserInfoDto.getUserId());
        query.setStatus(VideoStatusEnum.STATUS3.getStatus());
        Integer auditPassCount = videoInfoPostService.findCountByParam(query);
        query.setStatus(VideoStatusEnum.STATUS4.getStatus());
        Integer auditFailCount = videoInfoPostService.findCountByParam(query);
        query.setStatus(null);
        query.setGetExcludeStatusArray(new Integer[]{VideoStatusEnum.STATUS3.getStatus(),VideoStatusEnum.STATUS4.getStatus()});
        Integer inProgress = videoInfoPostService.findCountByParam(query);
        VideoStatusCountInfoVO videoStatusCountInfoVO = new VideoStatusCountInfoVO();
        videoStatusCountInfoVO.setAuditPassCount(auditPassCount);
        videoStatusCountInfoVO.setAuditFailCount(auditFailCount);
        videoStatusCountInfoVO.setInProgress(inProgress);

        return getSuccessResponseVO(videoStatusCountInfoVO);
    }

    @RequestMapping("/getVideoByVideoId")
    @GlobalInterceptor(checkLogin = true)
    public ResponseVO getVideoByVideoId(@NotEmpty String videoId) {
    TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
    VideoInfoPost videoInfoPost = videoInfoPostService.getVideoInfoPostByVideoId(videoId);
    if (videoInfoPost == null|| !videoInfoPost.getUserId().equals(tokenUserInfoDto.getUserId())){
        throw new BusinessException(ResponseCodeEnum.CODE_404);
    }

    VideoInfoFilePostQuery query = new VideoInfoFilePostQuery();
    query.setVideoId(videoId);
    query.setOrderBy("file_index asc");
    List<VideoInfoFilePost> videoInfoFilePostList = videoInfoFilePostService.findListByParam(query);
        VideoPostEditInfoVO videoPostEditInfoVO = new VideoPostEditInfoVO();
        videoPostEditInfoVO.setVideoInfo(videoInfoPost);
        videoPostEditInfoVO.setVideoInfoFileList(videoInfoFilePostList);
    return getSuccessResponseVO(videoPostEditInfoVO);
    }

    @RequestMapping("/saveVideoInteraction")
    @GlobalInterceptor(checkLogin = true)
    public ResponseVO saveVideoInteraction(@NotEmpty String videoId, @NotEmpty String interaction) {
        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
        videoInfoService.changeInteraction(videoId,tokenUserInfoDto.getUserId(),interaction);
        return getSuccessResponseVO(null);
    }

    @RequestMapping("/deleteVideo")
    @GlobalInterceptor(checkLogin = true)
    public ResponseVO deleteVideo(@NotEmpty String videoId) {
        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
        videoInfoService.deleteVideo(videoId,tokenUserInfoDto.getUserId());
        return getSuccessResponseVO(null);
    }


}
