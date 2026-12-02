// ============================================================================
// 文件：chatweb-server/src/main/java/com/example/chat/entity/Friend.java
// 作用：好友关系实体，对应表 t_friend。
// ----------------------------------------------------------------------------
// 说明：好友关系是"双向存两行"——A 是 B 的好友时，(A,B) 和 (B,A) 各存一行。
//   user_id   = 关系属于谁（拥有者）
//   friend_id = 谁是他的好友
//   查"A 的好友列表"只需 where user_id = A，简单高效。
// ============================================================================
package com.example.chat.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_friend")
public class Friend {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;       // 拥有者（这行关系属于谁）

    private Long friendId;     // 好友的用户ID

    private String remark;     // 好友备注（保留字段）

    private LocalDateTime createdAt;   // 成为好友的时间
}
