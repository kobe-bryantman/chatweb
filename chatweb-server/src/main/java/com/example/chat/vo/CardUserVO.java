// 文件：chatweb-server/src/main/java/com/example/chat/vo/CardUserVO.java
// 作用：消息里内嵌的"好友名片"数据（被推荐用户）。
package com.example.chat.vo;

import lombok.Data;

@Data
public class CardUserVO {

    private Long id;
    private String account;
    private String nickname;
    private String avatar;
}
