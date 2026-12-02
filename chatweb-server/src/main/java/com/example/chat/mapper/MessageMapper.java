// 文件：chatweb-server/src/main/java/com/example/chat/mapper/MessageMapper.java
// 作用：消息表 Mapper。历史消息、轮询消息、未读数等查询用 Wrapper 在 Service 里实现。
package com.example.chat.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.chat.entity.Message;

public interface MessageMapper extends BaseMapper<Message> {
}
