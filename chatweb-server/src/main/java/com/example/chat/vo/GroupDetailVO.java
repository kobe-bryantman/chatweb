// 文件：chatweb-server/src/main/java/com/example/chat/vo/GroupDetailVO.java
// 作用：群详情（群基本信息 + 成员列表）。
package com.example.chat.vo;

import lombok.Data;

import java.util.List;

@Data
public class GroupDetailVO {

    private Long id;
    private String name;
    private Long ownerId;
    private List<GroupMemberVO> members;
}
