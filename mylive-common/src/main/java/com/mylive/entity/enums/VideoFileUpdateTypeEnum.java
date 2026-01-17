package com.mylive.entity.enums;

public enum VideoFileUpdateTypeEnum {
    NO_UPADATE(0,"无更新"),
    UPDATE_FILE(1,"更新文件");
    private Integer status;
    private String desc;

    VideoFileUpdateTypeEnum(Integer status,String desc){
        this.status = status;
        this.desc = desc;
    }

    public Integer getStatus(){
        return status;
    }
    public String getDesc(){
        return desc;
    }
}
