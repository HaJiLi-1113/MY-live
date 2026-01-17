package com.mylive.component;

import com.mylive.entity.config.AppConfig;
import com.mylive.entity.constants.Constants;
import com.mylive.entity.dto.SysSettingDto;
import com.mylive.entity.dto.TokenUserInfoDto;
import com.mylive.entity.dto.UploadFileDto;
import com.mylive.entity.dto.VideoPlayInfoDto;
import com.mylive.entity.enums.DateTimePatternEnum;
import com.mylive.entity.po.CategoryInfo;
import com.mylive.entity.po.VideoInfoFilePost;
import com.mylive.redis.RedisUtils;
import com.mylive.utils.DateUtil;
import com.mylive.utils.StringTools;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


import java.io.File;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static com.mylive.entity.constants.Constants.*;

@Component
public class RedisComponent {

    @Autowired
    private RedisUtils redisUtils;
    @Autowired
    private AppConfig appConfig;

    public String saveCheckCode(String code){
        String checkCodeKey = UUID.randomUUID().toString();
        redisUtils.setex(REDIS_KEY_CHECK_CODE+checkCodeKey, code, REDIS_KEY_EXPIRES_ONE_MIN*10);
        return checkCodeKey;
    }


    public String getCheckCode(String checkCodeKey) {
        return (String) redisUtils.get(REDIS_KEY_CHECK_CODE+checkCodeKey);
    }

    public void cleanCheckCode(String checkCodeKey) {
        redisUtils.delete(REDIS_KEY_CHECK_CODE+checkCodeKey);
    }

    public void saveToken(TokenUserInfoDto tokenUserInfoDto){
        String token = UUID.randomUUID().toString();
        tokenUserInfoDto.setExpireAt(String.valueOf(System.currentTimeMillis()+(long)REDIS_KEY_EXPIRES_ONE_DAY* 7));
        tokenUserInfoDto.setToken(token);
        redisUtils.setex(REDIS_KEY_TOKEN_WEB+token, tokenUserInfoDto, REDIS_KEY_EXPIRES_ONE_DAY*7);
    }

    public void updateTokenInfo(TokenUserInfoDto tokenUserInfoDto){
        redisUtils.setex(REDIS_KEY_TOKEN_WEB+tokenUserInfoDto.getToken(), tokenUserInfoDto, REDIS_KEY_EXPIRES_ONE_DAY*7);
    }

    public TokenUserInfoDto getToken(String  token){
        return (TokenUserInfoDto) redisUtils.get(REDIS_KEY_TOKEN_WEB+token);
    }

    public TokenUserInfoDto getToken4admin(String  token){
        return (TokenUserInfoDto) redisUtils.get(REDIS_KEY_TOKEN_ADMIN+token);
    }

    public void cleanToken(String  token){
        redisUtils.delete(REDIS_KEY_TOKEN_WEB+token);
    }

    public String savetoken2Cookie4admin(String account) {
        String token = UUID.randomUUID().toString();
        redisUtils.setex(REDIS_KEY_TOKEN_ADMIN+token, account, REDIS_KEY_EXPIRES_ONE_DAY);
        return token;
    }

    public void cleanToken4admin(String  token){
        redisUtils.delete(REDIS_KEY_TOKEN_ADMIN+token);
    }

    public void saveCategoryList(List<CategoryInfo> categoryInfoList) {
        redisUtils.set(REDIS_KEY_CATEGORY_LIST, categoryInfoList);
    }

    public List<CategoryInfo> getCategoryList() {
        return (List<CategoryInfo>) redisUtils.get(REDIS_KEY_CATEGORY_LIST);
    }

    public String savePreVideoFileInfo(String userId, String fileName, Integer chunks){
        String uploadId= StringTools.getRandomString(LENGTH_TEN);
        UploadFileDto uploadFileDto = new UploadFileDto();
        uploadFileDto.setChunks(chunks);
        uploadFileDto.setFileName(fileName);
        uploadFileDto.setUploadId(uploadId);
        uploadFileDto.setChunkIndex(0);
        String day = DateUtil.format(new Date(), DateTimePatternEnum.YYYYMMDD.getPattern());
        String filePath = day+"/"+userId+uploadId;
        String folder = appConfig.getProjectFolder()+FILE_FOLDER+FILE_FOLDER_TEMP+filePath;
        File folderFile = new File(folder);
        if(!folderFile.exists()){
            folderFile.mkdirs();
        }
        uploadFileDto.setFilePath(filePath);
        redisUtils.setex(REDIS_KEY_UPLOAD_FILE+userId+uploadId, uploadFileDto, REDIS_KEY_EXPIRES_ONE_DAY);
        return uploadId;
    }

