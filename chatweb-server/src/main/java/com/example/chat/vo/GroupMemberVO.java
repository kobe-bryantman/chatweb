// 文件：chatweb-server/src/main/java/com/example/chat/vo/GroupMemberVO.java
// 作用：群成员信息（含角色）。
package com.example.chat.vo;

import lombok.Data;

@Data
public class GroupMemberVO {

    private Long id;          // 用户ID
    private String nickname;
    private String avatar;
    private String role;      // owner / member
}
