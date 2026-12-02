// 文件：chatweb-server/src/main/java/com/example/chat/service/ConversationService.java
// 作用：会话列表业务接口。
package com.example.chat.service;

import com.example.chat.vo.ConversationVO;

import java.util.List;

public interface ConversationService {

    /** 我的会话列表（按最后消息时间倒序） */
    List<ConversationVO> list(Long userId);
}
