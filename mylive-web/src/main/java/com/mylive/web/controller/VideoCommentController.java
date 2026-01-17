package com.mylive.web.controller;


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
import com.mylive.entity.vo.PaginationResultVO;
import com.mylive.entity.vo.ResponseVO;
import com.mylive.entity.vo.VideoCommentResultVO;
import com.mylive.service.UserActionService;
import com.mylive.service.VideoCommentService;
import com.mylive.service.VideoInfoService;
import com.mylive.web.annotation.GlobalInterceptor;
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
@RequestMapping("/comment")
@Validated
@Slf4j
public class VideoCommentController extends ABaseController{

    @Resource
    private VideoCommentService videoCommentService;
    @Resource
    private UserActionService userActionService;
    @Resource
    private VideoInfoService videoInfoService;


    @RequestMapping("/postComment")
    @GlobalInterceptor(checkLogin = true)
    @RecordUserMessage(type = MessageTypeEnum.COMMENT)
    public ResponseVO<VideoComment> postComment(@NotEmpty String videoId,
                                  @NotEmpty @Size (max = 500) String content,
                                  Integer replyCommentId,
                                  @Size (max = 50) String imgPath) {
        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
        VideoComment videoComment = new VideoComment();
        videoComment.setUserId(tokenUserInfoDto.getUserId());
        videoComment.setAvatar(tokenUserInfoDto.getAvatar());
        videoComment.setNickName(tokenUserInfoDto.getNickName());
        videoComment.setVideoId(videoId);
        videoComment.setContent(content);
        videoComment.setImgPath(imgPath);

        videoCommentService.postComment(videoComment, replyCommentId);
        return getSuccessResponseVO(videoComment);
    }

    @RequestMapping("/loadComment")
    public ResponseVO<VideoCommentResultVO> loadComment(@NotEmpty String videoId,
                                  Integer pageNo,
                                  Integer orderType) {

        VideoInfo videoInfo = videoInfoService.getVideoInfoByVideoId(videoId);
        if (videoInfo.getInteraction()!=null&&videoInfo.getInteraction().contains(Constants.ZERO.toString())){
            return getSuccessResponseVO(new ArrayList<>());
        }
        VideoCommentQuery videoCommentQuery = new VideoCommentQuery();
        videoCommentQuery.setVideoId(videoId);
        videoCommentQuery.setLoadChildren(true);
        videoCommentQuery.setPageNo(pageNo);
        videoCommentQuery.setPageSize(PageSize.SIZE15.getSize());
        videoCommentQuery.setpCommentId(0);
        String orderBy = orderType==null||orderType==0?"like_count desc,comment_id desc" : "comment_id desc";
        videoCommentQuery.setOrderBy(orderBy);

        PaginationResultVO<VideoComment> commentDate = videoCommentService.findListByPage(videoCommentQuery);

        if (pageNo==null){
            List<VideoComment> topComment = topComment(videoId);
            if (!topComment.isEmpty()){
                List<VideoComment> topCommentList =
                        commentDate.getList().stream().filter(item->!item.getCommentId().equals(topComment.get(0).getCommentId())).collect(Collectors.toList());
                topCommentList.addAll(0,topComment);
                commentDate.setList(topCommentList);
            }
        }

        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
        List<UserAction> userActionList =new  ArrayList<>();
        if (tokenUserInfoDto != null){
            UserActionQuery userActionQuery = new UserActionQuery();
            userActionQuery.setVideoId(videoId);
            userActionQuery.setUserId(tokenUserInfoDto.getUserId());
            userActionQuery.setActionTypesArray(new Integer[]{UserActionTypeEnum.COMMENT_LIKE.getType(),UserActionTypeEnum.COMMENT_HATE.getType()});
            userActionList = userActionService.findListByParam(userActionQuery);
        }
        VideoCommentResultVO videoCommentResultVO = new VideoCommentResultVO();
        videoCommentResultVO.setCommentDate(commentDate);
        videoCommentResultVO.setUserActionList(userActionList);
        return getSuccessResponseVO( videoCommentResultVO);
    }

    private List<VideoComment> topComment(String videoId){
        VideoCommentQuery commentQuery = new VideoCommentQuery();
        commentQuery.setVideoId(videoId);
        commentQuery.setTopType(CommentTopTypeEnum.TOP.getType());
        commentQuery.setLoadChildren(true);
        List<VideoComment> commentList = videoCommentService.findListByParam(commentQuery);
        return commentList;
    }



    @RequestMapping("/topComment")
    @GlobalInterceptor(checkLogin = true)
    public ResponseVO<VideoComment> topComment(@NotNull Integer commentId){
        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
        videoCommentService.topComment(commentId,tokenUserInfoDto.getUserId());
    return getSuccessResponseVO(null);
    }
    @RequestMapping("/cancelTopComment")
    @GlobalInterceptor(checkLogin = true)
    public ResponseVO<VideoComment> cancelTopComment(@NotNull Integer commentId){
    TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
    videoCommentService.cancelTopComment(commentId,tokenUserInfoDto.getUserId());
    return getSuccessResponseVO(null);
    }

    @RequestMapping("/userDelComment")
    @GlobalInterceptor(checkLogin = true)
    public ResponseVO<VideoComment> userDelComment(@NotNull Integer commentId){
    TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
    videoCommentService.DelComment(commentId,tokenUserInfoDto.getUserId());
        return getSuccessResponseVO(null);
    }

}
