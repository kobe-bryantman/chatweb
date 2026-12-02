// 文件：chatweb-server/src/main/java/com/example/chat/vo/FriendRequestVO.java
// 作用：好友申请列表项（带申请人的昵称头像，方便界面展示）。
package com.example.chat.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FriendRequestVO {

    private Long id;              // 申请记录ID
    private Long fromUserId;      // 申请人ID
    private String fromNickname;  // 申请人昵称
    private String fromAvatar;    // 申请人头像
    private String message;       // 验证消息
    private Integer status;       // 0待处理 1已同意 2已拒绝
    private LocalDateTime createdAt;  // 申请时间
}
