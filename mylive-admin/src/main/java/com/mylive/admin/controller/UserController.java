package com.mylive.admin.controller;


import com.mylive.entity.query.SerInfoQuery;
import com.mylive.entity.query.VideoCommentQuery;
import com.mylive.entity.query.VideoDanmuQuery;
import com.mylive.entity.vo.PaginationResultVO;
import com.mylive.entity.vo.ResponseVO;
import com.mylive.service.SerInfoService;
import com.mylive.service.VideoCommentService;
import com.mylive.service.VideoDanmuService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotNull;

@RestController
@RequestMapping("/user")
@Validated
@Slf4j
public class UserController extends ABaseController {

    @Resource
    private SerInfoService serInfoService;



    @RequestMapping("/loadUser")
    public ResponseVO loadUser(SerInfoQuery serInfoQuery) {
        serInfoQuery.setOrderBy("join_time desc");
        return getSuccessResponseVO(serInfoService.findListByPage(serInfoQuery));
    }

    @RequestMapping("/changeStatus")
    public ResponseVO changeStatus(String userId,Integer status) {
        serInfoService.changeStatus(userId,status);
        return getSuccessResponseVO(null);
    }

}
