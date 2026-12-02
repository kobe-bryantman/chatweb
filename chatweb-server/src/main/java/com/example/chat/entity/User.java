// ============================================================================
// 文件：chatweb-server/src/main/java/com/example/chat/entity/User.java
// 作用：用户实体类，与数据库表 t_user 一一对应。
// ----------------------------------------------------------------------------
// 技术栈说明（通俗版）：
//   "实体类（Entity）" = 数据库表在 Java 里的"镜像"。
//   表的每一列 -> 类的一个属性；一行数据 -> 一个 User 对象。
//   MyBatis-Plus 通过 @TableName 把类映射到表，通过字段名（驼峰）映射到列（下划线）。
//   这样查数据库得到的结果会自动填进 User 对象，我们操作对象就等于操作数据。
//
//   数据流：数据库 t_user 一行 -> MyBatis-Plus 查询 -> 自动封装成 User 对象
//          -> Service 拿到对象做业务 -> Controller 转成 UserVO（不含密码）返回前端。
// ============================================================================
package com.example.chat.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_user")   // 绑定表名
public class User {

    @TableId(type = IdType.AUTO)   // 主键，数据库自增
    private Long id;

    private String account;      // 账号（十位数字，不可改）

    private String password;     // BCrypt 密文（注意：返回前端前必须剔除，绝不外泄）

    private String nickname;     // 昵称

    private String avatar;       // 头像相对路径，如 /uploads/avatar/xxx.png

    private Integer gender;      // 0未知 1男 2女

    private String intro;        // 个人介绍

    private LocalDateTime createdAt;   // 注册时间

    private LocalDateTime updatedAt;   // 最后修改时间
}
