package com.mylive.entity.enums;

public enum VideoFileTransferResultEnum {
    WAITING(0, "等待中"),
    SUCCESS(1, "成功"),
    FAIL(2, "失败");
    private Integer status;
    private String desc;

    VideoFileTransferResultEnum(Integer status, String desc) {
        this.status = status;
        this.desc = desc;
    }
    public Integer getStatus() {
        return status;
    }
    public String getDesc() {
        return desc;
    }
}
