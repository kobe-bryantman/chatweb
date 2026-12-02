// 文件：chatweb-server/src/main/java/com/example/chat/controller/GroupController.java
// 作用：群聊接口（建群/列表/详情/邀请/退群）。
package com.example.chat.controller;

import com.example.chat.common.Result;
import com.example.chat.dto.GroupCreateDTO;
import com.example.chat.dto.GroupInviteDTO;
import com.example.chat.service.GroupService;
import com.example.chat.util.UserContext;
import com.example.chat.vo.GroupDetailVO;
import com.example.chat.vo.GroupVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/groups")
public class GroupController {

    @Autowired
    private GroupService groupService;

    /** 创建群聊 */
    @PostMapping
    public Result<GroupVO> create(@Valid @RequestBody GroupCreateDTO dto) {
        return Result.ok(groupService.createGroup(UserContext.getUserId(), dto));
    }

    /** 我加入的群列表 */
    @GetMapping
    public Result<List<GroupVO>> list() {
        return Result.ok(groupService.listGroups(UserContext.getUserId()));
    }

    /** 群详情（含成员） */
    @GetMapping("/{id}")
    public Result<GroupDetailVO> detail(@PathVariable Long id) {
        return Result.ok(groupService.getGroupDetail(UserContext.getUserId(), id));
    }

    /** 邀请好友进群 */
    @PostMapping("/{id}/members")
    public Result<Void> invite(@PathVariable Long id, @Valid @RequestBody GroupInviteDTO dto) {
        groupService.invite(UserContext.getUserId(), id, dto);
        return Result.ok();
    }

    /** 退群 */
    @DeleteMapping("/{id}/members/me")
    public Result<Void> leave(@PathVariable Long id) {
        groupService.leaveGroup(UserContext.getUserId(), id);
        return Result.ok();
    }
}
