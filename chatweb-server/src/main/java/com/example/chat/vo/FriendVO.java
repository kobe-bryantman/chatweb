// 文件：chatweb-server/src/main/java/com/example/chat/vo/FriendVO.java
// 作用：好友列表项。注意：这里的 id 是"好友的用户ID"，不是好友关系表主键。
//   因为前端展示和点击好友时要的是"这个用户"的信息，所以直接用对方用户ID。
package com.example.chat.vo;

import lombok.Data;

@Data
public class FriendVO {

    private Long id;          // 好友的用户ID
    private String account;
    private String nickname;
    private String avatar;
    private Integer gender;
    private String intro;
}
