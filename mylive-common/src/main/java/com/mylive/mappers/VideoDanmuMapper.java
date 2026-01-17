package com.mylive.mappers;

import org.apache.ibatis.annotations.Param;

/**
 * 视频弹幕 数据库操作接口
 */
public interface VideoDanmuMapper<T,P> extends BaseMapper<T,P> {

	/**
	 * 根据DammuId更新
	 */
	 Integer updateByDammuId(@Param("bean") T t,@Param("dammuId") Integer dammuId);


	/**
	 * 根据DammuId删除
	 */
	 Integer deleteByDammuId(@Param("dammuId") Integer dammuId);


	/**
	 * 根据DammuId获取对象
	 */
	 T selectByDammuId(@Param("dammuId") Integer dammuId);


}
