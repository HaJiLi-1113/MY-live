package com.mylive.service;

import java.util.List;

import com.mylive.entity.query.VideoDanmuQuery;
import com.mylive.entity.po.VideoDanmu;
import com.mylive.entity.vo.PaginationResultVO;


/**
 * 视频弹幕 业务接口
 */
public interface VideoDanmuService {

	/**
	 * 根据条件查询列表
	 */
	List<VideoDanmu> findListByParam(VideoDanmuQuery param);

	/**
	 * 根据条件查询列表
	 */
	Integer findCountByParam(VideoDanmuQuery param);

	/**
	 * 分页查询
	 */
	PaginationResultVO<VideoDanmu> findListByPage(VideoDanmuQuery param);

	/**
	 * 新增
	 */
	Integer add(VideoDanmu bean);

	/**
	 * 批量新增
	 */
	Integer addBatch(List<VideoDanmu> listBean);

	/**
	 * 批量新增/修改
	 */
	Integer addOrUpdateBatch(List<VideoDanmu> listBean);

	/**
	 * 多条件更新
	 */
	Integer updateByParam(VideoDanmu bean,VideoDanmuQuery param);

	/**
	 * 多条件删除
	 */
	Integer deleteByParam(VideoDanmuQuery param);

	/**
	 * 根据DammuId查询对象
	 */
	VideoDanmu getVideoDanmuByDammuId(Integer dammuId);


	/**
	 * 根据DammuId修改
	 */
	Integer updateVideoDanmuByDammuId(VideoDanmu bean,Integer dammuId);


	/**
	 * 根据DammuId删除
	 */
	Integer deleteVideoDanmuByDammuId(Integer dammuId);

    void saveVideoDanmu(VideoDanmu videoDanmu);

    void deleteDanmu(String userId, Integer danmuId);
}