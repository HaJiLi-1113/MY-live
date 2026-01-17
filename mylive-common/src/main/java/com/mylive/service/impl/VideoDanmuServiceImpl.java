package com.mylive.service.impl;

import java.util.List;

import javax.annotation.Resource;

import com.mylive.component.EsSearchComponent;
import com.mylive.entity.constants.Constants;
import com.mylive.entity.enums.ResponseCodeEnum;
import com.mylive.entity.enums.SearchOrderTypeEnum;
import com.mylive.entity.enums.UserActionTypeEnum;
import com.mylive.entity.po.VideoInfo;
import com.mylive.exception.BusinessException;
import com.mylive.mappers.VideoInfoMapper;
import org.springframework.stereotype.Service;

import com.mylive.entity.enums.PageSize;
import com.mylive.entity.query.VideoDanmuQuery;
import com.mylive.entity.po.VideoDanmu;
import com.mylive.entity.vo.PaginationResultVO;
import com.mylive.entity.query.SimplePage;
import com.mylive.mappers.VideoDanmuMapper;
import com.mylive.service.VideoDanmuService;
import com.mylive.utils.StringTools;


/**
 * 视频弹幕 业务接口实现
 */
@Service("videoDanmuService")
public class VideoDanmuServiceImpl implements VideoDanmuService {

	@Resource
	private VideoInfoMapper<VideoInfo, VideoDanmuQuery> videoInfoMapper;

	@Resource
	private VideoDanmuMapper<VideoDanmu, VideoDanmuQuery> videoDanmuMapper;

	@Resource
	private EsSearchComponent esSearchComponent;

	/**
	 * 根据条件查询列表
	 */
	@Override
	public List<VideoDanmu> findListByParam(VideoDanmuQuery param) {
		return this.videoDanmuMapper.selectList(param);
	}

	/**
	 * 根据条件查询列表
	 */
	@Override
	public Integer findCountByParam(VideoDanmuQuery param) {
		return this.videoDanmuMapper.selectCount(param);
	}

	/**
	 * 分页查询方法
	 */
	@Override
	public PaginationResultVO<VideoDanmu> findListByPage(VideoDanmuQuery param) {
		int count = this.findCountByParam(param);
		int pageSize = param.getPageSize() == null ? PageSize.SIZE15.getSize() : param.getPageSize();

		SimplePage page = new SimplePage(param.getPageNo(), count, pageSize);
		param.setSimplePage(page);
		List<VideoDanmu> list = this.findListByParam(param);
		PaginationResultVO<VideoDanmu> result = new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	 */
	@Override
	public Integer add(VideoDanmu bean) {
		return this.videoDanmuMapper.insert(bean);
	}

	/**
	 * 批量新增
	 */
	@Override
	public Integer addBatch(List<VideoDanmu> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.videoDanmuMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或者修改
	 */
	@Override
	public Integer addOrUpdateBatch(List<VideoDanmu> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.videoDanmuMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 多条件更新
	 */
	@Override
	public Integer updateByParam(VideoDanmu bean, VideoDanmuQuery param) {
		StringTools.checkParam(param);
		return this.videoDanmuMapper.updateByParam(bean, param);
	}

	/**
	 * 多条件删除
	 */
	@Override
	public Integer deleteByParam(VideoDanmuQuery param) {
		StringTools.checkParam(param);
		return this.videoDanmuMapper.deleteByParam(param);
	}

	/**
	 * 根据DammuId获取对象
	 */
	@Override
	public VideoDanmu getVideoDanmuByDammuId(Integer dammuId) {
		return this.videoDanmuMapper.selectByDammuId(dammuId);
	}

	/**
	 * 根据DammuId修改
	 */
	@Override
	public Integer updateVideoDanmuByDammuId(VideoDanmu bean, Integer dammuId) {
		return this.videoDanmuMapper.updateByDammuId(bean, dammuId);
	}

	/**
	 * 根据DammuId删除
	 */
	@Override
	public Integer deleteVideoDanmuByDammuId(Integer dammuId) {
		return this.videoDanmuMapper.deleteByDammuId(dammuId);
	}

	/**
	 * 保存视频弹幕
	 */
    @Override
    public void saveVideoDanmu(VideoDanmu videoDanmu) {
		VideoInfo videoInfo = videoInfoMapper.selectByVideoId(videoDanmu.getVideoId());
		if (videoInfo == null){
			throw new BusinessException(ResponseCodeEnum.CODE_600);
		}
		if (videoInfo.getInteraction()!=null&&videoInfo.getInteraction().contains(Constants.ZERO.toString())){
			throw new BusinessException("已选择关闭弹幕");
		}
		this.videoDanmuMapper.insert(videoDanmu);

		this.videoInfoMapper.updateCountInfo(videoDanmu.getVideoId(), UserActionTypeEnum.VIDEO_DANMU.getField(),1);

		//更新es 弹幕数量

		esSearchComponent.updateDocCount(videoDanmu.getVideoId(), SearchOrderTypeEnum.VIDEO_DANMU.getField(),1);
    }

    @Override
    public void deleteDanmu(String userId, Integer danmuId) {
        VideoDanmu videoDanmu = this.videoDanmuMapper.selectByDammuId(danmuId);
		if (videoDanmu==null){
			throw new BusinessException(ResponseCodeEnum.CODE_600);
		}

		VideoInfo videoInfo = videoInfoMapper.selectByVideoId(videoDanmu.getVideoId());
		if (videoInfo==null){
			throw new BusinessException(ResponseCodeEnum.CODE_600);
		}
		if (userId!=null&&!userId.equals(videoInfo.getUserId())){
			throw new BusinessException(ResponseCodeEnum.CODE_600);
		}

		this.videoDanmuMapper.deleteByDammuId(danmuId);
		this.videoInfoMapper.updateCountInfo(videoDanmu.getVideoId(), UserActionTypeEnum.VIDEO_DANMU.getField(),-1);
    }
}