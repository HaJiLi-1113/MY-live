package com.mylive.web.component;


import com.mylive.component.RedisComponent;
import com.mylive.entity.constants.Constants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.listener.KeyExpirationEventMessageListener;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@Slf4j
public class RedisKeyExpireationListener extends KeyExpirationEventMessageListener {

    @Resource
    private RedisComponent redisComponent;

    public RedisKeyExpireationListener(RedisMessageListenerContainer  listenerContainer) {
        super(listenerContainer);
    }

    @Override
    public void onMessage(Message message, byte[] pattern) {
        String key = message.toString();
        if (!key.startsWith(Constants.REDIS_KEY_VIDEO_PLAY_COUNT_ONLINE_PREIFX+Constants.REDIS_KEY_VIDEO_PLAY_COUNT_USER_PREIFX)){
            return;
        }

        Integer userKeyIndex=key.indexOf(Constants.REDIS_KEY_VIDEO_PLAY_COUNT_USER_PREIFX)+Constants.REDIS_KEY_VIDEO_PLAY_COUNT_USER_PREIFX.length();
        String fileId=key.substring(userKeyIndex,userKeyIndex+Constants.LENGTH_20);

        redisComponent.decrementPlayOnlineCount(String.format(Constants.REDIS_KEY_VIDEO_PLAY_COUNT_ONLINE, fileId));
    }
}
