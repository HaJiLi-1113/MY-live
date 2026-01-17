package com.mylive.utils;

import com.mylive.entity.config.AppConfig;
import com.mylive.entity.constants.Constants;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

import java.io.File;
import java.math.BigDecimal;

import static com.mylive.entity.constants.Constants.IMAGE_THUMBNAIL_SUFFIX;

@Component
public class FFmpegUtils {

    @Resource
    private AppConfig appConfig;
    public void createImageThumbnail(String filePath){
         String CMD = "ffmpeg -i \"%s\" -vf scale=200:-1 \"%s\"";
         CMD = String.format(CMD,filePath,filePath+IMAGE_THUMBNAIL_SUFFIX);
         ProcessUtils.executeCommand(CMD,false);
    }

    //获取视频时长
    public Integer getVideoDuration(String completeVideo){
        final String CMD_GET_CODE = "ffprobe -v error -show_entries format=duration -of default=noprint_wrappers=1:nokey=1 \"%s\"";
        String CMD = String.format(CMD_GET_CODE,completeVideo);
        String result = ProcessUtils.executeCommand(CMD,true);
        if (StringTools.isEmpty( result)){
            return 0;
        }
        result=result.replace("\n","");
        return new BigDecimal( result).intValue();
    }

    public void createVideoThumbnail(String completeVideo){
        final String CMD = "ffmpeg -i \"%s\" -ss 00:00:01 -vframes 1 \"%s\"";
        ProcessUtils.executeCommand(String.format(CMD,completeVideo,completeVideo+IMAGE_THUMBNAIL_SUFFIX),false);
    }

    public String getVideoCodec(String completeVideo) {
        final String CMD_GET_CODE = "ffprobe -v error -select_streams v:0 -show_entries stream=codec_name -of default=nw=1 \"%s\"";
        String cmd = String.format(CMD_GET_CODE, completeVideo);
        String result = ProcessUtils.executeCommand(cmd, true);

        if (StringTools.isEmpty(result)) {
            return "";
        }

        result = result.trim();
        // 更安全地提取codec_name值
        if (result.startsWith("codec_name=")) {
            return result.substring("codec_name=".length());
        }

        // 备用方案：查找等号分割
        int equalsIndex = result.indexOf('=');
        if (equalsIndex != -1 && equalsIndex < result.length() - 1) {
            return result.substring(equalsIndex + 1);
        }

        return result;
    }

    public void convertHevc2Mp4(String newFilename,String videoFilePath){
        String CMD_HEVC_264 = "ffmpeg -i \"%s\" -c:v libx264 -crf 20 \"%s\" -y";
        String cmd = String.format(CMD_HEVC_264,newFilename,videoFilePath);
        ProcessUtils.executeCommand(cmd,true);
    }

    public void convertVideo2Ts(File tsFolder, String videoFilePath) {
        final String CMD_TRANSFER_2TS = "ffmpeg -y -i \"%s\" -vcodec copy -acodec copy -vbsf h264_mp4toannexb \"%s\"";
        final String CMD_CUT_TS = "ffmpeg -i \"%s\" -c copy -map 0 -f segment -segment_list \"%s\" -segment_time 10 %s/%%4d.ts";
        String tsPath = tsFolder + "/" + Constants.TS_NAME;

        // 生成.ts文件
        String cmd = String.format(CMD_TRANSFER_2TS, videoFilePath, tsPath);
        ProcessUtils.executeCommand(cmd, true);

        // 生成索引文件.m3u8和切片.ts
        cmd = String.format(CMD_CUT_TS, tsPath, tsFolder.getPath() + "/" + Constants.M3U8_NAME, tsFolder.getPath());
        ProcessUtils.executeCommand(cmd, true);

        // 删除临时.ts文件
        new File(tsPath).delete();
    }



}
