// 文件：chatweb-server/src/main/java/com/example/chat/dto/LoginDTO.java
// 作用：登录接口的入参对象。
package com.example.chat.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class LoginDTO {

    @NotBlank(message = "账号不能为空")
    private String account;

    @NotBlank(message = "密码不能为空")
    private String password;
}
