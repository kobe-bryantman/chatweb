// 文件：chatweb-server/src/main/java/com/example/chat/dto/GroupInviteDTO.java
// 作用：邀请好友进群的入参对象。
package com.example.chat.dto;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.util.List;

@Data
public class GroupInviteDTO {

    @NotEmpty(message = "请选择要邀请的好友")
    private List<Long> userIds;
}
