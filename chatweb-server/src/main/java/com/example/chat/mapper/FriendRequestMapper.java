// 文件：chatweb-server/src/main/java/com/example/chat/mapper/FriendRequestMapper.java
// 作用：好友申请表 Mapper。查询条件用 MyBatis-Plus 的 LambdaQueryWrapper 在 Service 里拼。
package com.example.chat.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.chat.entity.FriendRequest;

public interface FriendRequestMapper extends BaseMapper<FriendRequest> {
}
