// ============================================================================
// 文件：chatweb-server/src/main/java/com/example/chat/controller/AuthController.java
// 作用：认证接口（注册/登录/获取当前用户）。
// ----------------------------------------------------------------------------
// 技术栈说明（通俗版）：
//   Controller 是"入口层"，负责接收 HTTP 请求、调用 Service、返回结果。
//   @RestController = @Controller + @ResponseBody，表示方法的返回值直接写成 JSON 响应体。
//   @RequestMapping("/api/auth") 给本类所有接口加统一前缀。
//   @PostMapping/@GetMapping 对应 HTTP 的 POST/GET 方法。
//
//   数据流（以注册为例）：
//   浏览器 POST /api/auth/register，请求体是 JSON
//   -> @RequestBody 把 JSON 反序列化成 RegisterDTO（@Valid 触发参数校验）
//   -> 调 authService.register 完成业务 -> 返回 Result<LoginVO>
//   -> Jackson 把 Result 序列化成 JSON 字符串 -> 通过 HTTP 响应返回给前端。
// ============================================================================
package com.example.chat.controller;

import com.example.chat.common.Result;
import com.example.chat.dto.LoginDTO;
import com.example.chat.dto.RegisterDTO;
import com.example.chat.service.AuthService;
import com.example.chat.util.UserContext;
import com.example.chat.vo.LoginVO;
import com.example.chat.vo.UserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    /** 注册（无需登录，拦截器已放行） */
    @PostMapping("/register")
    public Result<LoginVO> register(@Valid @RequestBody RegisterDTO dto) {
        return Result.ok(authService.register(dto));
    }

    /** 登录（无需登录） */
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return Result.ok(authService.login(dto));
    }

    /** 获取当前登录用户信息（userId 从拦截器写入的 ThreadLocal 取，不信任前端传参） */
    @GetMapping("/me")
    public Result<UserVO> me() {
        return Result.ok(authService.me(UserContext.getUserId()));
    }
}
