// ============================================================================
// 文件：chatweb-server/src/main/java/com/example/chat/util/JwtUtil.java
// 作用：JWT 令牌的"签发"与"解析"工具类，负责登录态的生成和校验。
// ----------------------------------------------------------------------------
// 技术栈说明（通俗版）：
//   JWT（JSON Web Token）是什么？
//     本质是一串"带签名的字符串"，由三段组成（用 . 分隔）：
//       header.payload.signature
//     - header：说明用什么算法签名（这里 HS256）
//     - payload：存放我们想放的数据（这里只放 userId），注意它不是加密的，只是 base64 编码，
//                所以【绝不能放密码等敏感信息】
//     - signature：用密钥对前两段算出来的签名，别人没有密钥就无法伪造
//
//   登录流程（数据怎么流）：
//     1) 用户登录成功 -> 后端调用 generateToken(userId) 生成 token 字符串 -> 返回给前端；
//     2) 前端把 token 存到 localStorage -> 之后每次请求放到请求头 Authorization 里；
//     3) 后端拦截器取出 token -> 调用 parseUserId(token) 验签并解析出 userId；
//     4) 因为签名校验过了，我们能确信"这个 token 是我们自己签发的、没被篡改"。
//
//   为什么选 JWT 而不是 Session？
//     Session 需要服务器保存会话状态；JWT 是无状态的，服务器不用存任何东西，
//     靠验签就能确认身份，对前后端分离（前端 5173、后端 8080 跨域/跨服务）非常友好。
// ============================================================================
package com.example.chat.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {

    /** 签名密钥，从 application.yml 的 jwt.secret 读取 */
    @Value("${jwt.secret}")
    private String secret;

    /** token 有效期天数，从 application.yml 的 jwt.expire-days 读取 */
    @Value("${jwt.expire-days}")
    private int expireDays;

    /**
     * 把密钥字符串转成 jjwt 需要的 SecretKey 对象。
     * 注意：HS256 算法要求密钥至少 32 字节（256 位），否则抛 WeakKeyException。
     */
    private SecretKey key() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 签发 token：把 userId 塞进 payload 的 subject 字段，设好过期时间，用密钥签名。
     */
    public String generateToken(Long userId) {
        Date now = new Date();
        Date expire = new Date(now.getTime() + expireDays * 24L * 3600L * 1000L);
        return Jwts.builder()
                .setSubject(String.valueOf(userId))   // 存放"你是谁"
                .setIssuedAt(now)                     // 签发时间
                .setExpiration(expire)                // 过期时间
                .signWith(key(), SignatureAlgorithm.HS256) // 用 HS256 签名
                .compact();                           // 拼成最终字符串
    }

    /**
     * 解析并校验 token，取出 userId。
     * 如果 token 被篡改或已过期，parseClaimsJws 会抛异常，由调用方（拦截器）捕获处理。
     */
    public Long parseUserId(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(key())                 // 用同一个密钥验签
                .build()
                .parseClaimsJws(token)                // 校验签名 + 过期时间
                .getBody();
        return Long.valueOf(claims.getSubject());     // 取出之前放进去的 userId
    }
}
