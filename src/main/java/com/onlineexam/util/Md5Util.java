package com.onlineexam.util;

import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;

/**
 * MD5 加密工具
 * 密码单向加密存储：登录时把输入密码算成 MD5，与数据库里的 MD5 比较
 */
public class Md5Util {

    public static String encrypt(String text) {
        return DigestUtils.md5DigestAsHex(text.getBytes(StandardCharsets.UTF_8));      // MD5是简单方案，生产环境更推荐BCrypt
    }
}
