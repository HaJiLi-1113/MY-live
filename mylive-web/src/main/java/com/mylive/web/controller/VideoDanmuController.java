package com.mylive.web.controller;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.mylive.entity.constants.Constants;
import com.mylive.entity.po.VideoInfo;
import com.mylive.entity.query.VideoDanmuQuery;
import com.mylive.entity.po.VideoDanmu;
import com.mylive.entity.vo.ResponseVO;
import com.mylive.service.VideoDanmuService;
import com.mylive.service.impl.VideoInfoServiceImpl;
import com.mylive.web.annotation.GlobalInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * 视频弹幕 Controller
 */
@RestController("videoDanmuController")
@RequestMapping("/danmu")
public class VideoDanmuController extends ABaseController{

	@Resource
	private VideoDanmuService videoDanmuService;
    @Autowired
    private VideoInfoServiceImpl videoInfoService;

	/**
	 * 发送弹幕
	 * @param videoId
	 * @param fileId
	 * @param text
	 * @param mode
	 * @param color
	 * @param time
	 * @return
	 */
	@RequestMapping("/postDanmu")
	@GlobalInterceptor(checkLogin = true)
	public ResponseVO postDanmu(@NotEmpty String videoId,
								@NotEmpty String fileId,
								@NotEmpty @Size(max = 200) String text,
								@NotNull Integer mode ,
								@NotEmpty String color,
								@NotNull Integer time) {
		VideoDanmu videoDanmu = new VideoDanmu();
		videoDanmu.setVideoId(videoId);
		videoDanmu.setFileId(fileId);
		videoDanmu.setText( text);
		videoDanmu.setMode(mode);
		videoDanmu.setColor(color);
		videoDanmu.setTime(time);
		videoDanmu.setUserId(getTokenUserInfoDto().getUserId());
		videoDanmu.setPostTime(new Date());

		videoDanmuService.saveVideoDanmu(videoDanmu);
		return getSuccessResponseVO(null);
	}

	@RequestMapping("/loadDanmu")
	public ResponseVO loadDanmu(@NotEmpty String videoId,
								@NotEmpty String fileId) {
		VideoInfo videoInfo =videoInfoService.getVideoInfoByVideoId(videoId);
		if (videoInfo.getInteraction()!=null&&videoInfo.getInteraction().contains(Constants.ZERO.toString())){
			return getSuccessResponseVO(new ArrayList<>());
		}
		VideoDanmuQuery videoDanmuQuery = new VideoDanmuQuery();
		videoDanmuQuery.setFileId(fileId);
		videoDanmuQuery.setOrderBy("dammu_id asc");
		List<VideoDanmu> videoDanmuList = videoDanmuService.findListByParam(videoDanmuQuery);
		return getSuccessResponseVO(videoDanmuList);
	}



}