// 文件：chatweb-server/src/main/java/com/example/chat/mapper/SongMapper.java
// 作用：歌曲表 Mapper。因为 Song.isDeleted 加了 @TableLogic，
//       这里所有查询会自动过滤已删除的歌曲。
package com.example.chat.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.chat.entity.Song;

public interface SongMapper extends BaseMapper<Song> {
}
