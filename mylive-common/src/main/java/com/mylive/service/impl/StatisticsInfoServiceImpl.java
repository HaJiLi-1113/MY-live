package com.mylive.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.annotation.Resource;

import com.mylive.component.RedisComponent;
import com.mylive.entity.constants.Constants;
import com.mylive.entity.enums.StatisticsTypeEnum;
import com.mylive.entity.enums.UserActionTypeEnum;
import com.mylive.entity.po.VideoInfo;
import com.mylive.entity.query.SerInfoQuery;
import com.mylive.entity.query.VideoInfoQuery;
import com.mylive.mappers.SerInfoMapper;
import com.mylive.mappers.UserFocusMapper;
import com.mylive.mappers.VideoInfoMapper;
import com.mylive.utils.DateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mylive.entity.enums.PageSize;
import com.mylive.entity.query.StatisticsInfoQuery;
import com.mylive.entity.po.StatisticsInfo;
import com.mylive.entity.vo.PaginationResultVO;
import com.mylive.entity.query.SimplePage;
import com.mylive.mappers.StatisticsInfoMapper;
import com.mylive.service.StatisticsInfoService;
import com.mylive.utils.StringTools;


/**
 * 数据统计 业务接口实现
 */
@Service("statisticsInfoService")
public class StatisticsInfoServiceImpl implements StatisticsInfoService {

	@Resource
	private StatisticsInfoMapper<StatisticsInfo, StatisticsInfoQuery> statisticsInfoMapper;
	@Resource
	private RedisComponent redisComponent;
    @Resource
    private VideoInfoMapper videoInfoMapper;
	@Resource
	private UserFocusMapper userFocusMapper;
	@Resource
	private SerInfoMapper serInfoMapper;

	/**
	 * 根据条件查询列表
	 */
	@Override
	public List<StatisticsInfo> findListByParam(StatisticsInfoQuery param) {
		return this.statisticsInfoMapper.selectList(param);
	}

	/**
	 * 根据条件查询列表
	 */
	@Override
	public Integer findCountByParam(StatisticsInfoQuery param) {
		return this.statisticsInfoMapper.selectCount(param);
	}

