package com.mylive.service.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.annotation.Resource;

import com.mylive.entity.enums.ResponseCodeEnum;
import com.mylive.entity.po.UserVideoSeriesVideo;
import com.mylive.entity.po.VideoInfo;
import com.mylive.entity.query.UserVideoSeriesVideoQuery;
import com.mylive.entity.query.VideoInfoQuery;
import com.mylive.exception.BusinessException;
import com.mylive.mappers.UserVideoSeriesVideoMapper;
import com.mylive.mappers.VideoInfoMapper;
import org.springframework.stereotype.Service;

import com.mylive.entity.enums.PageSize;
import com.mylive.entity.query.UserVideoSeriesQuery;
import com.mylive.entity.po.UserVideoSeries;
import com.mylive.entity.vo.PaginationResultVO;
import com.mylive.entity.query.SimplePage;
import com.mylive.mappers.UserVideoSeriesMapper;
import com.mylive.service.UserVideoSeriesService;
import com.mylive.utils.StringTools;
import org.springframework.transaction.annotation.Transactional;


/**
 * 用户视频序列归档 业务接口实现
 */
@Service("userVideoSeriesService")
public class UserVideoSeriesServiceImpl implements UserVideoSeriesService {

	@Resource
	private UserVideoSeriesMapper<UserVideoSeries, UserVideoSeriesQuery> userVideoSeriesMapper;
	@Resource
	private VideoInfoMapper<VideoInfo,VideoInfoQuery> videoInfoMapper;
	@Resource
	private UserVideoSeriesVideoMapper<UserVideoSeriesVideo, UserVideoSeriesVideoQuery> userVideoSeriesVideoMapper;

	/**
	 * 根据条件查询列表
	 */
	@Override
	public List<UserVideoSeries> findListByParam(UserVideoSeriesQuery param) {
		return this.userVideoSeriesMapper.selectList(param);
	}

	/**
	 * 根据条件查询列表
	 */
	@Override
	public Integer findCountByParam(UserVideoSeriesQuery param) {
		return this.userVideoSeriesMapper.selectCount(param);
	}

