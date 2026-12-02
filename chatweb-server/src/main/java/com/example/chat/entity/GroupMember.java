// ============================================================================
// 文件：chatweb-server/src/main/java/com/example/chat/entity/GroupMember.java
// 作用：群成员实体，对应表 t_group_member。记录"谁在哪个群、什么角色"。
// ============================================================================
package com.example.chat.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_group_member")
public class GroupMember {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long groupId;      // 群ID

    private Long userId;       // 成员用户ID

    private String role;       // owner 群主 / member 普通成员

    private LocalDateTime joinedAt;    // 入群时间
}