	/**
	 * 分页查询方法
	 */
	@Override
	public PaginationResultVO<StatisticsInfo> findListByPage(StatisticsInfoQuery param) {
		int count = this.findCountByParam(param);
		int pageSize = param.getPageSize() == null ? PageSize.SIZE15.getSize() : param.getPageSize();

		SimplePage page = new SimplePage(param.getPageNo(), count, pageSize);
		param.setSimplePage(page);
		List<StatisticsInfo> list = this.findListByParam(param);
		PaginationResultVO<StatisticsInfo> result = new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	 */
	@Override
	public Integer add(StatisticsInfo bean) {
		return this.statisticsInfoMapper.insert(bean);
	}

	/**
	 * 批量新增
	 */
	@Override
	public Integer addBatch(List<StatisticsInfo> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.statisticsInfoMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或者修改
	 */
	@Override
	public Integer addOrUpdateBatch(List<StatisticsInfo> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.statisticsInfoMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 多条件更新
	 */
	@Override
	public Integer updateByParam(StatisticsInfo bean, StatisticsInfoQuery param) {
		StringTools.checkParam(param);
		return this.statisticsInfoMapper.updateByParam(bean, param);
	}

	/**
	 * 多条件删除
	 */
	@Override
	public Integer deleteByParam(StatisticsInfoQuery param) {
		StringTools.checkParam(param);
		return this.statisticsInfoMapper.deleteByParam(param);
	}

	/**
	 * 根据StatisticsDateAndUserIdAndDataType获取对象
	 */
	@Override
	public StatisticsInfo getStatisticsInfoByStatisticsDateAndUserIdAndDataType(String statisticsDate, String userId, Integer dataType) {
		return this.statisticsInfoMapper.selectByStatisticsDateAndUserIdAndDataType(statisticsDate, userId, dataType);
	}

	/**
	 * 根据StatisticsDateAndUserIdAndDataType修改
	 */
	@Override
	public Integer updateStatisticsInfoByStatisticsDateAndUserIdAndDataType(StatisticsInfo bean, String statisticsDate, String userId, Integer dataType) {
		return this.statisticsInfoMapper.updateByStatisticsDateAndUserIdAndDataType(bean, statisticsDate, userId, dataType);
	}

	/**
	 * 根据StatisticsDateAndUserIdAndDataType删除
	 */
	@Override
	public Integer deleteStatisticsInfoByStatisticsDateAndUserIdAndDataType(String statisticsDate, String userId, Integer dataType) {
		return this.statisticsInfoMapper.deleteByStatisticsDateAndUserIdAndDataType(statisticsDate, userId, dataType);
	}

    @Override
    public void statisticsData() {
		List<StatisticsInfo> list = new ArrayList<>();
		final String statisticsDate = DateUtil.getBeforeDayDate(0);

		//统计播放量
		Map<String,Integer> videoPlayCountMap = redisComponent.getVideoPlayCount(statisticsDate);
		List<String> playVideoKeys = new ArrayList<>(videoPlayCountMap.keySet());
		playVideoKeys = playVideoKeys.stream().map(item->item.substring(item.lastIndexOf(":")+1)).collect(Collectors.toList());
		VideoInfoQuery videoInfoQuery = new VideoInfoQuery();
		videoInfoQuery.setVideoIdArray(playVideoKeys.toArray(new String[playVideoKeys.size()]));
		List<VideoInfo> videoInfoList = videoInfoMapper.selectList(videoInfoQuery);
		Map<String,Integer> videoCountMap = videoInfoList.stream().collect(Collectors.groupingBy(VideoInfo::getUserId,Collectors.summingInt(item->
				videoPlayCountMap.get(Constants.REDIS_KEY_VIDEO_PLAY_COUNT+statisticsDate+":"+item.getVideoId()))));
		videoCountMap.forEach((k,v)->{
			StatisticsInfo statisticsInfo = new StatisticsInfo();
			statisticsInfo.setStatisticsDate(statisticsDate);
			statisticsInfo.setUserId(k);
			statisticsInfo.setDataType(StatisticsTypeEnum.PLAY.getType());
			statisticsInfo.setStatisticsCount(v);
			list.add(statisticsInfo);
		});

		//统计粉丝量
		List<StatisticsInfo> fansDataList= this.statisticsInfoMapper.selectStatisticsFans(statisticsDate);
		for (StatisticsInfo statisticsInfo : fansDataList){
			statisticsInfo.setStatisticsDate(statisticsDate);
			statisticsInfo.setDataType(StatisticsTypeEnum.FANS.getType());
		}
		list.addAll(fansDataList);

		//统计评论
		List<StatisticsInfo> commentDataList= this.statisticsInfoMapper.selectStatisticsComment(statisticsDate);
		for (StatisticsInfo statisticsInfo : commentDataList){
			statisticsInfo.setStatisticsDate(statisticsDate);
			statisticsInfo.setDataType(StatisticsTypeEnum.COMMENT.getType());
		}
		list.addAll(commentDataList);

		//弹幕,点赞,收藏,投币
		List<StatisticsInfo> statisticsOthers= this.statisticsInfoMapper.selectStatisticsInfo(statisticsDate,new Integer[]{
				UserActionTypeEnum.VIDEO_LIKE.getType(),UserActionTypeEnum.VIDEO_COIN.getType(),
				UserActionTypeEnum.VIDEO_COLLECT.getType()
		});

		for(StatisticsInfo statisticsInfo:statisticsOthers){
			statisticsInfo.setStatisticsDate(statisticsDate);
			if (UserActionTypeEnum.VIDEO_LIKE.getType().equals(statisticsInfo.getDataType())){
				statisticsInfo.setDataType(StatisticsTypeEnum.LIKE.getType());
			} else if (UserActionTypeEnum.VIDEO_COLLECT.getType().equals(statisticsInfo.getDataType())) {
				statisticsInfo.setDataType(StatisticsTypeEnum.COLLECTION.getType());
			} else if (UserActionTypeEnum.VIDEO_COIN.getType().equals(statisticsInfo.getDataType())) {
				statisticsInfo.setDataType(StatisticsTypeEnum.COIN.getType());
			}
		}

		list.addAll(statisticsOthers);

		this.statisticsInfoMapper.insertBatch( list);

    }

	@Override
	public Map<String, Integer> getStatisicsData(String userId) {

		Map<String,Integer> result = statisticsInfoMapper.selectTotalCountInfo(userId);

		if (!StringTools.isEmpty(userId)){
			result.put("userCount", userFocusMapper.selectFocusCount(userId));
		}else {
			result.put("userCount", serInfoMapper.selectCount(new SerInfoQuery()));
		}
		return result;
	}

	@Override
	public List<StatisticsInfo> findListTotalInfoByParam(StatisticsInfoQuery query) {
		  return this.statisticsInfoMapper.selectListTotalInfo(query);
	}

	@Override
	public List<StatisticsInfo> findUserCountTotalInfoByParam(StatisticsInfoQuery statisticsInfoQuery) {
		return this.statisticsInfoMapper.selectUserCountTotalInfo(statisticsInfoQuery);
	}
}