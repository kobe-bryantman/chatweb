// 文件：chatweb-server/src/main/java/com/example/chat/mapper/FriendMapper.java
// 作用：好友关系表 Mapper。继承 BaseMapper 后具备单表增删改查能力，无需额外方法。
package com.example.chat.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.chat.entity.Friend;

public interface FriendMapper extends BaseMapper<Friend> {
}
