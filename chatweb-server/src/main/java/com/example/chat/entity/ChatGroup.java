// 作用：群聊实体，对应表 t_chat_group。一个群聊一行。
package com.example.chat.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_chat_group")
public class ChatGroup {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;       // 群名称

    private Long ownerId;      // 群主用户ID

    private LocalDateTime createdAt;   // 建群时间
}
