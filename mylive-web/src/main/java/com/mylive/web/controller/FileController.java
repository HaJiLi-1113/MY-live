package com.mylive.web.controller;

import com.mylive.component.RedisComponent;
import com.mylive.entity.config.AppConfig;
import com.mylive.entity.dto.SysSettingDto;
import com.mylive.entity.dto.TokenUserInfoDto;
import com.mylive.entity.dto.UploadFileDto;
import com.mylive.entity.dto.VideoPlayInfoDto;
import com.mylive.entity.enums.DateTimePatternEnum;
import com.mylive.entity.enums.ResponseCodeEnum;
import com.mylive.entity.po.VideoInfoFile;
import com.mylive.entity.po.VideoInfoFilePost;
import com.mylive.entity.vo.ResponseVO;
import com.mylive.exception.BusinessException;
import com.mylive.service.VideoInfoFilePostService;
import com.mylive.service.impl.VideoInfoFileServiceImpl;
import com.mylive.utils.DateUtil;
import com.mylive.utils.FFmpegUtils;
import com.mylive.utils.StringTools;
import com.mylive.web.annotation.GlobalInterceptor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.util.FileUtil;
import org.springframework.beans.factory.annotation.Autowired;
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
    private RedisComponent redisComponent;

    @Resource
    private FFmpegUtils ffmpegUtils;
    @Autowired
    private VideoInfoFileServiceImpl videoInfoFileService;
    
    @Autowired
    private VideoInfoFilePostService videoInfoFilePostService;

    /**
     * 获取资源
     * @param response
     * @param sourceName
     */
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
    /**
     * 预上传视频的id
     * @param fileName
     * @param chunks
     * @return
     */
    @RequestMapping("/preUploadVideo")
    @GlobalInterceptor(checkLogin = true)
    public ResponseVO preUploadVideo(@NotEmpty String fileName, @NotNull Integer chunks) {
        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
        String uploadId = redisComponent.savePreVideoFileInfo(tokenUserInfoDto.getUserId(),fileName ,chunks);
        return  getSuccessResponseVO(uploadId);
    }
    @RequestMapping("/uploadVideo")
    @GlobalInterceptor(checkLogin = true)
    public ResponseVO uploadVideo(@NotEmpty String uploadId, @NotNull Integer chunkIndex, @NotNull MultipartFile chunkFile) throws IOException {
        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
        UploadFileDto uploadFileDto = redisComponent.getPreVideoFileInfo(tokenUserInfoDto.getUserId(), uploadId);
        if(uploadFileDto==null){
            throw  new BusinessException("文件不存在,请重新上传");
        }
        SysSettingDto sysSettingDto = redisComponent.getSysSetting();
        if (uploadFileDto.getFileSize()>sysSettingDto.getVideoSize()*MB_SIZE){
            throw  new BusinessException("文件过大");
        }
        //判断分片
        if ((chunkIndex-1)>uploadFileDto.getChunkIndex()||chunkIndex>uploadFileDto.getChunks()-1){
            throw  new BusinessException(ResponseCodeEnum.CODE_600);
        }
        String folder = appConfig.getProjectFolder()+FILE_FOLDER+FILE_FOLDER_TEMP+uploadFileDto.getFilePath();
        File folderFile = new File(folder+"/"+chunkIndex);
        chunkFile.transferTo(folderFile);
        uploadFileDto.setChunkIndex(chunkIndex);
        uploadFileDto.setFileSize(uploadFileDto.getFileSize()+chunkFile.getSize());
        redisComponent.updateVideoFileInfo(tokenUserInfoDto.getUserId(),uploadFileDto);
        return getSuccessResponseVO( null);
    }

    @RequestMapping("/delUploadVideo")
    @GlobalInterceptor(checkLogin = true)
    public ResponseVO delUploadVideo(@NotEmpty String uploadId) {
        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
        UploadFileDto uploadFileDto = redisComponent.getPreVideoFileInfo(tokenUserInfoDto.getUserId(), uploadId);
        if(uploadFileDto==null){
            throw  new BusinessException("文件不存在,请重新上传");
        }
        redisComponent.delVideoFileInfo(tokenUserInfoDto.getUserId(), uploadId);
        FileUtil.deleteContents(new File(appConfig.getProjectFolder()+FILE_FOLDER+FILE_FOLDER_TEMP+uploadFileDto.getFilePath()));
        return getSuccessResponseVO( uploadId);
    }

    @RequestMapping("/uploadImage")
    @GlobalInterceptor(checkLogin = true)
    public ResponseVO uploadImage(@NotNull MultipartFile file,@NotNull Boolean createThumbnail) throws IOException {
        String day= DateUtil.format(new Date(), DateTimePatternEnum.YYYYMMDD.getPattern());
        String folder = appConfig.getProjectFolder()+FILE_FOLDER+FILE_COVER+day;
        File folderFile = new File(folder);
        if (!folderFile.exists()) {
            folderFile.mkdirs();
        }
        String fileName = file.getOriginalFilename();
        String fileSuffix = StringTools.getFileSuffix(fileName);
        String newFileName = StringTools.getRandomString(10)+"."+fileSuffix;
        String filePath = folder+"/"+newFileName;
        file.transferTo(new File(filePath));
        if (createThumbnail!=null&&createThumbnail){
            ffmpegUtils.createImageThumbnail(filePath);
        }
        return getSuccessResponseVO(FILE_COVER+day+"/"+newFileName );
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
        // 添加文件路径空值检查
        if (StringTools.isEmpty(filePath)) {
            log.error("fileId为{}的视频文件路径为空", fileId);
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        
        readFile(response, filePath+"/"+ts);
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
}
