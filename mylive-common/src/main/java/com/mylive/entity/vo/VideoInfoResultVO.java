package com.mylive.entity.vo;

import com.mylive.entity.po.VideoInfo;

import java.util.List;

public class VideoInfoResultVO {

    private VideoInfo videoInfo;

    private List userActionList;

    public List getUserActionList() {
        return userActionList;
    }

    public void setUserActionList(List userActionList) {
        this.userActionList = userActionList;
    }

    // 无参构造函数（默认构造函数）
    public VideoInfoResultVO() {
    }

    // 有参构造函数
    public VideoInfoResultVO(VideoInfo videoInfo, List userActionList) {
        this.videoInfo = videoInfo;
        this.userActionList = userActionList;
    }


    public VideoInfo getVideoInfo() {
        return videoInfo;
    }

    public void setVideoInfo(VideoInfo videoInfo) {
        this.videoInfo = videoInfo;
    }
}
