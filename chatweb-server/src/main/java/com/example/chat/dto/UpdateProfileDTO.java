// 文件：chatweb-server/src/main/java/com/example/chat/dto/UpdateProfileDTO.java
// 作用：编辑个人资料接口的入参对象（昵称/介绍/性别，账号不可改）。
package com.example.chat.dto;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Data
public class UpdateProfileDTO {

    @NotBlank(message = "昵称不能为空")
    @Size(min = 1, max = 20, message = "昵称长度需在1-20字之间")
    private String nickname;

    @Size(max = 200, message = "个人介绍最多200字")
    private String intro;

    @NotNull(message = "请选择性别")
    @Min(value = 0, message = "性别不合法")
    @Max(value = 2, message = "性别不合法")
    private Integer gender;
}
