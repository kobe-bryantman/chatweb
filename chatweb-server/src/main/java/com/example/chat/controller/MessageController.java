// 文件：chatweb-server/src/main/java/com/example/chat/controller/MessageController.java
// 作用：消息接口（发送/历史/轮询/已读）。
package com.example.chat.controller;

import com.example.chat.common.Result;
import com.example.chat.dto.MessageReadDTO;
import com.example.chat.dto.MessageSendDTO;
import com.example.chat.service.MessageService;
import com.example.chat.util.UserContext;
import com.example.chat.vo.MessageVO;
import com.example.chat.vo.PollResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    @Autowired
    private MessageService messageService;

    /** 发私聊消息 */
    @PostMapping("/private")
    public Result<MessageVO> sendPrivate(@Valid @RequestBody MessageSendDTO dto) {
        return Result.ok(messageService.sendPrivate(UserContext.getUserId(), dto));
    }

    /** 发群消息 */
    @PostMapping("/group")
    public Result<MessageVO> sendGroup(@Valid @RequestBody MessageSendDTO dto) {
        return Result.ok(messageService.sendGroup(UserContext.getUserId(), dto));
    }

    /** 私聊历史消息（userId=对方用户ID，游标分页） */
    @GetMapping("/private")
    public Result<List<MessageVO>> privateHistory(
            @RequestParam Long userId,
            @RequestParam(required = false) Long lastId,
            @RequestParam(required = false, defaultValue = "20") Integer size) {
        return Result.ok(messageService.privateHistory(UserContext.getUserId(), userId, lastId, size));
    }

    /** 群聊历史消息 */
    @GetMapping("/group")
    public Result<List<MessageVO>> groupHistory(
            @RequestParam Long groupId,
            @RequestParam(required = false) Long lastId,
            @RequestParam(required = false, defaultValue = "20") Integer size) {
        return Result.ok(messageService.groupHistory(UserContext.getUserId(), groupId, lastId, size));
    }

    /** 轮询：一次返回新消息 + 会话列表 + 待处理好友申请数 */
    @GetMapping("/poll")
    public Result<PollResultVO> poll(@RequestParam(required = false) Long afterId) {
        return Result.ok(messageService.poll(UserContext.getUserId(), afterId));
    }

    /** 更新已读游标 */
    @PostMapping("/read")
    public Result<Void> read(@Valid @RequestBody MessageReadDTO dto) {
        messageService.markRead(UserContext.getUserId(), dto);
        return Result.ok();
    }
}
