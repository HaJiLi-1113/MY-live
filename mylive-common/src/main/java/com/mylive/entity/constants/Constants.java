package com.mylive.entity.constants;

public class Constants {
    //项目名称
    public static final String REDIS_KEY_PREFIX = "mylive:";

    //数字
    public static final Integer ONE = 1;

    public static final Integer TWO = 2;

    public static final Integer LENGTH_THREE = 3;

    public static final Integer ZERO = 0;

    public static final Integer LENGTH_TEN = 10;

    public static final Integer LENGTH_30 = 30;

    public static final Integer LENGTH_20 = 20;

    public static final Integer MB_SIZE =1024*1024 ;

    public static final Integer REDIS_KEY_EXPIRES_ONE_MIN =  60000;

    public static final Integer REDIS_KEY_EXPIRES_ONE_DAY =  86400000;

    public static final Integer TIME_SECOND_DAY = REDIS_KEY_EXPIRES_ONE_DAY/1000;

    public static final long REDIS_KEY_EXPIRES_ONE_SECONDS = 1000;

    public static Integer Hour_24=24;

    public static final String REGEX_PASSWORD = "^(?![0-9]+$)(?![a-zA-Z]+$)[0-9A-Za-z]{6,18}$";

    public static final String REDIS_KEY_CHECK_CODE = REDIS_KEY_PREFIX + "checkcode";

    public static final String REDIS_KEY_TOKEN_WEB = REDIS_KEY_PREFIX + "token:web";

    public static final String REDIS_KEY_TOKEN_ADMIN = REDIS_KEY_PREFIX + "token:admin";

    public static final String REDIS_KEY_CATEGORY_LIST = REDIS_KEY_PREFIX + "category:list";

    public static final String IMAGE_THUMBNAIL_SUFFIX= "_thumbnail.jpg";

    public static final String TOKEN_KEY= "token";

    public static final String TOKEN_ADMIN_KEY= "admintoken";

    //文件路径
    public static final String FILE_FOLDER_TEMP= "temp/";

    public static final String FILE_FOLDER= "file/";

    public static final String FILE_COVER= "cover/";

    public static final String FILE_VIDEO= "video/";

    public static final String REDIS_KEY_UPLOAD_FILE= "upload:";

    //系统设置
    public static final String REDIS_KEY_SYS_SETTING = "sysSetting";

    //删除文件的结合
    public static final String REDIS_KEY_FILE_DEL =REDIS_KEY_PREFIX+"file:list:del:" ;

    public static final String REDIS_KEY_QUEUE_TRANSFER = REDIS_KEY_PREFIX+"queue:transfer";

    public static final String REDIS_KEY_QUEUE_VIDEO_PLAY = REDIS_KEY_PREFIX+"queue:video:play";

    public static final String TEMP_VIDEO_NAME = "/temp.mp4";

    public static final String VIDEO_CODE_HEVC =  "hevc"   ;

    public static final String VIDEO_CODE_TEMP_FILE_SUFFIX = "_temp";

    public static final String TS_NAME = "index.ts";

    public static final String M3U8_NAME = "index.m3u8" ;

    //视频在线
    public static final String REDIS_KEY_VIDEO_PLAY_COUNT_ONLINE_PREIFX = REDIS_KEY_PREFIX+"video:play:online:";

    public static final String REDIS_KEY_VIDEO_PLAY_COUNT_ONLINE = REDIS_KEY_VIDEO_PLAY_COUNT_ONLINE_PREIFX+"count:%s";

    public static final String REDIS_KEY_VIDEO_PLAY_COUNT_USER_PREIFX = "user:";

    public static final String REDIS_KEY_VIDEO_PLAY_COUNT_USER = REDIS_KEY_VIDEO_PLAY_COUNT_ONLINE_PREIFX+REDIS_KEY_VIDEO_PLAY_COUNT_USER_PREIFX+"%s:%s";


    public static final String REDIS_KEY_VIDEO_SEARCH_COUNT = REDIS_KEY_PREFIX+"video:search:";

    public static final String REDIS_KEY_VIDEO_PLAY_COUNT = REDIS_KEY_PREFIX+"video:playcount:";
}
