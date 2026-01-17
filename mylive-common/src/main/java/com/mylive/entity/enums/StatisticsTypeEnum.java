package com.mylive.entity.enums;

public enum StatisticsTypeEnum {

    PLAY(0,"播放量"),
    FANS(1,"粉丝"),
    LIKE(2,"点赞"),
    COLLECTION(3,"收藏"),
    COIN(4,"投币"),
    COMMENT(5,"评论"),
    DANMU(6,"弹幕");
    private Integer type;
    private String desc;

    StatisticsTypeEnum(Integer type, String desc) {
        this.type = type;
        this.desc = desc;
    }
    public Integer getType() {
        return type;
    }
    public String getDesc() {
        return desc;
    }
    public static StatisticsTypeEnum getDescByType(Integer type) {
        for (StatisticsTypeEnum value : StatisticsTypeEnum.values()) {
            if (value.getType().equals(type)) {
                return value;
            }
        }
        return null;
    }

}
