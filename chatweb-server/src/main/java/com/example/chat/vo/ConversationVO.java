// 文件：chatweb-server/src/main/java/com/example/chat/vo/ConversationVO.java
// 作用：会话列表项（左侧聊天列表里的一行）。
// ----------------------------------------------------------------------------
// 说明：
//   chatType=1 私聊：targetId=对方用户ID，name/avatar=对方昵称/头像
//   chatType=2 群聊：targetId=群ID，name=群名，memberCount=群人数
//   lastContent=最后一条消息的摘要，unread=未读数。
package com.example.chat.vo;

import lombok.Data;

@Data
public class ConversationVO {

    private Integer chatType;      // 1私聊 2群聊
    private Long targetId;         // 私聊=对方用户ID；群聊=群ID
    private String name;           // 显示名称
    private String avatar;         // 私聊头像（群聊为空，前端用默认图标）
    private String lastContent;    // 最后一条消息摘要
    private String lastTime;       // 最后一条消息时间（已格式化字符串）
    private Integer unread;        // 未读数
    private Integer memberCount;   // 仅群聊有值
}
