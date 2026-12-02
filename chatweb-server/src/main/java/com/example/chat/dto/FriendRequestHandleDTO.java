// 文件：chatweb-server/src/main/java/com/example/chat/dto/FriendRequestHandleDTO.java
// 作用：处理好友申请（同意/拒绝）的入参对象。
package com.example.chat.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class FriendRequestHandleDTO {

    @NotBlank(message = "操作不能为空")
    private String action;   // 取值：agree 同意 / reject 拒绝
}
