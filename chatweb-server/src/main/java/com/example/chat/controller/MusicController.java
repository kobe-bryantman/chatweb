// 文件：chatweb-server/src/main/java/com/example/chat/controller/MusicController.java
// 作用：音乐接口（上传/彻底删除）。
package com.example.chat.controller;

import com.example.chat.common.Result;
import com.example.chat.service.MusicService;
import com.example.chat.util.UserContext;
import com.example.chat.vo.SongVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/music")
public class MusicController {

    @Autowired
    private MusicService musicService;

    /** 上传音乐：multipart/form-data，字段 file 必填，title/artist 可选 */
    @PostMapping("/upload")
    public Result<SongVO> upload(@RequestParam("file") MultipartFile file,
                                 @RequestParam(required = false) String title,
                                 @RequestParam(required = false) String artist) {
        return Result.ok(musicService.upload(UserContext.getUserId(), file, title, artist));
    }

    /** 彻底删除自己上传的歌曲（逻辑删除） */
    @DeleteMapping("/songs/{id}")
    public Result<Void> deleteSong(@PathVariable Long id) {
        musicService.deleteSong(UserContext.getUserId(), id);
        return Result.ok();
    }
}
