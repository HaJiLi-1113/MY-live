package com.mylive.service.impl;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Resource;

import com.mylive.component.RedisComponent;
import com.mylive.entity.query.VideoInfoQuery;
import com.mylive.exception.BusinessException;
import com.mylive.service.VideoInfoService;
import org.springframework.stereotype.Service;

import com.mylive.entity.enums.PageSize;
import com.mylive.entity.query.CategoryInfoQuery;
import com.mylive.entity.po.CategoryInfo;
import com.mylive.entity.vo.PaginationResultVO;
import com.mylive.entity.query.SimplePage;
import com.mylive.mappers.CategoryInfoMapper;
import com.mylive.service.CategoryInfoService;
import com.mylive.utils.StringTools;

import static com.mylive.entity.constants.Constants.ZERO;


/**
 * 分类信息 业务接口实现
 */
@Service("categoryInfoService")
public class CategoryInfoServiceImpl implements CategoryInfoService {

	@Resource
	private CategoryInfoMapper<CategoryInfo, CategoryInfoQuery> categoryInfoMapper;
	@Resource
	private RedisComponent redisComponent;
	@Resource
	private VideoInfoService videoInfoService;

	/**
	 * 根据条件查询列表
	 */
	@Override
	public List<CategoryInfo> findListByParam(CategoryInfoQuery param) {
		List<CategoryInfo> categoryInfoList = this.categoryInfoMapper.selectList(param);
		if (param.getGetConvert2Tree() != null && param.getGetConvert2Tree()) {
			categoryInfoList = convertLine2Tree(categoryInfoList,ZERO);
		}
		return categoryInfoList;
	}

	private List<CategoryInfo> convertLine2Tree(List<CategoryInfo>  list,Integer pid){
		List<CategoryInfo> children = new ArrayList<>();
		for (CategoryInfo m : list) {
			if (m.getCategoryId()!=null &&m.getpCategoryId()!=null && m.getpCategoryId().equals(pid)){
				m.setChildren(convertLine2Tree(list,m.getCategoryId()));
				children.add(m);
			}
		}
		return children;
	}

	/**
	 * 根据条件查询列表
	 */
	@Override
	public Integer findCountByParam(CategoryInfoQuery param) {
		return this.categoryInfoMapper.selectCount(param);
	}

