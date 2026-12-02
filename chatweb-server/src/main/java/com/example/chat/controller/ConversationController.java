// 文件：chatweb-server/src/main/java/com/example/chat/controller/ConversationController.java
// 作用：会话列表接口。
package com.example.chat.controller;

import com.example.chat.common.Result;
import com.example.chat.service.ConversationService;
import com.example.chat.util.UserContext;
import com.example.chat.vo.ConversationVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/conversations")
public class ConversationController {

    @Autowired
    private ConversationService conversationService;

    /** 我的会话列表（按最后消息时间倒序） */
    @GetMapping
    public Result<List<ConversationVO>> list() {
        return Result.ok(conversationService.list(UserContext.getUserId()));
    }
}
