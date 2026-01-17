package com.mylive.service.impl;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import javax.annotation.Resource;

import com.mylive.component.EsSearchComponent;
import com.mylive.component.RedisComponent;
import com.mylive.entity.config.AppConfig;
import com.mylive.entity.constants.Constants;
import com.mylive.entity.dto.SysSettingDto;
import com.mylive.entity.dto.UploadFileDto;
import com.mylive.entity.enums.*;
import com.mylive.entity.po.VideoInfo;
import com.mylive.entity.po.VideoInfoFile;
import com.mylive.entity.po.VideoInfoFilePost;
import com.mylive.entity.query.*;
import com.mylive.exception.BusinessException;
import com.mylive.mappers.*;
import com.mylive.utils.CopyTools;
import com.mylive.utils.FFmpegUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mylive.entity.po.VideoInfoPost;
import com.mylive.entity.vo.PaginationResultVO;
import com.mylive.service.VideoInfoPostService;
import com.mylive.utils.StringTools;
import org.springframework.transaction.annotation.Transactional;

import static com.mylive.entity.constants.Constants.LENGTH_20;
import static com.mylive.entity.constants.Constants.LENGTH_TEN;


/**
 * 视频信息 业务接口实现
 */
@Slf4j
@Service("videoInfoPostService")
public class VideoInfoPostServiceImpl implements VideoInfoPostService {

	@Resource
	private VideoInfoPostMapper<VideoInfoPost, VideoInfoPostQuery> videoInfoPostMapper;

	@Resource
	private VideoInfoFilePostMapper<VideoInfoFilePost, VideoInfoFilePostQuery> videoInfoFilePostMapper;

	@Resource
	 private VideoInfoMapper<VideoInfo, VideoInfoQuery> videoInfoMapper;

	@Resource
	private VideoInfoFileMapper<VideoInfoFile, VideoInfoFileQuery> videoInfoFileMapper;

	@Resource
	private RedisComponent redisComponent;

	@Resource
	private AppConfig appConfig;

	@Resource
	private FFmpegUtils ffmpegUtils;
	@Resource
	 private EsSearchComponent esSearchComponent;
    @Autowired
    private SerInfoMapper serInfoMapper;

	/**
	 * 根据条件查询列表
	 */
	@Override
	public List<VideoInfoPost> findListByParam(VideoInfoPostQuery param) {
		return this.videoInfoPostMapper.selectList(param);
	}

	/**
	 * 根据条件查询列表
	 */
	@Override
	public Integer findCountByParam(VideoInfoPostQuery param) {
		return this.videoInfoPostMapper.selectCount(param);
	}

