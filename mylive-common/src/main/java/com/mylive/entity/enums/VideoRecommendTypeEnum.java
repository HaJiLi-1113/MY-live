package com.mylive.entity.enums;

public enum VideoRecommendTypeEnum {
    NO_RECOMMEND(0,"不推荐"),
    RECOMMEND(1,"推荐");

    private Integer type;
    private String desc;

    VideoRecommendTypeEnum(Integer code, String desc) {
        this.type = code;
        this.desc = desc;
    }

    public Integer getType() {
        return type;
    }

    public String getDesc() {
        return desc;
    }
    public static String getDescByCode(Integer code){
        for (VideoRecommendTypeEnum value : VideoRecommendTypeEnum.values()) {
            if (value.getType().equals(code)){
                return value.getDesc();
            }
        }
        return null;
    }

}
