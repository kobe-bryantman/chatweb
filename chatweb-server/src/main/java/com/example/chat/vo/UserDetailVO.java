// 文件：chatweb-server/src/main/java/com/example/chat/vo/UserDetailVO.java
// 作用：查看某用户资料时返回的对象，在基础信息上多了"关系状态"。
//   isFriend      = 当前登录用户是否已是对方好友
//   requestPending= 当前登录用户是否已向对方发过待处理的好友申请
// 前端根据这两个字段决定按钮显示"发消息 / 加好友 / 已申请"。
package com.example.chat.vo;

import lombok.Data;

@Data
public class UserDetailVO {

    private Long id;
    private String account;
    private String nickname;
    private String avatar;
    private Integer gender;
    private String intro;

    private Boolean isFriend;        // 是否好友
    private Boolean requestPending;  // 是否有待处理申请
}