	/**
	 * 分页查询方法
	 */
	@Override
	public PaginationResultVO<CategoryInfo> findListByPage(CategoryInfoQuery param) {
		int count = this.findCountByParam(param);
		int pageSize = param.getPageSize() == null ? PageSize.SIZE15.getSize() : param.getPageSize();

		SimplePage page = new SimplePage(param.getPageNo(), count, pageSize);
		param.setSimplePage(page);
		List<CategoryInfo> list = this.findListByParam(param);
		PaginationResultVO<CategoryInfo> result = new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	 */
	@Override
	public Integer add(CategoryInfo bean) {
		return this.categoryInfoMapper.insert(bean);
	}

	/**
	 * 批量新增
	 */
	@Override
	public Integer addBatch(List<CategoryInfo> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.categoryInfoMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或者修改
	 */
	@Override
	public Integer addOrUpdateBatch(List<CategoryInfo> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.categoryInfoMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 多条件更新
	 */
	@Override
	public Integer updateByParam(CategoryInfo bean, CategoryInfoQuery param) {
		StringTools.checkParam(param);
		return this.categoryInfoMapper.updateByParam(bean, param);
	}

	/**
	 * 多条件删除
	 */
	@Override
	public Integer deleteByParam(CategoryInfoQuery param) {
		StringTools.checkParam(param);
		return this.categoryInfoMapper.deleteByParam(param);
	}

	/**
	 * 根据CategoryId获取对象
	 */
	@Override
	public CategoryInfo getCategoryInfoByCategoryId(Integer categoryId) {
		return this.categoryInfoMapper.selectByCategoryId(categoryId);
	}

	/**
	 * 根据CategoryId修改
	 */
	@Override
	public Integer updateCategoryInfoByCategoryId(CategoryInfo bean, Integer categoryId) {
		return this.categoryInfoMapper.updateByCategoryId(bean, categoryId);
	}

	/**
	 * 根据CategoryId删除
	 */
	@Override
	public Integer deleteCategoryInfoByCategoryId(Integer categoryId) {
		return this.categoryInfoMapper.deleteByCategoryId(categoryId);
	}

	/**
	 * 根据CategoryCode获取对象
	 */
	@Override
	public CategoryInfo getCategoryInfoByCategoryCode(String categoryCode) {
		return this.categoryInfoMapper.selectByCategoryCode(categoryCode);
	}

	/**
	 * 根据CategoryCode修改
	 */
	@Override
	public Integer updateCategoryInfoByCategoryCode(CategoryInfo bean, String categoryCode) {
		return this.categoryInfoMapper.updateByCategoryCode(bean, categoryCode);
	}

	/**
	 * 根据CategoryCode删除
	 */
	@Override
	public Integer deleteCategoryInfoByCategoryCode(String categoryCode) {
		return this.categoryInfoMapper.deleteByCategoryCode(categoryCode);
	}

	@Override
	public void saveCategory(CategoryInfo bean) {
		CategoryInfo dbBean= this.categoryInfoMapper.selectByCategoryCode(bean.getCategoryCode());
		if ((bean.getCategoryId() == null && dbBean != null) || (bean.getCategoryId() != null && dbBean != null && !bean.getCategoryId().equals(dbBean.getCategoryId()))){
			throw new RuntimeException("分类编码已存在");
		}
		if (bean.getCategoryId() == null){
			Integer maxSort= this.categoryInfoMapper.selectMaxSortCategoryId(bean.getCategoryId());
			bean.setSort(maxSort + 1);
			this.categoryInfoMapper.insert(bean);
		}else{
			this.categoryInfoMapper.updateByCategoryId(bean, bean.getCategoryId());
		}

		save2Redis();
	}

	@Override
	public void delCategory(Integer categoryId) {
		//查询分类下是否有视频
		VideoInfoQuery videoInfoQueryquery =new VideoInfoQuery();
		videoInfoQueryquery.setCategoryIdOrPcategoryId(categoryId);
		Integer count=videoInfoService.findCountByParam(videoInfoQueryquery);
		if (count > 0){
			throw new BusinessException("该分类下有视频，不能删除");
		}

		CategoryInfoQuery query=new CategoryInfoQuery();
		query.setCategoryIdOrParentCategoryId(categoryId);
		categoryInfoMapper.deleteByParam(query);
		// 刷新缓存
		save2Redis();
	}

	@Override
	public void changeSort(String categoryIds, Integer pCatogoryId) {
		String[] categoryIdArray=categoryIds.split(",");
		List<CategoryInfo> list=new ArrayList<>();
		Integer sort=0;
		for (String categoryId : categoryIdArray) {
			CategoryInfo categoryInfo=new CategoryInfo();
			categoryInfo.setCategoryId(Integer.parseInt(categoryId));
			categoryInfo.setpCategoryId(pCatogoryId);
			categoryInfo.setSort(++sort);
			list.add(categoryInfo);
		}
		this.categoryInfoMapper.updateSortBatch(list);

		save2Redis();
	}

    @Override
    public List<CategoryInfo> getAllCategoryList() {
		List<CategoryInfo> categoryInfoList=redisComponent.getCategoryList();
		if (categoryInfoList.isEmpty()) {
			save2Redis();
		}
        return redisComponent.getCategoryList();
    }

    private void save2Redis(){
		CategoryInfoQuery query= new CategoryInfoQuery();
		query.setOrderBy("sort asc");
		query.setGetConvert2Tree(true);
		List<CategoryInfo> list= findListByParam(query);
		redisComponent.saveCategoryList(list);
	}
}