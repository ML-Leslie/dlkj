package com.dlkj.dlkongjian.service.impl;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dlkj.dlkongjian.dto.LoginFormDTO;
import com.dlkj.dlkongjian.dto.Result;
import com.dlkj.dlkongjian.dto.UserDTO;
import com.dlkj.dlkongjian.entity.User;
import com.dlkj.dlkongjian.mapper.UserMapper;
import com.dlkj.dlkongjian.service.IUserService;
import com.dlkj.dlkongjian.utils.JwtUtils;
import com.dlkj.dlkongjian.utils.RedisConstants;
import com.dlkj.dlkongjian.utils.RegexUtils;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService  {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    

    @Override
    public Result login(LoginFormDTO loginForm) {
        String phone = loginForm.getPhone();
        String code = loginForm.getCode();
        // 校验手机号
        if (!RegexUtils.isPhoneValid(phone)) {
            return Result.fail("手机号格式不正确");
        }
        // 校验验证码
        String cachedCode = stringRedisTemplate.opsForValue().get(RedisConstants.LOGIN_CODE_KEY + phone);
        if (cachedCode == null || !cachedCode.equals(code)) {
            return Result.fail("验证码错误");
        }
        // 验证成功，删除验证码
        stringRedisTemplate.delete(RedisConstants.LOGIN_CODE_KEY + phone);
        // 查询用户信息
        User user = query().eq("phone", phone).one();
        if (user == null) {
            // 创建新用户
            user = createUserWithPhone(phone);
        }
        Map<String, String> tokenMap = buildTokenMap(user);
        return Result.ok(tokenMap);
    }

    /**
     * 根据手机号创建新用户
     * @param phone
     * @return
     */
    private User createUserWithPhone(String phone) {
        User user = new User();
        user.setPhone(phone);
        user.setNickName("用户" + RandomUtil.randomString(10));
        save(user);
        return user;
    }
    
    /**
     * 构建 Token Map
     * @param user
     * @return
     */
    private Map<String,String> buildTokenMap(User user) {
        UserDTO userDTO = BeanUtil.copyProperties(user, UserDTO.class);
        Map<String, Object> claims = BeanUtil.beanToMap(userDTO);
        String accessToken = JwtUtils.generateAccessToken(claims);
        String refreshToken = JwtUtils.generateRefreshToken(userDTO.getId());
        Map<String, String> tokenMap = new HashMap<>();
        tokenMap.put("accessToken", accessToken);
        tokenMap.put("refreshToken", refreshToken);
        return tokenMap;
    }


    
    @Override
    public Result sendCode(String phone) {
        // 校验手机号
         if (!RegexUtils.isPhoneValid(phone)) {
            return Result.fail("手机号格式不正确");
        }
        // 生成验证码
        String code = RandomUtil.randomNumbers(6);
        log.info("发送短信验证码成功，验证码：{}", code);
        // 保存验证码到redis
        stringRedisTemplate.opsForValue().set(RedisConstants.LOGIN_CODE_KEY + phone, code, RedisConstants.LOGIN_CODE_TTL, TimeUnit.MINUTES);
        // 返回结果
        return Result.ok();
    }

    @Override
    public Result reflashToken(String refreshToken) {
        if (StrUtil.isBlank(refreshToken)) {
            return Result.fail("Refresh Token 不能为空，请重新登录");
        }

        try {
            // 验证 Refresh Token 是否有效/过期
            Claims claims = JwtUtils.parseToken(refreshToken);
            Long userId = Long.valueOf(claims.get("id").toString());

            // 根据用户 ID 重新查询数据库，获取最新用户信息
            // （防止用户在这几天内改了头像或昵称，导致新的 AccessToken 信息滞后）
            User user = getById(userId);
            if (user == null) {
                return Result.fail("用户不存在");
            }

            // 重新生成双 Token 载荷
            Map<String,String> tokenMap = buildTokenMap(user);  

            return Result.ok(tokenMap);

        } catch (ExpiredJwtException e) {
            // 如果 Refresh Token 也过期了，那就真的是太久没登录了，强制要求重新输入账号密码登录
            return Result.fail("登录身份已完全过期，请重新登录");
        } catch (Exception e) {
            return Result.fail("无效的 Refresh Token");
        }
    }
    
}
