package com.mylive.entity.enums;

public enum SearchOrderTypeEnum {
    VIDEO_PLAY(0,"playcount","视频播放数"),
    VIDEO_TIME(1,"createTime","视频时间"),
    VIDEO_DANMU(2,"danmucount","视频弹幕数"),
    VIDEO_CLOOECT(3,"collectCount","视频收藏数");


    private Integer type;
    private String field;
    private String desc;

    SearchOrderTypeEnum(Integer type, String field, String desc) {
        this.type = type;
        this.field = field;
        this.desc = desc;
    }
    public Integer getType() {
        return type;
    }
    public String getField() {
        return field;
    }
    public String getDesc() {
        return desc;
    }
    public static SearchOrderTypeEnum getByType(Integer type) {
        for (SearchOrderTypeEnum value : SearchOrderTypeEnum.values()) {
            if (value.getType().equals(type)) {
                return value;
            }
        }
        return null;
    }
}
