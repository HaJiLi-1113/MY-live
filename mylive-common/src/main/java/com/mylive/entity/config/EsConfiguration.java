package com.mylive.entity.config;

import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestHighLevelClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.elasticsearch.client.ClientConfiguration;
import org.springframework.data.elasticsearch.client.RestClients;
import org.springframework.data.elasticsearch.config.AbstractElasticsearchConfiguration;

import javax.annotation.Resource;

@Configuration
public class EsConfiguration extends AbstractElasticsearchConfiguration implements DisposableBean {
    private static final Logger logger = LoggerFactory.getLogger(EsConfiguration.class);

    @Resource
    private AppConfig appConfig;

    private RestHighLevelClient client;
    private boolean esAvailable = false;

    @Override
    public void destroy() throws Exception {
        if (client != null){
            client.close();
        }

    }

    @Override
    public RestHighLevelClient elasticsearchClient() {
        try {
            final ClientConfiguration clientConfiguration = ClientConfiguration.builder()
                    .connectedTo(appConfig.getEsHostPort())
                    .build();
            client = RestClients.create(clientConfiguration).rest();
            esAvailable = true;
            logger.info("Elasticsearch客户端初始化成功，连接地址: {}", appConfig.getEsHostPort());
        } catch (Exception e) {
            logger.warn("Elasticsearch客户端初始化失败，连接地址: {}，错误信息: {}", 
                       appConfig.getEsHostPort(), e.getMessage());
            esAvailable = false;
            // 返回null或创建一个mock客户端用于开发环境
            client = null;
        }
        return client;
    }
    
    public boolean isEsAvailable() {
        return esAvailable;
    }
}
