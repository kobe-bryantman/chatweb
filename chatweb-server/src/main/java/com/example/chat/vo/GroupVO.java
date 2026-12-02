// 文件：chatweb-server/src/main/java/com/example/chat/vo/GroupVO.java
// 作用：群列表项。
package com.example.chat.vo;

import lombok.Data;

@Data
public class GroupVO {

    private Long id;
    private String name;
    private Long ownerId;
    private Integer memberCount;   // 群成员人数
}
