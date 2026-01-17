package com.mylive.admin.controller;

import com.mylive.annotation.RecordUserMessage;
import com.mylive.entity.dto.TokenUserInfoDto;
import com.mylive.entity.enums.MessageTypeEnum;
import com.mylive.entity.enums.VideoStatusEnum;
import com.mylive.entity.po.VideoInfoFilePost;
import com.mylive.entity.query.VideoInfoFilePostQuery;
import com.mylive.entity.query.VideoInfoPostQuery;
import com.mylive.entity.vo.PaginationResultVO;
import com.mylive.entity.vo.ResponseVO;
import com.mylive.service.VideoInfoFilePostService;
import com.mylive.service.VideoInfoFileService;
import com.mylive.service.VideoInfoPostService;
import com.mylive.service.VideoInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@RestController
@RequestMapping("/videoInfo")
@Validated
@Slf4j
public class VideoInfoController extends ABaseController {

    @Resource
    private VideoInfoPostService videoInfoPostService;

    @Resource
    private VideoInfoFilePostService videoInfoFilePostService;

    @Resource
    private VideoInfoFileService videoInfoFileService;

    @Resource
    private VideoInfoService videoInfoService;

    @RequestMapping("/loadVideoList")
    public ResponseVO loadVideoList(VideoInfoPostQuery  query) {
        query.setOrderBy("v.last_update_time desc");
        query.setQueryCountInfo(true);
        query.setQueryUserInfo(true);
        PaginationResultVO resultVO = videoInfoPostService.findListByPage(query);
        return getSuccessResponseVO(resultVO);
    }

    @RequestMapping("/auditVideo")
    @RecordUserMessage(type = MessageTypeEnum.SYS)
    public ResponseVO auditVideo(@NotEmpty String videoId, @NotNull Integer  status, String  reason) {
        videoInfoPostService.auditVideo(videoId, status,reason);
        return getSuccessResponseVO( null);
    }

    @RequestMapping("/recommendVideo")
    public ResponseVO recommendVideo(@NotEmpty String videoId) {
        videoInfoService.recommendVideo(videoId);
        return getSuccessResponseVO( null);
    }
    @RequestMapping("/deleteVideo")
    public ResponseVO deleteVideo(@NotEmpty String videoId) {
        videoInfoService.deleteVideo(videoId,null);
        return getSuccessResponseVO( null);
    }

    @RequestMapping("/loadVideoPList")
    public ResponseVO loadVideoPList(@NotEmpty String videoId) {
        VideoInfoFilePostQuery query = new VideoInfoFilePostQuery();
        query.setOrderBy("file_index asc");
        query.setVideoId(videoId);
        List<VideoInfoFilePost> videoInfoFileList = videoInfoFilePostService.findListByParam(query);
        return getSuccessResponseVO(videoInfoFileList);
    }


}
