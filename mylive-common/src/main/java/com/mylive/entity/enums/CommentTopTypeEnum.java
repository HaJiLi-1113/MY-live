package com.mylive.entity.enums;

public enum CommentTopTypeEnum {

    NO_TOP(0,"未置顶"),
    TOP(1,"置顶");

    private Integer type;
    private String desc;

    CommentTopTypeEnum(Integer type,String desc){
    	this.type = type;
    	this.desc = desc;
    }

    public static CommentTopTypeEnum getByType(Integer type){
    	for(CommentTopTypeEnum e : CommentTopTypeEnum.values()){
    		if(e.getType().equals(type)){
    			return e;
    		}
    	}
    	return null;
    }
    public String getDesc() {
		return desc;
	}
    public Integer getType() {
		return type;
	}
}
