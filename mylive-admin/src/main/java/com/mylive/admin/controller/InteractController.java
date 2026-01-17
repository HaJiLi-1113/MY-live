package com.mylive.admin.controller;


import com.mylive.annotation.RecordUserMessage;
import com.mylive.entity.constants.Constants;
import com.mylive.entity.dto.TokenUserInfoDto;
import com.mylive.entity.enums.CommentTopTypeEnum;
import com.mylive.entity.enums.MessageTypeEnum;
import com.mylive.entity.enums.PageSize;
import com.mylive.entity.enums.UserActionTypeEnum;
import com.mylive.entity.po.UserAction;
import com.mylive.entity.po.VideoComment;
import com.mylive.entity.po.VideoInfo;
import com.mylive.entity.query.UserActionQuery;
import com.mylive.entity.query.VideoCommentQuery;
import com.mylive.entity.query.VideoDanmuQuery;
import com.mylive.entity.vo.PaginationResultVO;
import com.mylive.entity.vo.ResponseVO;
import com.mylive.entity.vo.VideoCommentResultVO;
import com.mylive.service.UserActionService;
import com.mylive.service.VideoCommentService;
import com.mylive.service.VideoDanmuService;
import com.mylive.service.VideoInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/interact")
@Validated
@Slf4j
public class InteractController extends ABaseController {

    @Resource
    private VideoCommentService videoCommentService;
    @Resource
    private VideoDanmuService videoDanmuService;


    @RequestMapping("/loadComment")
    public ResponseVO loadComment(Integer pageNo,String videoNameFuzzy) {
        VideoCommentQuery videoCommentQuery = new VideoCommentQuery();
        videoCommentQuery.setPageNo(pageNo);
        videoCommentQuery.setOrderBy("comment_id desc");
        videoCommentQuery.setQueryVideoInfo( true);
        videoCommentQuery.setVideoNameFuzzy(videoNameFuzzy);
        PaginationResultVO paginationResultVO = videoCommentService.findListByPage(videoCommentQuery);
        return getSuccessResponseVO(paginationResultVO);
    }
    @RequestMapping("/delComment")
    public ResponseVO delComment(@NotNull Integer commentId) {
        videoCommentService.DelComment(commentId,null);
        return getSuccessResponseVO(null);
    }
    @RequestMapping("/loadDanmu")
    public ResponseVO loadDanmu(Integer pageNo,String videoNameFuzzy) {
        VideoDanmuQuery videoDanmuQuery = new VideoDanmuQuery();
        videoDanmuQuery.setPageNo(pageNo);
        videoDanmuQuery.setOrderBy("dammu_id desc");
        videoDanmuQuery.setQueryVideoInfo( true);
        videoDanmuQuery.setVideoNameFuzzy(videoNameFuzzy);
        PaginationResultVO paginationResultVO = videoDanmuService.findListByPage(videoDanmuQuery);
        return getSuccessResponseVO(paginationResultVO);
    }

    @RequestMapping("/delDanmu")
    public ResponseVO delDanmu(@NotNull Integer danmuId) {
        videoDanmuService.deleteDanmu(null,danmuId);
        return getSuccessResponseVO(null);
    }
}
