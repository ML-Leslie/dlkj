package com.dlkj.dlkongjian.utils;

/**
 * 正则表达式工具类
 */
public class RegexUtils {
    public static final String PHONE_REGEX = "^1[3-9]\\d{9}$";
    public static boolean isPhoneValid(String phone) {
        return phone != null && phone.matches(PHONE_REGEX);
    }
}
