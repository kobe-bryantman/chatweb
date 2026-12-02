// 文件：chatweb-server/src/main/java/com/example/chat/service/GroupService.java
// 作用：群聊相关业务接口（建群/列表/详情/邀请/退群）。
package com.example.chat.service;

import com.example.chat.dto.GroupCreateDTO;
import com.example.chat.dto.GroupInviteDTO;
import com.example.chat.vo.GroupDetailVO;
import com.example.chat.vo.GroupVO;

import java.util.List;

public interface GroupService {

    /** 创建群聊 */
    GroupVO createGroup(Long userId, GroupCreateDTO dto);

    /** 我加入的群列表 */
    List<GroupVO> listGroups(Long userId);

    /** 群详情（含成员） */
    GroupDetailVO getGroupDetail(Long userId, Long groupId);

    /** 邀请好友进群 */
    void invite(Long userId, Long groupId, GroupInviteDTO dto);

    /** 退出群聊 */
    void leaveGroup(Long userId, Long groupId);
}
