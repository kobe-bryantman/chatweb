// 文件：chatweb-server/src/main/java/com/example/chat/vo/PollResultVO.java
// 作用：轮询接口 /api/messages/poll 一次性返回的数据包。
// ----------------------------------------------------------------------------
// 说明：前端每 2 秒轮询一次，拿到的这一个对象里包含：
//   latestId             = 本次最新消息ID，前端用它作为下次轮询的 afterId
//   messages             = 我关心的新消息列表
//   conversations        = 我的完整会话列表（含未读数）
//   pendingFriendRequests= 待处理好友申请数（用于通讯录红点）
// 这样一次请求就能刷新"新消息 + 会话列表 + 好友红点"，减少请求次数。
package com.example.chat.vo;

import lombok.Data;

import java.util.List;

@Data
public class PollResultVO {

    private Long latestId;
    private List<MessageVO> messages;
    private List<ConversationVO> conversations;
    private Integer pendingFriendRequests;
}
