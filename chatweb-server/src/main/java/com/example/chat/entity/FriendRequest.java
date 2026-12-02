// ============================================================================
// 文件：chatweb-server/src/main/java/com/example/chat/entity/FriendRequest.java
// 作用：好友申请实体，对应表 t_friend_request。
// ----------------------------------------------------------------------------
// 说明：from 发起申请 -> to 同意(1)/拒绝(2)。status=0 表示待处理。
// ============================================================================
package com.example.chat.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_friend_request")
public class FriendRequest {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long fromUserId;   // 发起申请的人

    private Long toUserId;     // 收到申请的人

    private String message;    // 验证消息

    private Integer status;    // 0待处理 1已同意 2已拒绝

    private LocalDateTime createdAt;   // 申请时间

    private LocalDateTime handledAt;   // 处理时间
}
