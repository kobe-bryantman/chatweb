// 文件：chatweb-server/src/main/java/com/example/chat/controller/FriendController.java
// 作用：好友接口（申请/处理/列表/待处理数）。
package com.example.chat.controller;

import com.example.chat.common.Result;
import com.example.chat.dto.FriendRequestCreateDTO;
import com.example.chat.dto.FriendRequestHandleDTO;
import com.example.chat.service.FriendService;
import com.example.chat.util.UserContext;
import com.example.chat.vo.FriendRequestVO;
import com.example.chat.vo.FriendVO;
import com.example.chat.vo.PendingCountVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/friends")
public class FriendController {

    @Autowired
    private FriendService friendService;

    /** 发起好友申请 */
    @PostMapping("/requests")
    public Result<Void> sendRequest(@Valid @RequestBody FriendRequestCreateDTO dto) {
        friendService.sendRequest(UserContext.getUserId(), dto);
        return Result.ok();
    }

    /** 我收到的好友申请列表 */
    @GetMapping("/requests")
    public Result<List<FriendRequestVO>> listRequests() {
        return Result.ok(friendService.listRequests(UserContext.getUserId()));
    }

    /** 处理申请：action = agree / reject */
    @PutMapping("/requests/{id}")
    public Result<Void> handleRequest(@PathVariable Long id,
                                      @Valid @RequestBody FriendRequestHandleDTO dto) {
        friendService.handleRequest(UserContext.getUserId(), id, dto.getAction());
        return Result.ok();
    }

    /** 我的好友列表 */
    @GetMapping
    public Result<List<FriendVO>> listFriends() {
        return Result.ok(friendService.listFriends(UserContext.getUserId()));
    }

    /** 待处理申请数（用于通讯录红点） */
    @GetMapping("/pending-count")
    public Result<PendingCountVO> pendingCount() {
        PendingCountVO vo = new PendingCountVO();
        vo.setCount(friendService.pendingCount(UserContext.getUserId()));
        return Result.ok(vo);
    }
}
