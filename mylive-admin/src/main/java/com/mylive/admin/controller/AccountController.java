package com.mylive.admin.controller;

import com.mylive.component.RedisComponent;
import com.mylive.entity.config.AppConfig;
import com.mylive.entity.enums.ResponseCodeEnum;
import com.mylive.entity.vo.ResponseVO;
import com.mylive.exception.BusinessException;
import com.mylive.utils.StringTools;
import com.wf.captcha.SpecCaptcha;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotEmpty;
import java.util.HashMap;
import java.util.Map;

import static com.mylive.entity.constants.Constants.*;

/**
 * 用户信息 Controller
 */
@RestController
@RequestMapping("/account")
@Validated
public class AccountController extends ABaseController{

	@Resource
	private AppConfig appConfig;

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
		return getSuccessResponseVO(map);
	}



	@RequestMapping("/login")
	public ResponseVO login(HttpServletRequest request,
							@NotEmpty String account,
							@NotEmpty String password,
							@NotEmpty String checkCodeKey ,
							@NotEmpty String checkCode,
							HttpServletResponse response){
		try {
			if (!checkCode.equalsIgnoreCase(redisComponent.getCheckCode(checkCodeKey))){
				throw new BusinessException(ResponseCodeEnum.CODE_601.getCode(), "验证码错误");
			}
			if (!appConfig.getAdminAccount().equals(account)||!password.equals(StringTools.encodeByMd5(appConfig.getAdminPassword()))){
				throw new BusinessException("用户名或密码错误");
			}

			String token = redisComponent.savetoken2Cookie4admin(account);
			savetoken2Cookie(response, token);
			return getSuccessResponseVO(account);
		} finally {
			redisComponent.cleanCheckCode( checkCodeKey);
			Cookie[] cookies = request.getCookies();
			if (cookies!=null){String token = null;
				for (Cookie cookie : cookies){
					if (cookie.getName().equals(TOKEN_ADMIN_KEY)){
						token = cookie.getValue();
						break;
					}
				}
				if (!StringTools.isEmpty( token)){
					redisComponent.cleanToken4admin(token);
				}
			}

		}
	}


	@RequestMapping("/logout")
	public ResponseVO logout(HttpServletResponse response){
		cleanCookie( response);
		return getSuccessResponseVO(null);
	}
}