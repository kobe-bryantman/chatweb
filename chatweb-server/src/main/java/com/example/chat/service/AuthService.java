// 文件：chatweb-server/src/main/java/com/example/chat/service/AuthService.java
// 作用：认证（注册/登录/获取当前用户）业务接口。
package com.example.chat.service;

import com.example.chat.dto.LoginDTO;
import com.example.chat.dto.RegisterDTO;
import com.example.chat.vo.LoginVO;
import com.example.chat.vo.UserVO;

public interface AuthService {

    /** 注册：创建用户 + 默认歌单，成功后直接返回 token（免二次登录） */
    LoginVO register(RegisterDTO dto);

    /** 登录：校验账号密码，返回 token */
    LoginVO login(LoginDTO dto);

    /** 获取当前登录用户信息 */
    UserVO me(Long userId);
}
