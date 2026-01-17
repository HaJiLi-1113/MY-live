package com.mylive.service.impl;

import java.util.Date;
import java.util.List;

import javax.annotation.Resource;

import com.mylive.component.RedisComponent;
import com.mylive.entity.config.AppConfig;
import com.mylive.entity.constants.Constants;
import com.mylive.entity.dto.CountInfoDto;
import com.mylive.entity.dto.SysSettingDto;
import com.mylive.entity.dto.TokenUserInfoDto;
import com.mylive.entity.dto.UserCountInfoDto;
import com.mylive.entity.enums.ResponseCodeEnum;
import com.mylive.entity.enums.SexStatysEnum;
import com.mylive.entity.enums.UserStatusEnum;
import com.mylive.entity.po.UserFocus;
import com.mylive.entity.query.UserFocusQuery;
import com.mylive.exception.BusinessException;
import com.mylive.mappers.UserFocusMapper;
import com.mylive.mappers.VideoInfoMapper;
import com.mylive.utils.CopyTools;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mylive.entity.enums.PageSize;
import com.mylive.entity.query.SerInfoQuery;
import com.mylive.entity.po.SerInfo;
import com.mylive.entity.vo.PaginationResultVO;
import com.mylive.entity.query.SimplePage;
import com.mylive.mappers.SerInfoMapper;
import com.mylive.service.SerInfoService;
import com.mylive.utils.StringTools;
import org.springframework.transaction.annotation.Transactional;

import static com.mylive.entity.constants.Constants.*;


/**
 * 用户信息 业务接口实现
 */
@Service("serInfoService")
public class SerInfoServiceImpl implements SerInfoService {

	@Resource
	private SerInfoMapper<SerInfo, SerInfoQuery> serInfoMapper;
	@Resource
	private RedisComponent redisComponent;
	@Resource
	private UserFocusMapper<UserFocus, UserFocusQuery> userFocusMapper;
    @Autowired
    private VideoInfoMapper videoInfoMapper;

	/**
	 * 根据条件查询列表
	 */
	@Override
	public List<SerInfo> findListByParam(SerInfoQuery param) {
		return this.serInfoMapper.selectList(param);
	}

	/**
	 * 根据条件查询列表
	 */
	@Override
	public Integer findCountByParam(SerInfoQuery param) {
		return this.serInfoMapper.selectCount(param);
	}

