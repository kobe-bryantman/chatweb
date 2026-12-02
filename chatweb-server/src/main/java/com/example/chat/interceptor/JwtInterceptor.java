// ============================================================================
// 文件：chatweb-server/src/main/java/com/example/chat/interceptor/JwtInterceptor.java
// 作用：登录拦截器——所有 /api/** 请求进来时先检查是否带了有效 token。
// ----------------------------------------------------------------------------
// 技术栈说明（通俗版）：
//   拦截器（HandlerInterceptor）是 Spring MVC 提供的"关卡"机制：
//     请求到达 Controller 之前，会先经过这里；处理完还会经过 afterCompletion。
//   它就像小区门卫：没带门禁卡（token）的一律拦在门口。
//
//   鉴权的数据流：
//     前端在 axios 拦截器里给每个请求加上请求头 Authorization: Bearer <token>
//     -> 后端 JwtInterceptor.preHandle 取出该头 -> 调用 JwtUtil.parseUserId 验签
//     -> 成功则把 userId 放进 UserContext（ThreadLocal），放行
//     -> 失败则直接写回 {"code":4001,"msg":"请先登录"}，不再进入 Controller。
//
//   为什么用拦截器而不是过滤器？
//     两者都能做鉴权；拦截器是 Spring MVC 层的组件，能方便地注入 Spring Bean（如 JwtUtil），
//     对本项目更简单直接。
// ============================================================================
package com.example.chat.interceptor;

import com.example.chat.common.Result;
import com.example.chat.common.ResultCode;
import com.example.chat.util.JwtUtil;
import com.example.chat.util.UserContext;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Slf4j
@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    /** 用于把错误对象转成 JSON 字符串写回响应 */
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 前端请求头里的 Authorization，形如 "Bearer xxxx"
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            return reject(response);
        }
        String token = header.substring(7); // 去掉 "Bearer " 前缀，剩下纯 token
        try {
            // 验签并解析出 userId
            Long userId = jwtUtil.parseUserId(token);
            // 把 userId 存进 ThreadLocal，后续 Controller/Service 都能拿到
            UserContext.setUserId(userId);
            return true; // 放行
        } catch (Exception e) {
            // token 被篡改 / 已过期 / 格式错误，都按"未登录"处理
            log.warn("token 校验失败: {}", e.getMessage());
            return reject(response);
        }
    }

    /**
     * 请求处理完成后执行：无论成功还是异常，都清理 ThreadLocal，
     * 防止内存泄漏，以及线程复用导致下一个请求读到上一个请求的 userId（串号）。
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.remove();
    }

    /**
     * 拒绝请求：写回统一 JSON，code=4001。注意保持 HTTP 状态码 200（项目统一约定）。
     */
    private boolean reject(HttpServletResponse response) throws Exception {
        response.setContentType("application/json;charset=UTF-8");
        Result<Void> result = Result.fail(ResultCode.UNAUTHORIZED, "请先登录");
        response.getWriter().write(objectMapper.writeValueAsString(result));
        return false; // 返回 false 表示不放行
    }
}
