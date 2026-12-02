-- ============================================================================
-- 文件：sql/schema.sql
-- 作用：聊天网站项目的全部数据库建表脚本（MySQL 8.0）
-- 用法：用 Navicat / 命令行 / MySQL Workbench 一次性执行本文件即可建库建表。
--       命令行示例：mysql -uroot -p < schema.sql
-- 说明：本项目【不预置任何用户数据】，演示账号请通过注册页面自行注册 3 个。
-- ============================================================================

-- 创建数据库：字符集统一用 utf8mb4（能存中文、Emoji 等 4 字节字符）
CREATE DATABASE IF NOT EXISTS chat_web DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE chat_web;

-- ----------------------------------------------------------------------------
-- 表 1：用户表 t_user
-- 存每个注册用户的基本资料。账号(account)是系统生成的十位数字，全局唯一，不可修改。
-- ----------------------------------------------------------------------------
CREATE TABLE t_user (
  id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键：用户唯一ID，自增',
  account     CHAR(10)     NOT NULL COMMENT '账号：十位数字，系统生成，不可修改',
  password    VARCHAR(100) NOT NULL COMMENT '密码的 BCrypt 密文（绝不存明文）',
  nickname    VARCHAR(20)  NOT NULL COMMENT '昵称，1-20字',
  avatar      VARCHAR(255) DEFAULT NULL COMMENT '头像相对路径，如 /uploads/avatar/xxx.png',
  gender      TINYINT      NOT NULL DEFAULT 0 COMMENT '性别：0未知 1男 2女',
  intro       VARCHAR(200) NOT NULL DEFAULT '' COMMENT '个人介绍，最多200字',
  created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间，自动更新',
  PRIMARY KEY (id),
  UNIQUE KEY uk_account (account),          -- 账号唯一，防止重复
  KEY idx_nickname (nickname)               -- 按昵称搜索时加快查询
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户';

-- ----------------------------------------------------------------------------
-- 表 2：好友关系表 t_friend
-- 好友是【双向存两行】：A 有 B 好友，就存 (A,B) 和 (B,A) 两行。
-- 好处：查"我的好友列表"只需要 where user_id = 我，不用做双向判断，SQL 简单。
-- ----------------------------------------------------------------------------
CREATE TABLE t_friend (
  id         BIGINT   NOT NULL AUTO_INCREMENT,
  user_id    BIGINT   NOT NULL COMMENT '拥有者：这一行关系属于谁',
  friend_id  BIGINT   NOT NULL COMMENT '好友的用户ID',
  remark     VARCHAR(20) DEFAULT NULL COMMENT '好友备注（本项目界面未强要求，字段保留）',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '成为好友的时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_friend (user_id, friend_id),  -- 防止同一对好友重复存两行
  KEY idx_friend (friend_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='好友关系';

-- ----------------------------------------------------------------------------
-- 表 3：好友申请表 t_friend_request
-- 记录加好友的申请流程：from 发申请 -> to 同意/拒绝。
-- ----------------------------------------------------------------------------
CREATE TABLE t_friend_request (
  id           BIGINT   NOT NULL AUTO_INCREMENT,
  from_user_id BIGINT   NOT NULL COMMENT '发起申请的人',
  to_user_id   BIGINT   NOT NULL COMMENT '收到申请的人',
  message      VARCHAR(100) NOT NULL DEFAULT '' COMMENT '验证消息，最多100字',
  status       TINYINT  NOT NULL DEFAULT 0 COMMENT '状态：0待处理 1已同意 2已拒绝',
  created_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
  handled_at   DATETIME DEFAULT NULL COMMENT '处理时间（同意或拒绝时填写）',
  PRIMARY KEY (id),
  KEY idx_to_status (to_user_id, status),  -- 查"我收到的待处理申请"用这个索引
  KEY idx_from (from_user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='好友申请';

-- ----------------------------------------------------------------------------
-- 表 4：群表 t_chat_group
-- 一个群聊就是一行，owner_id 是群主。
-- ----------------------------------------------------------------------------
CREATE TABLE t_chat_group (
  id         BIGINT      NOT NULL AUTO_INCREMENT,
  name       VARCHAR(30) NOT NULL COMMENT '群名称，1-20字',
  owner_id   BIGINT      NOT NULL COMMENT '群主的用户ID',
  created_at DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '建群时间',
  PRIMARY KEY (id),
  KEY idx_owner (owner_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='群聊';

-- ----------------------------------------------------------------------------
-- 表 5：群成员表 t_group_member
-- 记录"谁在哪个群里"，role 区分群主和普通成员。
-- ----------------------------------------------------------------------------
CREATE TABLE t_group_member (
  id        BIGINT      NOT NULL AUTO_INCREMENT,
  group_id  BIGINT      NOT NULL COMMENT '群ID',
  user_id   BIGINT      NOT NULL COMMENT '成员用户ID',
  role      VARCHAR(10) NOT NULL DEFAULT 'member' COMMENT '角色：owner 群主 / member 普通成员',
  joined_at DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '入群时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_group_user (group_id, user_id),  -- 同一个人在同一群只能有一条记录
  KEY idx_user (user_id)                         -- 查"我加入的群"用这个索引
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='群成员';

-- ----------------------------------------------------------------------------
-- 表 6：消息表 t_message
-- 私聊和群聊共用一张表，用 chat_type 区分：
--   chat_type=1 私聊（看 to_user_id）
--   chat_type=2 群聊（看 group_id）
-- msg_type 区分消息内容形态：text 文字 / system 系统提示 / music 音乐 / card 好友名片
-- ----------------------------------------------------------------------------
CREATE TABLE t_message (
  id           BIGINT        NOT NULL AUTO_INCREMENT,
  chat_type    TINYINT       NOT NULL COMMENT '会话类型：1私聊 2群聊',
  from_user_id BIGINT        NOT NULL COMMENT '发送者ID；系统消息也填触发者',
  to_user_id   BIGINT        DEFAULT NULL COMMENT '私聊时的接收者ID',
  group_id     BIGINT        DEFAULT NULL COMMENT '群聊时的群ID',
  msg_type     VARCHAR(10)   NOT NULL DEFAULT 'text' COMMENT '消息类型：text/system/music/card',
  content      VARCHAR(500)  NOT NULL DEFAULT '' COMMENT '文字内容或系统提示语',
  music_id     BIGINT        DEFAULT NULL COMMENT 'msg_type=music 时的歌曲ID',
  card_user_id BIGINT        DEFAULT NULL COMMENT 'msg_type=card 时被推荐的用户ID',
  created_at   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
  PRIMARY KEY (id),
  KEY idx_private (to_user_id, id),   -- 私聊历史消息查询
  KEY idx_group (group_id, id),       -- 群聊历史消息查询
  KEY idx_from (from_user_id, id)     -- 按发送者查询
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息';

-- ----------------------------------------------------------------------------
-- 表 7：已读游标表 t_chat_read
-- 记录"某个用户在某会话里已读到哪条消息"（last_read_id）。
-- 未读数 = 该会话中 id > last_read_id 且不是我发的消息条数。
-- ----------------------------------------------------------------------------
CREATE TABLE t_chat_read (
  id              BIGINT   NOT NULL AUTO_INCREMENT,
  user_id         BIGINT   NOT NULL COMMENT '用户ID',
  chat_type       TINYINT  NOT NULL COMMENT '会话类型：1私聊 2群聊',
  target_id       BIGINT   NOT NULL COMMENT '私聊=对方用户ID；群聊=群ID',
  last_read_id    BIGINT   NOT NULL DEFAULT 0 COMMENT '该会话已读到的最大消息ID',
  updated_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_chat (user_id, chat_type, target_id)  -- 每个用户的每个会话只有一行
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='已读游标';

-- ----------------------------------------------------------------------------
-- 表 8：歌单表 t_playlist
-- 每个用户可建多个歌单；注册时自动创建 1 个默认歌单"我的音乐"（is_default=1）。
-- ----------------------------------------------------------------------------
CREATE TABLE t_playlist (
  id         BIGINT      NOT NULL AUTO_INCREMENT,
  user_id    BIGINT      NOT NULL COMMENT '歌单属于哪个用户',
  name       VARCHAR(30) NOT NULL COMMENT '歌单名，1-20字',
  is_default TINYINT     NOT NULL DEFAULT 0 COMMENT '1=默认歌单，不可删不可改名',
  created_at DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_name (user_id, name),  -- 同一用户歌单名不能重复
  KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='歌单';

-- ----------------------------------------------------------------------------
-- 表 9：歌曲表 t_song
-- 一个音乐文件对应一行；可被多个用户的多个歌单引用（多对多，靠 t_playlist_song 关联）。
-- is_deleted 是"逻辑删除"标记：删除后数据还在库里，但所有查询都会自动过滤掉它。
-- ----------------------------------------------------------------------------
CREATE TABLE t_song (
  id          BIGINT       NOT NULL AUTO_INCREMENT,
  uploader_id BIGINT       NOT NULL COMMENT '上传者用户ID',
  title       VARCHAR(100) NOT NULL COMMENT '歌名',
  artist      VARCHAR(50)  NOT NULL DEFAULT '未知歌手' COMMENT '歌手',
  file_path   VARCHAR(255) NOT NULL COMMENT '文件相对路径，如 /uploads/music/xxx.mp3',
  file_size   BIGINT       NOT NULL DEFAULT 0 COMMENT '文件大小（字节）',
  is_deleted  TINYINT      NOT NULL DEFAULT 0 COMMENT '0正常 1已删除（逻辑删除）',
  created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_uploader (uploader_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='歌曲';

-- ----------------------------------------------------------------------------
-- 表 10：歌单-歌曲关联表 t_playlist_song
-- 多对多关系：一个歌单有多首歌，一首歌可被多个歌单引用。
-- ----------------------------------------------------------------------------
CREATE TABLE t_playlist_song (
  id          BIGINT   NOT NULL AUTO_INCREMENT,
  playlist_id BIGINT   NOT NULL COMMENT '歌单ID',
  song_id     BIGINT   NOT NULL COMMENT '歌曲ID',
  sort        INT      NOT NULL DEFAULT 0 COMMENT '排序，越小越靠前',
  created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '加入歌单的时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_playlist_song (playlist_id, song_id),  -- 同一歌单里不能重复加同一首歌
  KEY idx_song (song_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='歌单歌曲';
