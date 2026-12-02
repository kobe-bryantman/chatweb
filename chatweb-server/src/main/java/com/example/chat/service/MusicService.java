// 文件：chatweb-server/src/main/java/com/example/chat/service/MusicService.java
// 作用：音乐文件相关业务接口（上传/彻底删除）。
package com.example.chat.service;

import com.example.chat.vo.SongVO;
import org.springframework.web.multipart.MultipartFile;

public interface MusicService {

    /** 上传音乐文件，自动加入默认歌单"我的音乐" */
    SongVO upload(Long userId, MultipartFile file, String title, String artist);

    /** 彻底删除自己上传的歌曲（逻辑删除） */
    void deleteSong(Long userId, Long songId);
}
