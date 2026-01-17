package com.mylive.admin.controller;

import com.mylive.entity.po.CategoryInfo;
import com.mylive.entity.query.CategoryInfoQuery;
import com.mylive.entity.vo.ResponseVO;
import com.mylive.service.CategoryInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@RestController
@RequestMapping("/category")
public class CategoryController extends ABaseController {

    @Autowired
    private CategoryInfoService categoryInfoService;


    /**
     * 查询
     * @param query
     * @return
     */
    @RequestMapping("/loadCategory")
    public ResponseVO loadCategory(CategoryInfoQuery query){
        query.setOrderBy("sort asc" );
        query.setGetConvert2Tree( true);
        List<CategoryInfo> categoryInfoList = categoryInfoService.findListByParam(query);
        return getSuccessResponseVO(categoryInfoList);
    }

    @RequestMapping("/saveCategory")
    public ResponseVO saveCategory(@NotNull Integer pCategoryId,
                                   Integer categoryId,
                                   @NotEmpty String categoryName,
                                   @NotEmpty String categoryCode,
                                   String background,
                                   String icon){

        CategoryInfo categoryInfo = new CategoryInfo();
        categoryInfo.setCategoryId(categoryId);
        categoryInfo.setCategoryName(categoryName);
        categoryInfo.setCategoryCode(categoryCode);
        categoryInfo.setBackground(background);
        categoryInfo.setIcon(icon);
        categoryInfo.setpCategoryId(pCategoryId);

        categoryInfoService.saveCategory(categoryInfo);
        return getSuccessResponseVO(null);
    }

    @RequestMapping("/delCategory")
    public ResponseVO delCategory(@NotNull Integer categoryId){
        categoryInfoService.delCategory(categoryId);
        return getSuccessResponseVO(null);
    }

    @RequestMapping("/changeSort")
    public ResponseVO changeSort(@NotNull Integer pCatogoryId, @NotEmpty String categoryIds){
        categoryInfoService.changeSort(categoryIds, pCatogoryId);
        return getSuccessResponseVO(null);
    }
}
