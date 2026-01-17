package com.mylive.web.controller;

import java.util.HashMap;
import java.util.Map;

import com.mylive.component.RedisComponent;
import com.mylive.entity.dto.TokenUserInfoDto;
import com.mylive.entity.dto.UserCountInfoDto;
import com.mylive.entity.enums.ResponseCodeEnum;
import com.mylive.entity.vo.ResponseVO;
import com.mylive.exception.BusinessException;
import com.mylive.service.SerInfoService;
import com.mylive.utils.StringTools;
import com.mylive.web.annotation.GlobalInterceptor;
import com.wf.captcha.SpecCaptcha;
import org.apache.el.parser.Token;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

import static com.mylive.entity.constants.Constants.*;

/**
 * 用户信息 Controller
 */
@RestController
@RequestMapping("/account")
@Validated
public class AccountController extends ABaseController{

	@Resource
	private SerInfoService serInfoService;

	@Resource
	private RedisComponent redisComponent;

	@RequestMapping("/checkCode")
	public ResponseVO checkCode(){
		SpecCaptcha captcha = new SpecCaptcha(100, 42, 1);
		String code = captcha.text();
		String checkCodeKey= redisComponent.saveCheckCode(code);
		String CheckCodebase64 = captcha.toBase64();
		Map<String ,String> map = new HashMap();
		map.put("checkCodeKey", checkCodeKey);
		map.put("checkCode", CheckCodebase64);
		ResponseVO vo = getSuccessResponseVO(map);
		return getSuccessResponseVO(map);
	}

	@RequestMapping("/register")
	public ResponseVO register(HttpServletRequest request,
			@NotEmpty @Email @Size(max = 150) String email,
							   @NotEmpty @Size(max = 20) String nickName,
							   @NotEmpty @Pattern(regexp = REGEX_PASSWORD) String registerPassword,
							   @NotEmpty String checkCodeKey ,
							   @NotEmpty String checkCode){
		try {
			if (!checkCode.equalsIgnoreCase(redisComponent.getCheckCode(checkCodeKey))){
					throw new BusinessException(ResponseCodeEnum.CODE_601.getCode(), "验证码错误");
			}
			serInfoService.register(email, nickName, registerPassword);
			return getSuccessResponseVO(null);
		} finally {
		redisComponent.cleanCheckCode( checkCodeKey);
			Cookie[] cookies = request.getCookies();
			if (cookies != null){String token = null;
				for (Cookie cookie : cookies){
					if (cookie.getName().equals(TOKEN_KEY)){
						token = cookie.getValue();
						break;
					}
				}
				if (!StringTools.isEmpty( token)){
					redisComponent.cleanToken(token);
				}
			}
		}
	}


	@RequestMapping("/login")
	public ResponseVO login(@NotEmpty @Email @Size(max = 150) String email,
							@NotEmpty  String password,
							@NotEmpty String checkCodeKey ,
							@NotEmpty String checkCode,
							HttpServletResponse response){
		try {
			if (!checkCode.equalsIgnoreCase(redisComponent.getCheckCode(checkCodeKey))){
				throw new BusinessException(ResponseCodeEnum.CODE_601.getCode(), "验证码错误");
			}
			String ip = getIpAddr();
			TokenUserInfoDto tokenUserInfoDto = serInfoService.login(email, password, ip);

			savetoken2Cookie(response, tokenUserInfoDto.getToken());


			return getSuccessResponseVO(tokenUserInfoDto);
		} finally {
			redisComponent.cleanCheckCode( checkCodeKey);
		}
	}


	@RequestMapping("/autoLogin")
	public ResponseVO autoLogin(HttpServletResponse response){
		TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
		if (tokenUserInfoDto == null){
			//长时间没登陆
			return getSuccessResponseVO(null);
		}
		if (Long.parseLong(tokenUserInfoDto.getExpireAt()) - System.currentTimeMillis()< REDIS_KEY_EXPIRES_ONE_DAY){
			redisComponent.saveToken(tokenUserInfoDto);
			savetoken2Cookie(response, tokenUserInfoDto.getToken());
		}
		savetoken2Cookie(response, tokenUserInfoDto.getToken());
		return getSuccessResponseVO(tokenUserInfoDto);
	}

	@RequestMapping("/logout")
	public ResponseVO logout(HttpServletResponse response){
		cleanCookie( response);
		return getSuccessResponseVO(null);
	}

	@RequestMapping("/getUserCountInfo")
	public ResponseVO getUserCountInfo(){
		TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
		UserCountInfoDto userCountInfoDto = serInfoService.getUserCountInfo(tokenUserInfoDto.getUserId());
		return getSuccessResponseVO(userCountInfoDto);
	}
}