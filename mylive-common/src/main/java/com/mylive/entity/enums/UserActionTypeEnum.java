package com.mylive.entity.enums;

public enum UserActionTypeEnum {

    COMMENT_LIKE(0,"like_count","评论喜欢点赞"),
    COMMENT_HATE(1,"hate_count","评论取消点赞"),
    VIDEO_LIKE(2,"like_count","视频喜欢点赞"),
    VIDEO_COLLECT(3,"collect_count","收藏"),
    VIDEO_COIN(4,"coin_count","投币"),
    VIDEO_COMMENT(5,"comment_count","评论"),
    VIDEO_DANMU(6,"danum_count","弹幕"),
    VIDEO_PLAY(7,"play_count","播放");

    private Integer type;
    private String field;
    private String desc;

    UserActionTypeEnum(Integer type,String field,String desc){
    	this.type = type;
    	this.field = field;
    	this.desc = desc;
    }


    public static UserActionTypeEnum getByType(Integer type){
    	for(UserActionTypeEnum e : UserActionTypeEnum.values()){
    		if(e.getType().equals(type)){
    			return e;
    		}
    	}
    	return null;
    }

    public String getDesc() {
		return desc;
	}


    public String getField() {
		return field;
	}

    public Integer getType() {
		return type;
	}
}
