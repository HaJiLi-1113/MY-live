package com.mylive.web.task;

import com.mylive.component.EsSearchComponent;
import com.mylive.component.RedisComponent;
import com.mylive.entity.dto.VideoPlayInfoDto;
import com.mylive.entity.enums.SearchOrderTypeEnum;
import com.mylive.entity.po.VideoInfoFilePost;
import com.mylive.redis.RedisUtils;
import com.mylive.service.VideoInfoPostService;
import com.mylive.service.VideoPlayHistoryService;
import com.mylive.service.impl.VideoInfoServiceImpl;
import com.mylive.utils.StringTools;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static com.mylive.entity.constants.Constants.TWO;

@Component
@Slf4j
public class ExecuteQueueTask {
    private ExecutorService executorService= Executors.newFixedThreadPool(TWO);

    @Resource
    private RedisComponent redisComponent;

    @Resource
    private VideoInfoPostService videoInfoPostService;
    @Resource
    private VideoInfoServiceImpl videoInfoService;
    @Resource
    private EsSearchComponent esSearchComponent;
    @Resource
    private VideoPlayHistoryService videoPlayHistoryService;

    @PostConstruct
    public void consumTransferQueue(){
        executorService.execute(()->{
            while (true){
                try {
                    VideoInfoFilePost videoInfoFile = (VideoInfoFilePost) redisComponent.getFile4TransferQueue();
                    if (videoInfoFile== null){
                        Thread.sleep(2000);
                        continue;
                    }
                    videoInfoPostService.transferVideoFile(videoInfoFile);
                } catch (Exception e) {
                    log.error("获取转码文件队列信息失败", e);
                }
            }
        });
    }


    @PostConstruct
    public void consumVideoPlayQueue(){
        executorService.execute(()->{
            while (true){
                try {
                    VideoPlayInfoDto videoPlayInfoDto = (VideoPlayInfoDto) redisComponent.getVideoPlay4VideoPlayQueue();
                    if (videoPlayInfoDto== null){
                        Thread.sleep(2000);
                        continue;
                    }
                    // 增加播放次数
                    videoInfoService.addReadCount(videoPlayInfoDto.getVideoId());
                    if (!StringTools.isEmpty(videoPlayInfoDto.getUserId())){
                        // 记录历史
                        videoPlayHistoryService.saveHistory(videoPlayInfoDto.getUserId(),videoPlayInfoDto.getVideoId(),videoPlayInfoDto.getFileIndex());
                    }
                    // 按天记录视频播放
                    redisComponent.recordVideoPlayCount(videoPlayInfoDto.getVideoId());

                    //更新es播放量
                    esSearchComponent.updateDocCount(videoPlayInfoDto.getVideoId(), SearchOrderTypeEnum.VIDEO_PLAY.getField(),1);


                } catch (Exception e) {
                    log.error("获取视频播放文件队列信息失败", e);
                }
            }
        });
    }
    



}
