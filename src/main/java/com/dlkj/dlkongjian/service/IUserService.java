package com.dlkj.dlkongjian.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dlkj.dlkongjian.dto.LoginFormDTO;
import com.dlkj.dlkongjian.dto.Result;
import com.dlkj.dlkongjian.entity.User;


/**
 * 平台用户服务接口
 */
public interface IUserService extends IService<User> {

    Result login(LoginFormDTO loginForm);

    Result sendCode(String phone);

    Result reflashToken(String refreshToken);

    
}
