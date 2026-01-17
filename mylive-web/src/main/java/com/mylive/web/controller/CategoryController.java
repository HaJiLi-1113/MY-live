package com.mylive.web.controller;

import com.mylive.entity.po.CategoryInfo;
import com.mylive.entity.vo.ResponseVO;
import com.mylive.service.CategoryInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/category")
public class CategoryController extends ABaseController {

    @Autowired
    private CategoryInfoService categoryInfoService;


    /**
     * 查询
     * @param
     * @return
     */
    @RequestMapping("/loadAllCategory")
    public ResponseVO loadAllCategory(){
        return getSuccessResponseVO(categoryInfoService.getAllCategoryList());
    }


}
