package com.mylive.service.impl;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.annotation.Resource;

import com.mylive.component.EsSearchComponent;
import com.mylive.component.RedisComponent;
import com.mylive.entity.config.AppConfig;
import com.mylive.entity.constants.Constants;
import com.mylive.entity.dto.SysSettingDto;
import com.mylive.entity.enums.ResponseCodeEnum;
import com.mylive.entity.enums.UserActionTypeEnum;
import com.mylive.entity.enums.VideoRecommendTypeEnum;
import com.mylive.entity.po.*;
import com.mylive.entity.query.*;
import com.mylive.exception.BusinessException;
import com.mylive.mappers.*;
import com.mylive.service.SerInfoService;
import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mylive.entity.enums.PageSize;
import com.mylive.entity.vo.PaginationResultVO;
import com.mylive.service.VideoInfoService;
import com.mylive.utils.StringTools;
import org.springframework.transaction.annotation.Transactional;


/**
 * 视频信息 业务接口实现
 */
@Service("videoInfoService")
public class VideoInfoServiceImpl implements VideoInfoService {
	private static final Logger log = LoggerFactory.getLogger(VideoInfoServiceImpl.class);
	private static ExecutorService executor = Executors.newFixedThreadPool(10);

	@Resource
	private VideoInfoMapper<VideoInfo, VideoInfoQuery> videoInfoMapper;
	@Resource
	private VideoInfoPostMapper<VideoInfoPost, VideoInfoPostQuery> videoInfoPostMapper;
    @Autowired
    private RedisComponent redisComponent;
    @Autowired
    private SerInfoServiceImpl serInfoService;
    @Autowired
    private VideoInfoFileMapper<VideoInfoFile, VideoInfoFileQuery> videoInfoFileMapper;
    @Autowired
    private VideoInfoFilePostMapper<VideoInfoFilePost, VideoInfoFilePostQuery> videoInfoFilePostMapper;
    @Autowired
    private VideoDanmuMapper<VideoDanmu, VideoDanmuQuery> videoDanmuMapper;
	@Resource
	private VideoCommentMapper<VideoComment, VideoCommentQuery> videoCommentMapper;
    @Autowired
    private AppConfig appConfig;
	@Resource
	private EsSearchComponent esSearchComponent;
    @Autowired
    private SerInfoMapper serInfoMapper;

	/**
	 * 根据条件查询列表
	 */
	@Override
	public List<VideoInfo> findListByParam(VideoInfoQuery param) {
		return this.videoInfoMapper.selectList(param);
	}

	/**
	 * 根据条件查询列表
	 */
	@Override
	public Integer findCountByParam(VideoInfoQuery param) {
		return this.videoInfoMapper.selectCount(param);
	}

