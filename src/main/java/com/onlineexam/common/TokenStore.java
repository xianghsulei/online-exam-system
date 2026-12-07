package com.onlineexam.common;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Token 存储（内存版）
 * 用 UUID 模拟登录凭证：登录时生成 token 存入 Map，后续请求凭 token 识别身份
 * 生产环境一般用 Redis 存储 + JWT 方案；这里为简化用内存 Map，
 *      服务重启后 token 失效，需要重新登录
 */
@Component
public class TokenStore {

    /** token -> userId */
    private final Map<String, Long> tokenMap = new ConcurrentHashMap<>();

    /** 为用户生成一个 token 并保存，返回 token */
    public String createToken(Long userId) {
        String token = UUID.randomUUID().toString().replace("-", "");      // 去掉uuid自带的横杠
        tokenMap.put(token, userId);
        return token;
    }

    /** 根据 token 获取用户ID，token 无效或不存在返回 null */
    public Long getUserId(String token) {
        if (token == null || token.isEmpty()) {
            return null;
        }
        return tokenMap.get(token);
    }
}