    public UploadFileDto getPreVideoFileInfo(String userId,String uploadId) {
        return (UploadFileDto) redisUtils.get(REDIS_KEY_UPLOAD_FILE+userId+uploadId);
    }

    public SysSettingDto getSysSetting() {
        SysSettingDto sysSettingDto = (SysSettingDto) redisUtils.get(REDIS_KEY_SYS_SETTING);
        if (sysSettingDto == null){
           sysSettingDto = new SysSettingDto();
        }
        return  sysSettingDto;
    }

    public void  saveSysSetting(SysSettingDto sysSettingDto) {
        redisUtils.set(REDIS_KEY_SYS_SETTING, sysSettingDto);
    }
    public void updateVideoFileInfo(String userId,UploadFileDto uploadFileDto) {
        redisUtils.setex(REDIS_KEY_UPLOAD_FILE+userId+uploadFileDto.getUploadId(), uploadFileDto, REDIS_KEY_EXPIRES_ONE_DAY) ;

    }

    public void delVideoFileInfo(String userId, String uploadId) {
        redisUtils.delete(REDIS_KEY_UPLOAD_FILE+userId+uploadId);
    }

    public void addFile2DelQueue(String videoId, List<String> delFilePathList) {
        redisUtils.lpushAll(REDIS_KEY_FILE_DEL+videoId, delFilePathList, REDIS_KEY_EXPIRES_ONE_DAY*7);
    }
    public List<String> getDeleteFileList(String videoId) {
        return redisUtils.getQueueList(REDIS_KEY_FILE_DEL+videoId);
    }
    public void cleanDeleteFileList(String videoId) {
        redisUtils.delete(REDIS_KEY_FILE_DEL+videoId);
    }

    public void addFile2TransferQueue(List<VideoInfoFilePost> addFileList) {
        redisUtils.lpushAll(REDIS_KEY_QUEUE_TRANSFER, addFileList,0);
    }

    public VideoInfoFilePost getFile4TransferQueue() {
        return (VideoInfoFilePost) redisUtils.rpop(REDIS_KEY_QUEUE_TRANSFER);
    }

    //deviceId:浏览器插件生成的一个唯一标识,有重复的概率(概率极小)
    public Integer reportVideoPlayOnline(String fileId, String deviceId) {
        String userPlayOnlineKey = String.format(REDIS_KEY_VIDEO_PLAY_COUNT_USER, fileId, deviceId);

        String playOnlineCountKey = String.format(REDIS_KEY_VIDEO_PLAY_COUNT_ONLINE, fileId);

        if (!redisUtils.keyExists(userPlayOnlineKey)){
            //用户首次访问，设置用户标记并增加在线计数
            redisUtils.setex(userPlayOnlineKey, fileId, Constants.REDIS_KEY_EXPIRES_ONE_SECONDS*8);
            return redisUtils.incrementex(playOnlineCountKey, Constants.REDIS_KEY_EXPIRES_ONE_SECONDS*10).intValue();
        }
        redisUtils.expire(playOnlineCountKey, Constants.REDIS_KEY_EXPIRES_ONE_SECONDS*10);
        redisUtils.expire(userPlayOnlineKey, Constants.REDIS_KEY_EXPIRES_ONE_SECONDS*8);

        Integer count = (Integer) redisUtils.get(playOnlineCountKey);

        return count==null?1:count;
    }

    public void decrementPlayOnlineCount(String key){
        redisUtils.decrement(key);
    }

    public  void addKeyWordCount(String keyword){
        redisUtils.zaddCount(REDIS_KEY_VIDEO_SEARCH_COUNT, keyword);
    }


    public List<String> getKeyWordTop(Integer count){
        return redisUtils.getZSetList(REDIS_KEY_VIDEO_SEARCH_COUNT, count-1);
    }

    public void addVideoPlay(VideoPlayInfoDto videoPlayInfoDto) {
        redisUtils.lpush(REDIS_KEY_QUEUE_VIDEO_PLAY, videoPlayInfoDto,null);
    }

    public VideoPlayInfoDto getVideoPlay4VideoPlayQueue() {
        return (VideoPlayInfoDto) redisUtils.rpop(REDIS_KEY_QUEUE_VIDEO_PLAY);
    }

    public void recordVideoPlayCount(String videoId) {
        String date = DateUtil.format(new Date(), DateTimePatternEnum.YYYY_MM_DD.getPattern());
        redisUtils.incrementex(REDIS_KEY_VIDEO_PLAY_COUNT+date+":"+videoId, REDIS_KEY_EXPIRES_ONE_DAY*2L);
    }

    public Map<String, Integer> getVideoPlayCount(String date) {
        Map<String, Integer> map = redisUtils.getBatch(REDIS_KEY_VIDEO_PLAY_COUNT+date);
        return map;
    }
}