	/**
	 * 分页查询方法
	 */
	@Override
	public PaginationResultVO<VideoInfo> findListByPage(VideoInfoQuery param) {
		int count = this.findCountByParam(param);
		int pageSize = param.getPageSize() == null ? PageSize.SIZE15.getSize() : param.getPageSize();

		SimplePage page = new SimplePage(param.getPageNo(), count, pageSize);
		param.setSimplePage(page);
		List<VideoInfo> list = this.findListByParam(param);
		PaginationResultVO<VideoInfo> result = new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	 */
	@Override
	public Integer add(VideoInfo bean) {
		return this.videoInfoMapper.insert(bean);
	}

	/**
	 * 批量新增
	 */
	@Override
	public Integer addBatch(List<VideoInfo> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.videoInfoMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或者修改
	 */
	@Override
	public Integer addOrUpdateBatch(List<VideoInfo> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.videoInfoMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 多条件更新
	 */
	@Override
	public Integer updateByParam(VideoInfo bean, VideoInfoQuery param) {
		StringTools.checkParam(param);
		return this.videoInfoMapper.updateByParam(bean, param);
	}

	/**
	 * 多条件删除
	 */
	@Override
	public Integer deleteByParam(VideoInfoQuery param) {
		StringTools.checkParam(param);
		return this.videoInfoMapper.deleteByParam(param);
	}

	/**
	 * 根据VideoId获取对象
	 */
	@Override
	public VideoInfo getVideoInfoByVideoId(String videoId) {
		return this.videoInfoMapper.selectByVideoId(videoId);
	}

	/**
	 * 根据VideoId修改
	 */
	@Override
	public Integer updateVideoInfoByVideoId(VideoInfo bean, String videoId) {
		return this.videoInfoMapper.updateByVideoId(bean, videoId);
	}

	/**
	 * 根据VideoId删除
	 */
	@Override
	public Integer deleteVideoInfoByVideoId(String videoId) {
		return this.videoInfoMapper.deleteByVideoId(videoId);
	}

    @Override
	@Transactional(rollbackFor = Exception.class)
    public void changeInteraction(String videoId, String userId, String interaction) {
        VideoInfo videoInfo = new VideoInfo();
		videoInfo.setInteraction( interaction);
		VideoInfoQuery videoInfoQuery = new VideoInfoQuery();
		videoInfoQuery.setVideoId(videoId);
		videoInfoQuery.setUserId(userId);
		videoInfoMapper.updateByParam(videoInfo, videoInfoQuery);

		VideoInfoPost videoInfoPost = new VideoInfoPost();
		videoInfoPost.setInteraction(interaction);
		VideoInfoPostQuery videoInfoPostQuery = new VideoInfoPostQuery();
		videoInfoPostQuery.setVideoId(videoId);
		videoInfoPostQuery.setUserId(userId);
		videoInfoPostMapper.updateByParam(videoInfoPost, videoInfoPostQuery);
    }

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void deleteVideo(String videoId, String userId) {
		VideoInfoPost videoInfoPost = this.videoInfoPostMapper.selectByVideoId(videoId);

		if (videoInfoPost==null||userId!=null&&!videoInfoPost.getUserId().equals(userId)){
			throw new BusinessException(ResponseCodeEnum.CODE_404);
		}
		//videoInfo
		this.videoInfoMapper.deleteByVideoId(videoId);
		//videoInfoPost
		this.videoInfoPostMapper.deleteByVideoId(videoId);

		SysSettingDto sysSettingDto = redisComponent.getSysSetting();
		serInfoMapper.updateCoinCountInfo(videoInfoPost.getUserId(),-sysSettingDto.getPostVideoCoinCount());

		//删除es索引
		esSearchComponent.delDoc(videoId);


		executor.execute(()->{
			VideoInfoQuery videoInfoQuery = new VideoInfoQuery();
			videoInfoQuery.setVideoId(videoId);

			//删除分p
			//videoInfoFile
			//videoInfoFilePost
			VideoInfoFileQuery videoInfoFileQuery = new VideoInfoFileQuery();
			videoInfoFileQuery.setVideoId(videoId);
			//删除文件(先从数据库里获取,再删数据库)
			List<VideoInfoFile> videoInfoFileList= this.videoInfoFileMapper.selectList(videoInfoFileQuery);
			for (VideoInfoFile item : videoInfoFileList) {
                try {
                    FileUtils.deleteDirectory(new File(appConfig.getProjectFolder()+ Constants.FILE_FOLDER +item.getFilePath()));
                } catch (IOException e) {
                    log.error("删除文件失败,文件路径:{}",item.getFilePath());
                }
            }
			videoInfoFileMapper.deleteByParam(videoInfoFileQuery);
			VideoInfoFilePostQuery videoInfoFilePostQuery = new VideoInfoFilePostQuery();
			videoInfoFilePostQuery.setVideoId(videoId);
			videoInfoFilePostMapper.deleteByParam(videoInfoFilePostQuery);

			//删除弹幕
			VideoDanmuQuery videoDanmuQuery = new VideoDanmuQuery();
			videoDanmuQuery.setVideoId(videoId);
			videoDanmuMapper.deleteByParam(videoDanmuQuery);

			//删除评论
			VideoCommentQuery videoCommentQuery = new VideoCommentQuery();
			videoCommentQuery.setVideoId(videoId);
			videoCommentMapper.deleteByParam(videoCommentQuery);
		});
	}

	@Override
	public void addReadCount(String videoId) {
		videoInfoMapper.updateCountInfo(videoId, UserActionTypeEnum.VIDEO_PLAY.getField(),1);
	}

    @Override
    public void recommendVideo(String videoId) {
        VideoInfo videoInfo = videoInfoMapper.selectByVideoId(videoId);
		if (videoInfo==null){
			throw new BusinessException(ResponseCodeEnum.CODE_600);
		}
		Integer recommendType = null ;
		if (VideoRecommendTypeEnum.RECOMMEND.getType().equals(videoInfo.getRecommendType())){
			recommendType = VideoRecommendTypeEnum.NO_RECOMMEND.getType();
		}else {
			recommendType = VideoRecommendTypeEnum.RECOMMEND.getType();
		}

		VideoInfo update = new VideoInfo();
		update.setRecommendType(recommendType);
		videoInfoMapper.updateByVideoId(update,videoId);
    }


}