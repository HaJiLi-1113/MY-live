package com.mylive.service;

import java.util.List;

import com.mylive.entity.dto.TokenUserInfoDto;
import com.mylive.entity.dto.UserCountInfoDto;
import com.mylive.entity.query.SerInfoQuery;
import com.mylive.entity.po.SerInfo;
import com.mylive.entity.vo.PaginationResultVO;


/**
 * 用户信息 业务接口
 */
public interface SerInfoService {

	/**
	 * 根据条件查询列表
	 */
	List<SerInfo> findListByParam(SerInfoQuery param);

	/**
	 * 根据条件查询列表
	 */
	Integer findCountByParam(SerInfoQuery param);

	/**
	 * 分页查询
	 */
	PaginationResultVO<SerInfo> findListByPage(SerInfoQuery param);

	/**
	 * 新增
	 */
	Integer add(SerInfo bean);

	/**
	 * 批量新增
	 */
	Integer addBatch(List<SerInfo> listBean);

	/**
	 * 批量新增/修改
	 */
	Integer addOrUpdateBatch(List<SerInfo> listBean);

	/**
	 * 多条件更新
	 */
	Integer updateByParam(SerInfo bean,SerInfoQuery param);

	/**
	 * 多条件删除
	 */
	Integer deleteByParam(SerInfoQuery param);

	/**
	 * 根据UserId查询对象
	 */
	SerInfo getSerInfoByUserId(String userId);


	/**
	 * 根据UserId修改
	 */
	Integer updateSerInfoByUserId(SerInfo bean,String userId);


	/**
	 * 根据UserId删除
	 */
	Integer deleteSerInfoByUserId(String userId);


	/**
	 * 根据Email查询对象
	 */
	SerInfo getSerInfoByEmail(String email);


	/**
	 * 根据Email修改
	 */
	Integer updateSerInfoByEmail(SerInfo bean,String email);


	/**
	 * 根据Email删除
	 */
	Integer deleteSerInfoByEmail(String email);


	/**
	 * 根据NickName查询对象
	 */
	SerInfo getSerInfoByNickName(String nickName);


	/**
	 * 根据NickName修改
	 */
	Integer updateSerInfoByNickName(SerInfo bean,String nickName);


	/**
	 * 根据NickName删除
	 */
	Integer deleteSerInfoByNickName(String nickName);

	/**
	 * 注册
	 */
    void register(String email, String nickName, String registerPassword);

	TokenUserInfoDto login(String email, String password, String ip);

	SerInfo getUserDetailInfo(String currentUserId, String userId);

	void updateUserInfo(SerInfo serInfo, TokenUserInfoDto tokenUserInfoDto);

    UserCountInfoDto getUserCountInfo(String userId);

	void changeStatus(String userId, Integer status);
}