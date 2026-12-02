// 文件：chatweb-server/src/main/java/com/example/chat/dto/GroupCreateDTO.java
// 作用：创建群的入参对象。
package com.example.chat.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Size;
import java.util.List;

@Data
public class GroupCreateDTO {

    @NotBlank(message = "群名称不能为空")
    @Size(min = 1, max = 20, message = "群名称长度需在1-20字之间")
    private String name;

    @NotEmpty(message = "请至少选择一位好友")
    private List<Long> memberIds;   // 邀请的好友用户ID列表
}