	/**
	 * 分页查询方法
	 */
	@Override
	public PaginationResultVO<SerInfo> findListByPage(SerInfoQuery param) {
		int count = this.findCountByParam(param);
		int pageSize = param.getPageSize() == null ? PageSize.SIZE15.getSize() : param.getPageSize();

		SimplePage page = new SimplePage(param.getPageNo(), count, pageSize);
		param.setSimplePage(page);
		List<SerInfo> list = this.findListByParam(param);
		PaginationResultVO<SerInfo> result = new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	 */
	@Override
	public Integer add(SerInfo bean) {
		return this.serInfoMapper.insert(bean);
	}

	/**
	 * 批量新增
	 */
	@Override
	public Integer addBatch(List<SerInfo> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.serInfoMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或者修改
	 */
	@Override
	public Integer addOrUpdateBatch(List<SerInfo> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.serInfoMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 多条件更新
	 */
	@Override
	public Integer updateByParam(SerInfo bean, SerInfoQuery param) {
		StringTools.checkParam(param);
		return this.serInfoMapper.updateByParam(bean, param);
	}

	/**
	 * 多条件删除
	 */
	@Override
	public Integer deleteByParam(SerInfoQuery param) {
		StringTools.checkParam(param);
		return this.serInfoMapper.deleteByParam(param);
	}

	/**
	 * 根据UserId获取对象
	 */
	@Override
	public SerInfo getSerInfoByUserId(String userId) {
		return this.serInfoMapper.selectByUserId(userId);
	}

	/**
	 * 根据UserId修改
	 */
	@Override
	public Integer updateSerInfoByUserId(SerInfo bean, String userId) {
		return this.serInfoMapper.updateByUserId(bean, userId);
	}

	/**
	 * 根据UserId删除
	 */
	@Override
	public Integer deleteSerInfoByUserId(String userId) {
		return this.serInfoMapper.deleteByUserId(userId);
	}

	/**
	 * 根据Email获取对象
	 */
	@Override
	public SerInfo getSerInfoByEmail(String email) {
		return this.serInfoMapper.selectByEmail(email);
	}

	/**
	 * 根据Email修改
	 */
	@Override
	public Integer updateSerInfoByEmail(SerInfo bean, String email) {
		return this.serInfoMapper.updateByEmail(bean, email);
	}

	/**
	 * 根据Email删除
	 */
	@Override
	public Integer deleteSerInfoByEmail(String email) {
		return this.serInfoMapper.deleteByEmail(email);
	}

	/**
	 * 根据NickName获取对象
	 */
	@Override
	public SerInfo getSerInfoByNickName(String nickName) {
		return this.serInfoMapper.selectByNickName(nickName);
	}

	/**
	 * 根据NickName修改
	 */
	@Override
	public Integer updateSerInfoByNickName(SerInfo bean, String nickName) {
		return this.serInfoMapper.updateByNickName(bean, nickName);
	}

	/**
	 * 根据NickName删除
	 */
	@Override
	public Integer deleteSerInfoByNickName(String nickName) {
		return this.serInfoMapper.deleteByNickName(nickName);
	}

	/**
	 * 注册错误写法
	 */
//    @Override
//    public void register(String email, String nickName, String registerPassword) {
//		SerInfo serInfo = this.serInfoMapper.selectByEmail(email);
//		if (serInfo != null){
//			SerInfo serInfoUser = this.serInfoMapper.selectByNickName(nickName);
//			if (serInfoUser != null){
//				SerInfo serInfoU = new SerInfo();
//				String userId = StringTools.getRandomNumber(LENGTH_TEN);
//				serInfo.setUserId(userId);
//				serInfo.setNickName(nickName);
//				serInfo.setPassword(StringTools.encodeByMd5(registerPassword));
//				serInfo.setJoinTime(new Date());
//				serInfo.setStatus(UserStatusEnum.ENABLE.getStatus());
//				serInfo.setSex(SexStatysEnum.UNKNOWN.getType());
//				serInfo.setTheme(ONE);
//				this.serInfoMapper.insert(serInfo);
//
//				return true;
//			}else {
//				return false ;
//			}
//		}else{
//			return false;
//		}
//    }

	@Override
    public void register(String email, String nickName, String registerPassword){

		SerInfo serInfo = this.serInfoMapper.selectByEmail(email);
		if (serInfo != null){
			throw  new BusinessException("邮箱已存在");
		}
		SerInfo serInfoUser = this.serInfoMapper.selectByNickName(nickName);
		if (serInfoUser != null){
			throw  new BusinessException("昵称已存在");
		}
		SerInfo serInfoU = new SerInfo();
				String userId = StringTools.getRandomNumber(LENGTH_TEN);
				serInfoU.setUserId(userId);
				serInfoU.setEmail(email);
				serInfoU.setNickName(nickName);
				serInfoU.setPassword(StringTools.encodeByMd5(registerPassword));
				serInfoU.setJoinTime(new Date());
				serInfoU.setStatus(UserStatusEnum.ENABLE.getStatus());
				serInfoU.setSex(SexStatysEnum.UNKNOWN.getType());
				serInfoU.setTheme(ONE);
				SysSettingDto sysSettingDto = redisComponent.getSysSetting();
		        serInfoU.setCurrentCoinCount(sysSettingDto.getRegisterCoinCount());
				serInfoU.setTotalCoinCount(sysSettingDto.getRegisterCoinCount());
				this.serInfoMapper.insert(serInfoU);
	}

	/**
	 * 登录
	 */
	@Override
	public TokenUserInfoDto login(String email, String password, String ip) {
		SerInfo serInfo = this.serInfoMapper.selectByEmail(email);
		if (serInfo == null || !serInfo.getPassword().equals(password)){
			throw new BusinessException("账号或密码错误");
		}
		if (serInfo.getStatus() == UserStatusEnum.DISABLE.getStatus()){
			throw new BusinessException("账号被禁用");
		}

		SerInfo updateInfo = new SerInfo();
		updateInfo.setLastLoginTime(new Date());
		updateInfo.setLastLoginIp(ip);
		this.serInfoMapper.updateByUserId(updateInfo, serInfo.getUserId());

		TokenUserInfoDto tokenUserInfoDto = CopyTools.copy(serInfo, TokenUserInfoDto.class);

		redisComponent.saveToken(tokenUserInfoDto);
		return tokenUserInfoDto;
	}

    @Override
    public SerInfo getUserDetailInfo(String currentUserId, String userId) {
		SerInfo userInfo = getSerInfoByUserId(userId);

		if (null==userInfo){
			throw new BusinessException(ResponseCodeEnum.CODE_404);
		}
		CountInfoDto countInfoDto = videoInfoMapper.selectSumCountInfo(userId);
		CopyTools.copyProperties(countInfoDto,userInfo);

		Integer fansCount = userFocusMapper.selectFansCount(userId);
		Integer focusCount = userFocusMapper.selectFocusCount(userId);
		userInfo.setFansCount(fansCount);
		userInfo.setFocusCount(focusCount);

		if (currentUserId==null){
			userInfo.setHaveFocus(false);
		}else {
			UserFocus userFocus = userFocusMapper.selectByUserIdAndFocusUserId(currentUserId, userId);
			userInfo.setHaveFocus(userFocus==null?false:true);
		}
        return userInfo;
    }

	@Override
	@Transactional
	public void updateUserInfo(SerInfo serInfo, TokenUserInfoDto tokenUserInfoDto) {
		SerInfo dbUserInfo = serInfoMapper.selectByUserId(tokenUserInfoDto.getUserId());
		if (!dbUserInfo.getNickName().equals(serInfo.getNickName())&&dbUserInfo.getCurrentCoinCount()< LENGTH_THREE){
			throw new BusinessException("修改昵称需要3个硬币");
		}
		if (!dbUserInfo.getNickName().equals(serInfo.getNickName())){
			Integer count = this.serInfoMapper.updateCoinCountInfo(serInfo.getUserId(), -LENGTH_THREE);
			if (count==0){
				throw new BusinessException("修改昵称需要3个硬币");
			}
		}
		serInfoMapper.updateByUserId(serInfo, serInfo.getUserId());

		Boolean updateTokenInfo = false;
		if (!serInfo.getAvatar().equals(tokenUserInfoDto.getUserId())){
			tokenUserInfoDto.setAvatar(serInfo.getAvatar());
			updateTokenInfo = true;
		}
		if (!serInfo.getNickName().equals(tokenUserInfoDto.getNickName())){
			tokenUserInfoDto.setNickName(serInfo.getNickName());
			updateTokenInfo = true;
		}
		if (updateTokenInfo){
			redisComponent.updateTokenInfo(tokenUserInfoDto);
		}
	}

    @Override
    public UserCountInfoDto getUserCountInfo(String userId) {
		SerInfo serInfo = getSerInfoByUserId(userId);
		Integer fansCount = userFocusMapper.selectFansCount(userId);
		Integer focusCount = userFocusMapper.selectFocusCount(userId);
		UserCountInfoDto userCountInfoDto = new UserCountInfoDto();
		userCountInfoDto.setFansCount(fansCount);
		userCountInfoDto.setFocusCount(focusCount);
		userCountInfoDto.setCurrentCoinCount(serInfo.getCurrentCoinCount());
        return userCountInfoDto;
    }

    @Override
    public void changeStatus(String userId, Integer status) {
		SerInfo  serInfo = new SerInfo();
		 serInfo.setStatus(status);
		  serInfoMapper.updateByUserId(serInfo,userId);
    }
}