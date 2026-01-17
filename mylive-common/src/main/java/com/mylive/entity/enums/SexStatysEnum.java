package com.mylive.entity.enums;

public enum SexStatysEnum {

    MALE(1, "男"),

    FEMALE(0, "女"),

    UNKNOWN(2, "未知");

    private Integer type;
    private String desc;

    SexStatysEnum(Integer typr, String desc) {
        this.type = type;
        this.desc = desc;
    }

    public static SexStatysEnum getByType(Integer type) {
        for (SexStatysEnum item : SexStatysEnum.values()) {
            if (item.getType().equals(type)) {
                return item;
            }
        }
        return null;
    }

    public Integer getType() {
        return type;
    }
    public String getDesc() {
        return desc;
    }
}
