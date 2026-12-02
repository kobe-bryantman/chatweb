// 文件：chatweb-server/src/main/java/com/example/chat/vo/LoginVO.java
// 作用：登录/注册成功后返回的对象：token + 用户信息。
//   前端拿到 token 存 localStorage，拿到 user 显示头像昵称。
package com.example.chat.vo;

import lombok.Data;

@Data
public class LoginVO {

    private String token;      // JWT 令牌
    private UserVO user;       // 用户基础信息
}
