// 文件：chatweb-server/src/main/java/com/example/chat/service/MessageService.java
// 作用：消息相关业务接口（发送/历史/轮询/已读）。
package com.example.chat.service;

import com.example.chat.dto.MessageReadDTO;
import com.example.chat.dto.MessageSendDTO;
import com.example.chat.vo.MessageVO;
import com.example.chat.vo.PollResultVO;

import java.util.List;

public interface MessageService {

    /** 发送私聊消息 */
    MessageVO sendPrivate(Long userId, MessageSendDTO dto);

    /** 发送群消息 */
    MessageVO sendGroup(Long userId, MessageSendDTO dto);

    /** 私聊历史消息（游标分页，按时间正序返回） */
    List<MessageVO> privateHistory(Long userId, Long friendId, Long lastId, Integer size);

    /** 群聊历史消息 */
    List<MessageVO> groupHistory(Long userId, Long groupId, Long lastId, Integer size);

    /** 轮询：一次拿到新消息 + 会话列表 + 好友申请数 */
    PollResultVO poll(Long userId, Long afterId);

    /** 更新已读游标 */
    void markRead(Long userId, MessageReadDTO dto);
}
