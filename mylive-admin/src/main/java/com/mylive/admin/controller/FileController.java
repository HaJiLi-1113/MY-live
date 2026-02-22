package com.mylive.admin.controller;

import com.mylive.component.RedisComponent;
import com.mylive.entity.config.AppConfig;
import com.mylive.entity.dto.TokenUserInfoDto;
import com.mylive.entity.dto.VideoPlayInfoDto;
import com.mylive.entity.enums.DateTimePatternEnum;
import com.mylive.entity.enums.ResponseCodeEnum;
import com.mylive.entity.po.VideoInfoFile;
import com.mylive.entity.po.VideoInfoFilePost;
import com.mylive.entity.vo.ResponseVO;
import com.mylive.exception.BusinessException;
import com.mylive.service.VideoInfoFilePostService;
import com.mylive.service.VideoInfoFileService;
import com.mylive.utils.DateUtil;
import com.mylive.utils.FFmpegUtils;
import com.mylive.utils.StringTools;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Date;

import static com.mylive.entity.constants.Constants.*;

@RestController
@RequestMapping("/file")
@Validated
@Slf4j
public class FileController extends ABaseController{
    @Resource
    private AppConfig appConfig;
    @Resource
    private FFmpegUtils ffmpegUtils;
    @Resource
    private RedisComponent redisComponent;
    @Resource
    private VideoInfoFileService videoInfoFileService;
    
    @Resource
    private VideoInfoFilePostService videoInfoFilePostService;


    @RequestMapping("/uploadImage")
        public ResponseVO uploadImage(@NotNull MultipartFile  file,@NotNull Boolean createThumbnail) throws IOException {
        String month = DateUtil.format(new Date(), DateTimePatternEnum.YYYYMM.getPattern());
        String path = appConfig.getProjectFolder()+FILE_FOLDER+FILE_COVER+month;
        File filePath = new File(path);
        if (!filePath.exists()) {
            filePath.mkdirs();
        }
        // 获取原文件名
        String fileName = file.getOriginalFilename();
        // 获取文件后缀
        String fileSuffix = StringTools.getFileSuffix(fileName);
        // 生成新的文件名
        String newFileName= StringTools.getRandomString(LENGTH_30)+fileSuffix;
        // 保存文件
        String newFilePath = path+"/"+newFileName;
        file.transferTo(new File(newFilePath));
        if (createThumbnail){
            // 生成缩略图
            ffmpegUtils.createImageThumbnail(newFilePath);
        }
        return getSuccessResponseVO(FILE_COVER +month+"/"+newFileName);
    }

    @RequestMapping("/getResource")
    public void getResource(HttpServletResponse  response,@NotNull String sourceName) {
        if(!StringTools.pathIsOk(sourceName)){
            throw  new BusinessException(ResponseCodeEnum.CODE_600);
        }
        String Suffix = StringTools.getFileSuffix(sourceName);
        response.setContentType("image/"+Suffix.replace(".", ""));
        response.setHeader("Cache_Control", "max-age=2592000");
        readFile(response, sourceName);

    }

    protected void readFile(HttpServletResponse response, String filePath) {
        File file = new File(appConfig.getProjectFolder()+FILE_FOLDER+filePath);
        if (!file.exists()) {
            return;
        }
        try (OutputStream outputStream = response.getOutputStream();
             FileInputStream fileInputStream = new FileInputStream(file);){
           byte[] buffer = new byte[1024];
           int len = 0;
           while ((len = fileInputStream.read(buffer)) != -1) {
               outputStream.write(buffer, 0, len);
           }
           outputStream.flush();
        } catch (Exception e) {
            log.error("读取文件异常！",e);
        }
    }

