// ============================================================================
// 文件：chatweb-server/src/main/java/com/example/chat/vo/UserVO.java
// 作用：返回给前端的"用户信息"对象（VO = View Object，视图对象）。
// ----------------------------------------------------------------------------
// 技术栈说明（通俗版）：
//   VO 是"专门给前端看的对象"。它和 Entity 最大的区别是：
//   User（Entity）里有 password 字段，而 UserVO 里【没有 password】。
//   我们永远不把密码返回给前端，所以返回前要把 Entity 转成 VO，把敏感字段丢掉。
//   这是"数据安全"和"按需返回"的体现：数据库层和接口层用不同对象，互不污染。
// ============================================================================
package com.example.chat.vo;

import lombok.Data;

@Data
public class UserVO {

    private Long id;
    private String account;    // 账号（十位数字）
    private String nickname;   // 昵称
    private String avatar;     // 头像路径
    private Integer gender;    // 0未知 1男 2女
    private String intro;      // 个人介绍

    // 注意：这里没有 password，安全起见绝不外传
}
