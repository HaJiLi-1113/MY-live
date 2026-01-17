package com.mylive.service.impl;

import java.util.Date;
import java.util.List;

import javax.annotation.Resource;

import com.mylive.entity.dto.UserMessageCountDto;
import com.mylive.entity.dto.UserMessageExtendDto;
import com.mylive.entity.enums.MessageReadTypeEnum;
import com.mylive.entity.enums.MessageTypeEnum;
import com.mylive.entity.po.VideoComment;
import com.mylive.entity.po.VideoInfo;
import com.mylive.entity.po.VideoInfoPost;
import com.mylive.entity.query.*;
import com.mylive.mappers.VideoCommentMapper;
import com.mylive.mappers.VideoInfoMapper;
import com.mylive.mappers.VideoInfoPostMapper;
import com.mylive.utils.JsonUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.mylive.entity.enums.PageSize;
import com.mylive.entity.po.UserMessage;
import com.mylive.entity.vo.PaginationResultVO;
import com.mylive.mappers.UserMessageMapper;
import com.mylive.service.UserMessageService;
import com.mylive.utils.StringTools;



/**
 * 用户消息表 业务接口实现
 */
@Service("userMessageService")
public class UserMessageServiceImpl implements UserMessageService {

	@Resource
	private UserMessageMapper<UserMessage, UserMessageQuery> userMessageMapper;
	@Resource
	private VideoInfoMapper<VideoInfo, VideoInfoQuery> videoInfoMapper;
    @Resource
    private VideoCommentMapper< VideoComment, VideoCommentQuery> videoCommentMapper;
    @Resource
    private VideoInfoPostMapper< VideoInfoPost, VideoInfoPostQuery> videoInfoPostMapper;

	/**
	 * 根据条件查询列表
	 */
	@Override
	public List<UserMessage> findListByParam(UserMessageQuery param) {
		return this.userMessageMapper.selectList(param);
	}

	/**
	 * 根据条件查询列表
	 */
	@Override
	public Integer findCountByParam(UserMessageQuery param) {
		return this.userMessageMapper.selectCount(param);
	}

	/**
	 * 分页查询方法
	 */
	@Override
	public PaginationResultVO<UserMessage> findListByPage(UserMessageQuery param) {
		int count = this.findCountByParam(param);
		int pageSize = param.getPageSize() == null ? PageSize.SIZE15.getSize() : param.getPageSize();

		SimplePage page = new SimplePage(param.getPageNo(), count, pageSize);
		param.setSimplePage(page);
		List<UserMessage> list = this.findListByParam(param);
		PaginationResultVO<UserMessage> result = new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	 */
	@Override
	public Integer add(UserMessage bean) {
		return this.userMessageMapper.insert(bean);
	}

	/**
	 * 批量新增
	 */
	@Override
	public Integer addBatch(List<UserMessage> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.userMessageMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或者修改
	 */
	@Override
	public Integer addOrUpdateBatch(List<UserMessage> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.userMessageMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 多条件更新
	 */
	@Override
	public Integer updateByParam(UserMessage bean, UserMessageQuery param) {
		StringTools.checkParam(param);
		return this.userMessageMapper.updateByParam(bean, param);
	}

	/**
	 * 多条件删除
	 */
	@Override
	public Integer deleteByParam(UserMessageQuery param) {
		StringTools.checkParam(param);
		return this.userMessageMapper.deleteByParam(param);
	}

	/**
	 * 根据MessageId获取对象
	 */
	@Override
	public UserMessage getUserMessageByMessageId(Integer messageId) {
		return this.userMessageMapper.selectByMessageId(messageId);
	}

	/**
	 * 根据MessageId修改
	 */
	@Override
	public Integer updateUserMessageByMessageId(UserMessage bean, Integer messageId) {
		return this.userMessageMapper.updateByMessageId(bean, messageId);
	}

	/**
	 * 根据MessageId删除
	 */
	@Override
	public Integer deleteUserMessageByMessageId(Integer messageId) {
		return this.userMessageMapper.deleteByMessageId(messageId);
	}

    @Override
	@Async
    public void saveUserMessage(String videoId, String sendUserId, MessageTypeEnum type, String content, Integer replyCommentId) {
		VideoInfo videoInfo = videoInfoMapper.selectByVideoId(videoId);
		if (videoInfo == null){
			return;
		}
		UserMessageExtendDto extendDto = new UserMessageExtendDto();
		extendDto.setMessageContent(content);

		String userId= videoInfo.getUserId();

		//收藏,点赞,已经记录的,忽略
		if (ArrayUtils.contains(new Integer[]{MessageTypeEnum.LIKE.getType(),MessageTypeEnum.COLLECTION.getType()},type.getType())){
			UserMessageQuery query = new UserMessageQuery();
			query.setVideoId(videoId);
			query.setUserId(userId);
			query.setMessageType(type.getType());
			Integer count = userMessageMapper.selectCount(query);
			if (count>0){
				return;
			}
		}

		UserMessage userMessage = new UserMessage();
		userMessage.setVideoId(videoId);
		userMessage.setUserId(userId);
		userMessage.setMessageType(type.getType());
		userMessage.setSendUserId(sendUserId);
		userMessage.setReadType(MessageReadTypeEnum.NO_READ.getType());
		userMessage.setCreateTime(new Date());
		//评论特殊处理
		if (replyCommentId!= null){
			VideoComment replayComment = videoCommentMapper.selectByCommentId(replyCommentId);
			if (null!=replayComment){
				userId= replayComment.getUserId();
				extendDto.setMessageContentReply(replayComment.getContent());
			}
		}
		if (userId.equals(sendUserId)){
			return;
		}

		//系统消息特殊处理
		if (type.equals(MessageTypeEnum.SYS)){
			VideoInfoPost videoInfoPost = videoInfoPostMapper.selectByVideoId(videoId);
			extendDto.setAuditStatus(videoInfoPost.getStatus());
		}

		userMessage.setUserId(userId);
		userMessage.setExtendJson(JsonUtils.convertObj2Json(extendDto));
		userMessageMapper.insert(userMessage);
    }

	@Override
	public List<UserMessageCountDto> getMessageNoReadCount(String userId) {
		return userMessageMapper.getMessageTypeNoReadCount(userId);
	}
}