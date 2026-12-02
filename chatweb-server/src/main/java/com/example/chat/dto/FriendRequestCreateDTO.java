// 文件：chatweb-server/src/main/java/com/example/chat/dto/FriendRequestCreateDTO.java
// 作用：发起好友申请的入参对象。
package com.example.chat.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Data
public class FriendRequestCreateDTO {

    @NotNull(message = "请指定要添加的用户")
    private Long toUserId;

    @Size(max = 100, message = "验证消息最多100字")
    private String message;
}
