package com.mylive.admin.controller;


import com.mylive.component.RedisComponent;
import com.mylive.entity.dto.SysSettingDto;
import com.mylive.entity.query.SerInfoQuery;
import com.mylive.entity.vo.ResponseVO;
import com.mylive.service.SerInfoService;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.core.pattern.AbstractStyleNameConverter;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/setting")
@Validated
@Slf4j
public class SettingController extends ABaseController {

    @Resource
    private RedisComponent  redisComponent;



    @RequestMapping("/getSetting")
    public ResponseVO getsetting() {
        return getSuccessResponseVO(redisComponent.getSysSetting());
    }
     @RequestMapping("/saveSetting")
    public ResponseVO  saveSetting(SysSettingDto  sysSettingDto) {
        redisComponent .saveSysSetting(sysSettingDto);
         return getSuccessResponseVO(null);
     }


}
