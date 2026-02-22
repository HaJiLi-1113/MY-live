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
import javax.annotation.PreDestroy;
import javax.annotation.Resource;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static com.mylive.entity.constants.Constants.TWO;

@Component
@Slf4j
public class ExecuteQueueTask {
    private volatile boolean running = true;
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
            while (running){
                try {
                    VideoInfoFilePost videoInfoFile = (VideoInfoFilePost) redisComponent.getFile4TransferQueue();
                    if (videoInfoFile== null){
                        Thread.sleep(2000);
                        continue;
                    }
                    videoInfoPostService.transferVideoFile(videoInfoFile);
                } catch (Exception e) {
                    log.error("获取转码文件队列信息失败", e);
                    // 如果是应用关闭导致的异常，退出循环
                    if (!running) {
                        break;
                    }
                }
            }
            log.info("转码文件队列消费线程已停止");
        });
    }


    @PostConstruct
    public void consumVideoPlayQueue(){
        executorService.execute(()->{
            while (running){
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
                    // 如果是应用关闭导致的异常，退出循环
                    if (!running) {
                        break;
                    }
                }
            }
            log.info("视频播放队列消费线程已停止");
        });
    }
    
    @PreDestroy
    public void shutdown() {
        log.info("开始关闭队列消费任务");
        running = false;
        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(30, TimeUnit.SECONDS)) {
                log.warn("线程池未能在30秒内关闭，强制关闭");
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            log.warn("等待线程池关闭时被中断");
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
        log.info("队列消费任务已关闭");
    }

}
