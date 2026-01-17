package com.mylive.web;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication(scanBasePackages = {"com.mylive"})
@MapperScan("com.mylive.mappers")
@EnableTransactionManagement
@EnableScheduling
public class MyliveWebRunApplication {
    public static void main(String[] args) {
        SpringApplication.run(MyliveWebRunApplication.class, args);
    }
}
