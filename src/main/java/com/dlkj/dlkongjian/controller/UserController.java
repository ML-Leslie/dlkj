package com.dlkj.dlkongjian.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.dlkj.dlkongjian.dto.LoginFormDTO;
import com.dlkj.dlkongjian.dto.Result;
import com.dlkj.dlkongjian.service.IUserService;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;


/**
 * 用户相关接口
 */
@Slf4j
@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private IUserService userService;

    /**
     * 发送手机验证码
     */
    @PostMapping("code")
    public Result sendCode(@RequestParam("phone") String phone) {
        return userService.sendCode(phone);
    }

    /**
     * 登录功能
     * @param loginForm 包含手机号、验证码或密码的登录表单数据
     */
    @PostMapping("/login")
    public Result login(@RequestBody LoginFormDTO loginForm) {
        return userService.login(loginForm);
    }

    /**
     * 刷新 Access Token
     * @param refreshToken
     * @return
     */
    @PostMapping("/reflash")
    public Result refreshToken(@RequestHeader("refresh_token") String refreshToken) {
        return userService.reflashToken(refreshToken);
    }
}
    