    @RequestMapping("/videoResource/{fileId}")
    public void videoResource(HttpServletResponse response,@PathVariable @NotEmpty String fileId)  {
        // 首先查询正式表
        VideoInfoFile videoInfoFile = videoInfoFileService.getVideoInfoFileByFileId(fileId);
        
        // 如果正式表没有找到，查询投稿表（用于审核预览）
        VideoInfoFilePost videoInfoFilePost = null;
        if (videoInfoFile == null) {
            videoInfoFilePost = videoInfoFilePostService.getVideoInfoFilePostByFileId(fileId);
            if (videoInfoFilePost != null) {
                // 将投稿表对象转换为正式表对象
                videoInfoFile = new VideoInfoFile();
                videoInfoFile.setFileId(videoInfoFilePost.getFileId());
                videoInfoFile.setUserId(videoInfoFilePost.getUserId());
                videoInfoFile.setVideoId(videoInfoFilePost.getVideoId());
                videoInfoFile.setFileName(videoInfoFilePost.getFileName());
                videoInfoFile.setFileIndex(videoInfoFilePost.getFileIndex());
                videoInfoFile.setFileSize(videoInfoFilePost.getFileSize());
                videoInfoFile.setFilePath(videoInfoFilePost.getFilePath());
                videoInfoFile.setDuration(videoInfoFilePost.getDuration());
                log.info("从投稿表找到fileId为{}的视频文件记录，用于审核预览", fileId);
            }
        }
        
        // 添加空值检查
        if (videoInfoFile == null) {
            log.error("未找到fileId为{}的视频文件记录", fileId);
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        
        String filePath = videoInfoFile.getFilePath();
        // 添加文件路径空值检查
        if (StringTools.isEmpty(filePath)) {
            log.error("fileId为{}的视频文件路径为空", fileId);
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        
        readFile(response, filePath+"/"+ M3U8_NAME);
        // 更新视频的阅读信息
        VideoPlayInfoDto videoPlayInfoDto = new VideoPlayInfoDto();
        videoPlayInfoDto.setVideoId(videoInfoFile.getVideoId());
        videoPlayInfoDto.setFileIndex(videoInfoFile.getFileIndex());

        TokenUserInfoDto tokenUserInfoDto = getTokenINfoFromCookie();
        if (tokenUserInfoDto!=null){
            videoPlayInfoDto.setUserId(tokenUserInfoDto.getUserId());
        }
        redisComponent.addVideoPlay(videoPlayInfoDto);

    }

    @RequestMapping("/videoResource/{fileId}/{ts}")
    public void videoResourceTs(HttpServletResponse response,@PathVariable @NotEmpty String fileId,@PathVariable @NotEmpty String ts)  {
        // 首先查询正式表
        VideoInfoFile videoInfoFile = videoInfoFileService.getVideoInfoFileByFileId(fileId);
        
        // 如果正式表没有找到，查询投稿表（用于审核预览）
        VideoInfoFilePost videoInfoFilePost = null;
        if (videoInfoFile == null) {
            videoInfoFilePost = videoInfoFilePostService.getVideoInfoFilePostByFileId(fileId);
            if (videoInfoFilePost != null) {
                // 将投稿表对象转换为正式表对象
                videoInfoFile = new VideoInfoFile();
                videoInfoFile.setFileId(videoInfoFilePost.getFileId());
                videoInfoFile.setUserId(videoInfoFilePost.getUserId());
                videoInfoFile.setVideoId(videoInfoFilePost.getVideoId());
                videoInfoFile.setFileName(videoInfoFilePost.getFileName());
                videoInfoFile.setFileIndex(videoInfoFilePost.getFileIndex());
                videoInfoFile.setFileSize(videoInfoFilePost.getFileSize());
                videoInfoFile.setFilePath(videoInfoFilePost.getFilePath());
                videoInfoFile.setDuration(videoInfoFilePost.getDuration());
                log.info("从投稿表找到fileId为{}的视频文件记录，用于审核预览", fileId);
            }
        }
        
        // 添加空值检查
        if (videoInfoFile == null) {
            log.error("未找到fileId为{}的视频文件记录", fileId);
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        
        String filePath = videoInfoFile.getFilePath();
        readFile(response, filePath+"/"+ts);
    }
}
