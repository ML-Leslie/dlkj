package com.dlkj.dlkongjian.utils;

import org.springframework.web.servlet.HandlerInterceptor;

import com.dlkj.dlkongjian.dto.UserDTO;

import cn.hutool.core.util.StrUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class LoginInterceptor implements HandlerInterceptor{

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String token = request.getHeader("authorization");

        if (StrUtil.isNotBlank(token) && token.startsWith("Bearer ")) {
            // 截取掉前 7 个字符 ("Bearer ")
            token = token.substring(7);
        }

        if (StrUtil.isBlank(token)) {
            response.setStatus(401);
            return false;
        }

        try {
            Claims claims = JwtUtils.parseToken(token);
            UserDTO userDTO = new UserDTO();
            userDTO.setId(Long.valueOf(claims.get("id").toString()));
            userDTO.setNickName(claims.get("nickName").toString());
            userDTO.setIcon(claims.get("icon").toString());

            UserHolder.saveUser(userDTO);
            return true;
            
        } catch (ExpiredJwtException e) {
            // 如果是过期异常，明确返回 401，通知前端去刷新
            response.setStatus(401);
            return false;
        } catch (Exception e) {
            // 其他异常
            response.setStatus(401);
            return false;
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // ThreadLocal 用完用 remove 清理
        UserHolder.removeUser();
    }

}
    