	/**
	 * 分页查询方法
	 */
	@Override
	public PaginationResultVO<UserVideoSeries> findListByPage(UserVideoSeriesQuery param) {
		int count = this.findCountByParam(param);
		int pageSize = param.getPageSize() == null ? PageSize.SIZE15.getSize() : param.getPageSize();

		SimplePage page = new SimplePage(param.getPageNo(), count, pageSize);
		param.setSimplePage(page);
		List<UserVideoSeries> list = this.findListByParam(param);
		PaginationResultVO<UserVideoSeries> result = new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	 */
	@Override
	public Integer add(UserVideoSeries bean) {
		return this.userVideoSeriesMapper.insert(bean);
	}

	/**
	 * 批量新增
	 */
	@Override
	public Integer addBatch(List<UserVideoSeries> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.userVideoSeriesMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或者修改
	 */
	@Override
	public Integer addOrUpdateBatch(List<UserVideoSeries> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.userVideoSeriesMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 多条件更新
	 */
	@Override
	public Integer updateByParam(UserVideoSeries bean, UserVideoSeriesQuery param) {
		StringTools.checkParam(param);
		return this.userVideoSeriesMapper.updateByParam(bean, param);
	}

	/**
	 * 多条件删除
	 */
	@Override
	public Integer deleteByParam(UserVideoSeriesQuery param) {
		StringTools.checkParam(param);
		return this.userVideoSeriesMapper.deleteByParam(param);
	}

	/**
	 * 根据SeriesId获取对象
	 */
	@Override
	public UserVideoSeries getUserVideoSeriesBySeriesId(Integer seriesId) {
		return this.userVideoSeriesMapper.selectBySeriesId(seriesId);
	}

	/**
	 * 根据SeriesId修改
	 */
	@Override
	public Integer updateUserVideoSeriesBySeriesId(UserVideoSeries bean, Integer seriesId) {
		return this.userVideoSeriesMapper.updateBySeriesId(bean, seriesId);
	}

	/**
	 * 根据SeriesId删除
	 */
	@Override
	public Integer deleteUserVideoSeriesBySeriesId(Integer seriesId) {
		return this.userVideoSeriesMapper.deleteBySeriesId(seriesId);
	}

    @Override
    public List<UserVideoSeries> getUserAllSeries(String userId) {
        return userVideoSeriesMapper.selectUserAllSeries(userId);
    }

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void saveUserVideoSeries(UserVideoSeries bean, String videoIds) {
		if (bean.getSeriesId()==null&&StringTools.isEmpty(videoIds)){
			throw new BusinessException(ResponseCodeEnum.CODE_600);
		}
		if (bean.getSeriesId()==null){
			checkVideoIds(bean.getUserId(),videoIds);

			bean.setUpdateTime(new Date());
			bean.setSort(this.userVideoSeriesMapper.selectMaxSort(bean.getUserId())+1);
			this.userVideoSeriesMapper.insert(bean);
			this.saveSeriesVideo(bean.getUserId(),bean.getSeriesId(),videoIds);
		}else {
			UserVideoSeriesQuery query=new UserVideoSeriesQuery();
			query.setUserId(bean.getUserId());
			query.setSeriesId(bean.getSeriesId());

			this.userVideoSeriesMapper.updateByParam(bean,query);
		}
	}

	@Override
	public void saveSeriesVideo(String userId, Integer seriesId, String videoIds) {
		UserVideoSeries userVideoSeries=getUserVideoSeriesBySeriesId(seriesId);
		if (userVideoSeries==null||userVideoSeries.equals(userId)){
			throw new BusinessException(ResponseCodeEnum.CODE_600);
		}
		checkVideoIds(userId,videoIds);

		String[] videoIdArray=videoIds.split(",");
		Integer sort= userVideoSeriesVideoMapper.selectMaxSort(seriesId);

		List<UserVideoSeriesVideo> list=new ArrayList<>();
		for(String videoId:videoIdArray){
			UserVideoSeriesVideo userVideoSeriesVideo=new UserVideoSeriesVideo();
			userVideoSeriesVideo.setSeriesId(seriesId);
			userVideoSeriesVideo.setVideoId(videoId);
			userVideoSeriesVideo.setSort(++sort);
			userVideoSeriesVideo.setUserId(userId);
			list.add(userVideoSeriesVideo);
		}
		userVideoSeriesVideoMapper.insertOrUpdateBatch( list);

	}

    @Override
    public void delSeriesVideo(String userId, Integer seriesId, String videoId) {
        UserVideoSeriesVideoQuery query=new UserVideoSeriesVideoQuery();
		query.setUserId(userId);
		query.setSeriesId(seriesId);
		query.setVideoId(videoId);
		userVideoSeriesVideoMapper.deleteByParam(query);
    }

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void delVideoSeries(String userId, Integer seriesId) {
		UserVideoSeriesQuery query=new UserVideoSeriesQuery();
		query.setUserId(userId);
		query.setSeriesId(seriesId);
		Integer count=this.userVideoSeriesMapper.deleteByParam( query);
		if (count==0){
			throw new BusinessException(ResponseCodeEnum.CODE_600);
		}
		UserVideoSeriesVideoQuery query1=new UserVideoSeriesVideoQuery();
		query1.setUserId(userId);
		query1.setSeriesId(seriesId);
		userVideoSeriesVideoMapper.deleteByParam(query1);
	}

	@Override
	public void changeVideoSeriesSort(String userId, String seriesIds) {
		String[] seriesIdArray=seriesIds.split(",");
		List<UserVideoSeries> list=new ArrayList<>();
		Integer sort=0;
		for(String seriesId:seriesIdArray){
			UserVideoSeries userVideoSeries=new UserVideoSeries();
			userVideoSeries.setSeriesId(Integer.parseInt(seriesId));
			userVideoSeries.setUserId(userId);
			userVideoSeries.setSort(++sort);
			list.add(userVideoSeries);
		}
		userVideoSeriesMapper.changeSort(list);
	}

	@Override
	public List<UserVideoSeries> findListWithVideoList(UserVideoSeriesQuery query) {
		return userVideoSeriesMapper.selectListWithVideo(query);
	}

	private void checkVideoIds(String userId ,String videoIds) {
		String[] videoArray=videoIds.split(",");
		VideoInfoQuery query=new VideoInfoQuery();
		query.setVideoIdArray(videoArray);
		query.setUserId(userId);
		Integer count=videoInfoMapper.selectCount(query);
		if (count!=videoArray.length){
			throw new BusinessException(ResponseCodeEnum.CODE_600);
		}
	}




}