	/**
	 * 分页查询方法
	 */
	@Override
	public PaginationResultVO<VideoInfoPost> findListByPage(VideoInfoPostQuery param) {
		int count = this.findCountByParam(param);
		int pageSize = param.getPageSize() == null ? PageSize.SIZE15.getSize() : param.getPageSize();

		SimplePage page = new SimplePage(param.getPageNo(), count, pageSize);
		param.setSimplePage(page);
		List<VideoInfoPost> list = this.findListByParam(param);
		PaginationResultVO<VideoInfoPost> result = new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	 */
	@Override
	public Integer add(VideoInfoPost bean) {
		return this.videoInfoPostMapper.insert(bean);
	}

	/**
	 * 批量新增
	 */
	@Override
	public Integer addBatch(List<VideoInfoPost> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.videoInfoPostMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或者修改
	 */
	@Override
	public Integer addOrUpdateBatch(List<VideoInfoPost> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.videoInfoPostMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 多条件更新
	 */
	@Override
	public Integer updateByParam(VideoInfoPost bean, VideoInfoPostQuery param) {
		StringTools.checkParam(param);
		return this.videoInfoPostMapper.updateByParam(bean, param);
	}

	/**
	 * 多条件删除
	 */
	@Override
	public Integer deleteByParam(VideoInfoPostQuery param) {
		StringTools.checkParam(param);
		return this.videoInfoPostMapper.deleteByParam(param);
	}

	/**
	 * 根据VideoId获取对象
	 */
	@Override
	public VideoInfoPost getVideoInfoPostByVideoId(String videoId) {
		return this.videoInfoPostMapper.selectByVideoId(videoId);
	}

	/**
	 * 根据VideoId修改
	 */
	@Override
	public Integer updateVideoInfoPostByVideoId(VideoInfoPost bean, String videoId) {
		return this.videoInfoPostMapper.updateByVideoId(bean, videoId);
	}

	/**
	 * 根据VideoId删除
	 */
	@Override
	public Integer deleteVideoInfoPostByVideoId(String videoId) {
		return this.videoInfoPostMapper.deleteByVideoId(videoId);
	}

    @Override
	@Transactional(rollbackFor = Exception.class)
	//这个方法包含了新增和修改
	//第一个参数是新增的参数,第二个是修改的参数
    public void saveVideoInfo(VideoInfoPost videoInfoPost, List<VideoInfoFilePost> uploadFileList) {
        if (uploadFileList.size() >redisComponent.getSysSetting().getVideoPCount()){
			throw new RuntimeException("上传视频数量超出限制");
		}
		if (!StringTools.isEmpty(videoInfoPost.getVideoId())){
			//如果视频ID不为空,去数据库里查,否则就是修改
			 VideoInfoPost videoInfoPostDb = this.videoInfoPostMapper.selectByVideoId(videoInfoPost.getVideoId());
			 if (videoInfoPostDb == null){
				 throw new BusinessException(ResponseCodeEnum.CODE_600);
			 }
			 //检查数据库中的视频的状态是否包含0或者2,0和2状态不能修改
			 if (ArrayUtils.contains(new Integer[]{VideoStatusEnum.STATUS0.getStatus(),VideoStatusEnum.STATUS2.getStatus()},videoInfoPostDb.getStatus())){
				 throw new BusinessException(ResponseCodeEnum.CODE_600);
			 }
		}
		Date curDate = new Date();
		String videoId = videoInfoPost.getVideoId();
		List<VideoInfoFilePost> deleteFileList = new ArrayList<>();
		List<VideoInfoFilePost> addFileList = uploadFileList;
		//视频ID为空,新增
		if (StringTools.isEmpty(videoId)){
			videoId = StringTools.getRandomString(LENGTH_TEN);
			videoInfoPost.setVideoId(videoId);
			videoInfoPost.setCreateTime(curDate);
			videoInfoPost.setLastUpdateTime(curDate);
			videoInfoPost.setStatus(VideoStatusEnum.STATUS0.getStatus());
			this.videoInfoPostMapper.insert(videoInfoPost);
		}else {
			//修改分两步,找出哪里修改了,哪里删除了
			VideoInfoFilePostQuery query = new VideoInfoFilePostQuery();
			query.setVideoId(videoId);
			query.setUserId(videoInfoPost.getUserId());
			//获取数据库中的文件列表
			List<VideoInfoFilePost> dbvideoInfoFileList = this.videoInfoFilePostMapper.selectList(query);
			//获取上传的文件列表
			Map<String,VideoInfoFilePost> videoInfoFileMap = uploadFileList.stream().collect(Collectors.toMap(item->item.getUploadId(), Function.identity(),
					(data1,data2)->data2));
			//是否修改文件名
            Boolean isUpdateName = false;
			//如果用数据库中有文件,上传中没有,则删除
			for (VideoInfoFilePost fileInfo : dbvideoInfoFileList) {
				VideoInfoFilePost updateFile = videoInfoFileMap.get(fileInfo.getUploadId());
				if (updateFile == null){
					deleteFileList.add(fileInfo);
					//文件名修改
				}else if(!updateFile.getFileName().equals(fileInfo.getFileName())){
					isUpdateName = true;
				}
			}
			//识别出需要新增到数据库的文件记录\
			//fileId为null表示这是新上传的文件，还没有保存到数据库
			addFileList=uploadFileList.stream().filter(item->item.getFileId()== null).collect(Collectors.toList());

			videoInfoPost.setLastUpdateTime(curDate);
			//判断是否修改了视频d标题,封面,标签,简介
			Boolean changeVideoInfo = this.changeVideoInfo(videoInfoPost);
			if (!addFileList.isEmpty()){
				videoInfoPost.setStatus(VideoStatusEnum.STATUS0.getStatus());
			} else if (changeVideoInfo||isUpdateName) {
				videoInfoPost.setStatus(VideoStatusEnum.STATUS2.getStatus());
			}
			this.videoInfoPostMapper.updateByVideoId(videoInfoPost, videoInfoPost.getVideoId());
		}
		//删除文件
		if(!deleteFileList.isEmpty()){
			List<String> deleteFileIdList = deleteFileList.stream().map(item->item.getFileId()).collect(Collectors.toList());
			this.videoInfoFilePostMapper.deleteBatchByFileId(deleteFileIdList,videoInfoPost.getUserId());

			List<String> delFilePathList = deleteFileList.stream().map(item->item.getFilePath()).collect(Collectors.toList());
			//添加到删除消息队列列表
			this.redisComponent.addFile2DelQueue(videoId,delFilePathList);
		}

		Integer index = 1;
		for (VideoInfoFilePost videoInfoFile : uploadFileList) {
			videoInfoFile.setFileIndex( index++);
			videoInfoFile.setVideoId(videoId);
			videoInfoFile.setUserId(videoInfoPost.getUserId());
			if (videoInfoFile.getFileId() == null){
				videoInfoFile.setFileId(StringTools.getRandomString(LENGTH_20));
				videoInfoFile.setUpdateType(VideoFileUpdateTypeEnum.UPDATE_FILE.getStatus());
				videoInfoFile.setTransferResult(VideoFileTransferResultEnum.WAITING.getStatus());
			}
		}
		this.videoInfoFilePostMapper.insertOrUpdateBatch(uploadFileList);

		if (addFileList!=null&&!addFileList.isEmpty()){
			for (VideoInfoFilePost File : addFileList){
				File.setUserId(videoInfoPost.getUserId());
				File.setVideoId(videoId);
			}
			redisComponent.addFile2TransferQueue(addFileList);
		}
    }

	@Override
	public void transferVideoFile(VideoInfoFilePost videoInfoFilePost) {
		VideoInfoFilePost updateFilePost = new VideoInfoFilePost();
		try {
			//获取预转码文件信息
			UploadFileDto uploadFileDto= redisComponent.getPreVideoFileInfo(videoInfoFilePost.getUserId(),videoInfoFilePost.getUploadId());
			//获取临时文件
			String tempFilePath = appConfig.getProjectFolder()+ Constants.FILE_FOLDER+Constants.FILE_FOLDER_TEMP+uploadFileDto.getFilePath();
			File tempFile = new File(tempFilePath);
			//目标文件
			String targetFilePath = appConfig.getProjectFolder()+ Constants.FILE_FOLDER+Constants.FILE_VIDEO+uploadFileDto.getFilePath();
			File targetFile = new File(targetFilePath);
			FileUtils.copyDirectory(tempFile,targetFile);
			//删除临时文件
			 FileUtils.forceDelete(tempFile);

			 redisComponent.delVideoFileInfo(videoInfoFilePost.getUserId(),uploadFileDto.getUploadId());

			 //合并文件
			String completeVideo= targetFilePath+Constants.TEMP_VIDEO_NAME;
			this.union(targetFilePath,completeVideo,true);

			//获取播放时长
			Integer duration = this.ffmpegUtils.getVideoDuration(completeVideo);
			updateFilePost.setDuration(duration);
			updateFilePost.setFileSize(new File(completeVideo).length());
			updateFilePost.setFilePath(Constants.FILE_VIDEO+uploadFileDto.getFilePath());
			updateFilePost.setTransferResult(VideoFileTransferResultEnum.SUCCESS.getStatus());
			this.convertVideo2Ts(completeVideo);

		}catch ( Exception e){
			log.error("转码文件失败");
		}finally {
			videoInfoFilePostMapper.updateByUploadIdAndUserId(updateFilePost,videoInfoFilePost.getUploadId(),videoInfoFilePost.getUserId());

			VideoInfoFilePostQuery query = new VideoInfoFilePostQuery();
			query.setVideoId(videoInfoFilePost.getVideoId());
			query.setTransferResult(VideoFileTransferResultEnum.FAIL.getStatus());
			Integer failCount = videoInfoFilePostMapper.selectCount(query);
			if (failCount>0){
				VideoInfoPost videoupdate = new VideoInfoPost();
				videoupdate.setStatus(VideoStatusEnum.STATUS1.getStatus());
				videoInfoPostMapper.updateByVideoId(videoupdate,videoInfoFilePost.getVideoId());
				return;
			}
			query.setTransferResult(VideoFileTransferResultEnum.WAITING.getStatus());
			Integer waitingCount = videoInfoFilePostMapper.selectCount(query);
			if (waitingCount==0){
				Integer doration=videoInfoFilePostMapper.sumDuration(videoInfoFilePost.getVideoId());
				VideoInfoPost videoUpdate = new VideoInfoPost();
				videoUpdate.setStatus(VideoStatusEnum.STATUS2.getStatus());
				videoUpdate.setDuration(doration);
				videoInfoPostMapper.updateByVideoId(videoUpdate,videoInfoFilePost.getVideoId());
			}

		}
	}

    @Override
	@Transactional(rollbackFor = Exception.class)
    public void auditVideo(String videoId, Integer status, String reason) {
		//获取视频状态
		VideoStatusEnum videoStatusEnum = VideoStatusEnum.getByStatus(status);
		if (videoStatusEnum==null){
			throw new BusinessException(ResponseCodeEnum.CODE_600);
		}
		VideoInfoPost videoInfoPost = new VideoInfoPost();
		videoInfoPost.setStatus(status);
		VideoInfoPostQuery query = new VideoInfoPostQuery();
		query.setVideoId(videoId);
		query.setStatus(VideoStatusEnum.STATUS2.getStatus());
		//更新视频信息,状态只能由待审核修改为审核通过或者审核未通过
		Integer auditCount = videoInfoPostMapper.updateByParam(videoInfoPost,query);
		if (auditCount==0){
			throw new BusinessException("审核失败,请稍后重试");
		}
		///更新文件信息是否修改改为不修改
		VideoInfoFilePost videoInfoFilePost = new VideoInfoFilePost();
		videoInfoFilePost.setUpdateType(VideoFileUpdateTypeEnum.NO_UPADATE.getStatus());
		VideoInfoFilePostQuery fileQuery = new VideoInfoFilePostQuery();
		fileQuery.setVideoId(videoId);
		videoInfoFilePostMapper.updateByParam(videoInfoFilePost,fileQuery);

		if (videoStatusEnum==VideoStatusEnum.STATUS4){
			return;
		}
		VideoInfoPost infoPost = videoInfoPostMapper.selectByVideoId(videoId);
		VideoInfo dbVideoInfo = videoInfoMapper.selectByVideoId(videoId);
		if (dbVideoInfo==null){
			//db为null说明第一次添加
			SysSettingDto sysSettingDto = redisComponent.getSysSetting();
			serInfoMapper.updateCoinCountInfo(infoPost.getUserId(),sysSettingDto.getPostVideoCoinCount());
		}
		//更新视频信息到正式表
		VideoInfo videoInfo = CopyTools.copy(infoPost,VideoInfo.class);
		videoInfoMapper.insertOrUpdate(videoInfo);

		//更新文件信息到正式表  先删除再加
		VideoInfoFileQuery videoFileQuery = new VideoInfoFileQuery();
		videoFileQuery.setVideoId(videoId);
		videoInfoFileMapper.deleteByParam(videoFileQuery);

		VideoInfoFilePostQuery videoInfoFilePostQuery = new VideoInfoFilePostQuery();
		videoInfoFilePostQuery.setVideoId(videoId);
		List<VideoInfoFilePost> videoInfoFilePostList = videoInfoFilePostMapper.selectList(videoInfoFilePostQuery);

		List<VideoInfoFile> videoInfoFileList = CopyTools.copyList(videoInfoFilePostList,VideoInfoFile.class);
		videoInfoFileMapper.insertBatch(videoInfoFileList);

		/*删除文件*/
		List<String> deleteFileList = redisComponent.getDeleteFileList(videoId);
		if (deleteFileList!=null){
			for (String path:deleteFileList){
				File file = new File(appConfig.getProjectFolder()+Constants.FILE_FOLDER+path);
				if (file.exists()){
                    try {
                        FileUtils.deleteDirectory( file);
                    } catch (IOException e) {
                        log.error("删除文件失败", e);
                    }
                }
			}
		}
		redisComponent.cleanDeleteFileList(videoId);

		esSearchComponent.saveDoc(CopyTools.copy(videoInfo,VideoInfo.class));

    }

    private void convertVideo2Ts(String completeVideo){
		File videoFile = new File(completeVideo);
		File tsFolder =videoFile.getParentFile();
		String codec=ffmpegUtils.getVideoCodec(completeVideo);
		if (Constants.VIDEO_CODE_HEVC.equals(codec)){
			String tempFileName =completeVideo+Constants.VIDEO_CODE_TEMP_FILE_SUFFIX;
			new File(completeVideo).renameTo(new File(tempFileName));
			ffmpegUtils.convertHevc2Mp4(tempFileName, completeVideo);
			new File(tempFileName).delete();
		}
		ffmpegUtils.convertVideo2Ts(tsFolder,completeVideo);

		videoFile.delete();
	}

	private void union(String dirPath,String toFilePath,Boolean delSource){
		File dir = new File(dirPath);
		if (!dir.exists()){
			throw new BusinessException("目录不存在");
		}
		File[] fileList = dir.listFiles();
		File targetFile = new File(toFilePath);
		try(RandomAccessFile writeFile = new RandomAccessFile(targetFile, "rw")){
			byte[] buffer = new byte[1024*10];
			for (int i = 0; i < fileList.length; i++){
				int len=-1;
				//创建读块文件的对象
				File chunkFile= new File(dirPath+File.separator+i);
				RandomAccessFile readFile=null;
				try {
					readFile=new RandomAccessFile(chunkFile, "r");
					while ((len=readFile.read(buffer))!=-1){
						writeFile.write(buffer,0,len);
					}
				} catch (Exception e) {
					log.error("合并文件失败");
					throw new BusinessException("合并文件失败");
				}finally {
					readFile.close();
				}
			}
		}catch (Exception e){
			throw new BusinessException("合并文件"+dirPath+"失败");
		}finally {
			if (delSource){
				for (int i=0;i<fileList.length;i++){
					fileList[i].delete();
				}
			}
		}
	}



	private  Boolean changeVideoInfo(VideoInfoPost videoInfoPost){
		VideoInfoPost videoInfoPostDb = this.videoInfoPostMapper.selectByVideoId(videoInfoPost.getVideoId());
		//标题,封面,标签,简介
		if (!videoInfoPost.getVideoName().equals(videoInfoPostDb.getVideoName())
				||!videoInfoPost.getVideoCover().equals(videoInfoPostDb.getVideoCover())
				||!videoInfoPost.getTags().equals(videoInfoPostDb.getTags())
				||!videoInfoPost.getIntroduction().equals(videoInfoPostDb.getIntroduction()==null?"":videoInfoPostDb.getIntroduction())){
			return true;
		}else {
			return false;
		}
	}
}