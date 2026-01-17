package com.mylive.entity.vo;

import com.mylive.entity.po.UserAction;
import com.mylive.entity.po.VideoComment;

import java.util.List;

public class VideoCommentResultVO {


    private PaginationResultVO<VideoComment> commentDate;



    private List<UserAction> userActionList;





    public PaginationResultVO<VideoComment> getCommentDate() {
        return commentDate;
    }

    public void setCommentDate(PaginationResultVO<VideoComment> commentDate) {
        this.commentDate = commentDate;
    }

    public List<UserAction> getUserActionList() {
        return userActionList;
    }

    public void setUserActionList(List<UserAction> userActionList) {
        this.userActionList = userActionList;
    }
}
