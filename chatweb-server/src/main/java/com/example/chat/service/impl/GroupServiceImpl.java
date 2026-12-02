// ============================================================================
// 文件：chatweb-server/src/main/java/com/example/chat/service/impl/GroupServiceImpl.java
// 作用：群聊业务实现（建群/列表/详情/邀请/退群）。
// ----------------------------------------------------------------------------
// 技术栈说明（通俗版）：
//   群聊涉及三张表：t_chat_group（群本身）、t_group_member（群成员）、t_message（群消息）。
//   建群 = 插群 + 插成员（自己 owner + 好友 member）+ 插一条系统消息。
//   这些操作需要原子性（要么都成、要么都失败），所以加 @Transactional。
// ============================================================================
package com.example.chat.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.chat.common.BusinessException;
import com.example.chat.common.ResultCode;
import com.example.chat.dto.GroupCreateDTO;
import com.example.chat.dto.GroupInviteDTO;
import com.example.chat.entity.ChatGroup;
import com.example.chat.entity.Friend;
import com.example.chat.entity.GroupMember;
import com.example.chat.entity.Message;
import com.example.chat.entity.User;
import com.example.chat.mapper.ChatGroupMapper;
import com.example.chat.mapper.FriendMapper;
import com.example.chat.mapper.GroupMemberMapper;
import com.example.chat.mapper.MessageMapper;
import com.example.chat.mapper.UserMapper;
import com.example.chat.service.GroupService;
import com.example.chat.vo.GroupDetailVO;
import com.example.chat.vo.GroupMemberVO;
import com.example.chat.vo.GroupVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class GroupServiceImpl implements GroupService {

    @Autowired
    private ChatGroupMapper groupMapper;
    @Autowired
    private GroupMemberMapper groupMemberMapper;
    @Autowired
    private FriendMapper friendMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private MessageMapper messageMapper;

    /** 创建群聊：群名 + 邀请的好友（自动含自己）。 */
    @Override
    @Transactional
    public GroupVO createGroup(Long userId, GroupCreateDTO dto) {
        // 1) 只保留"是我的好友"的成员（忽略不存在的/非好友）
        List<Long> validMembers = filterMyFriends(userId, dto.getMemberIds());
        if (validMembers.size() > 49) {
            throw new BusinessException("群成员最多 50 人");
        }
        // 2) 建群
        ChatGroup group = new ChatGroup();
        group.setName(dto.getName().trim());
        group.setOwnerId(userId);
        groupMapper.insert(group);

        // 3) 群主自己先入群
        GroupMember owner = new GroupMember();
        owner.setGroupId(group.getId());
        owner.setUserId(userId);
        owner.setRole("owner");
        groupMemberMapper.insert(owner);

        // 4) 好友入群
        for (Long friendId : validMembers) {
            GroupMember m = new GroupMember();
            m.setGroupId(group.getId());
            m.setUserId(friendId);
            m.setRole("member");
            groupMemberMapper.insert(m);
        }

        // 5) 发系统消息"XX 创建了群聊"
        User me = userMapper.selectById(userId);
        insertSystemGroupMessage(group.getId(), userId, me.getNickname() + " 创建了群聊");

        return toGroupVO(group);
    }

    /** 我加入的群列表 */
    @Override
    public List<GroupVO> listGroups(Long userId) {
        List<GroupMember> members = groupMemberMapper.selectList(
                new LambdaQueryWrapper<GroupMember>().eq(GroupMember::getUserId, userId));
        List<GroupVO> result = new ArrayList<>();
        for (GroupMember gm : members) {
            ChatGroup g = groupMapper.selectById(gm.getGroupId());
            if (g != null) {
                result.add(toGroupVO(g));
            }
        }
        return result;
    }

    /** 群详情（含成员），只有群成员能看。 */
    @Override
    public GroupDetailVO getGroupDetail(Long userId, Long groupId) {
        ChatGroup group = requireMember(userId, groupId);   // 校验必须是群成员
        GroupDetailVO vo = new GroupDetailVO();
        vo.setId(group.getId());
        vo.setName(group.getName());
        vo.setOwnerId(group.getOwnerId());
        vo.setMembers(listMembers(groupId));
        return vo;
    }

    /** 邀请好友进群 */
    @Override
    @Transactional
    public void invite(Long userId, Long groupId, GroupInviteDTO dto) {
        requireMember(userId, groupId);   // 必须是群成员才能邀请
        // 当前群人数
        Long currentCount = groupMemberMapper.selectCount(
                new LambdaQueryWrapper<GroupMember>().eq(GroupMember::getGroupId, groupId));

        User me = userMapper.selectById(userId);
        for (Long targetId : dto.getUserIds()) {
            // 只能邀请自己的好友
            Long isFriend = friendMapper.selectCount(
                    new LambdaQueryWrapper<Friend>()
                            .eq(Friend::getUserId, userId)
                            .eq(Friend::getFriendId, targetId));
            if (isFriend == null || isFriend == 0) {
                continue;   // 不是好友，跳过
            }
            // 已在群里则跳过
            Long inGroup = groupMemberMapper.selectCount(
                    new LambdaQueryWrapper<GroupMember>()
                            .eq(GroupMember::getGroupId, groupId)
                            .eq(GroupMember::getUserId, targetId));
            if (inGroup != null && inGroup > 0) {
                continue;
            }
            // 群满 50 人则停止
            if (currentCount >= 50) {
                throw new BusinessException("群成员已满 50 人");
            }
            GroupMember m = new GroupMember();
            m.setGroupId(groupId);
            m.setUserId(targetId);
            m.setRole("member");
            groupMemberMapper.insert(m);
            currentCount++;

            User target = userMapper.selectById(targetId);
            insertSystemGroupMessage(groupId, userId,
                    me.getNickname() + " 邀请 " + target.getNickname() + " 加入了群聊");
        }
    }

    /** 退群：群主退群则转让群主或解散群。 */
    @Override
    @Transactional
    public void leaveGroup(Long userId, Long groupId) {
        GroupMember me = getMember(userId, groupId);
        if (me == null) {
            throw new BusinessException("你不在该群中");
        }
        User user = userMapper.selectById(userId);
        if (!"owner".equals(me.getRole())) {
            // 普通成员：直接退群 + 系统消息
            groupMemberMapper.deleteById(me.getId());
            insertSystemGroupMessage(groupId, userId, user.getNickname() + " 退出了群聊");
            return;
        }
        // 群主退群：找最早加入的成员转让群主
        GroupMember nextOwner = groupMemberMapper.selectOne(
                new LambdaQueryWrapper<GroupMember>()
                        .eq(GroupMember::getGroupId, groupId)
                        .ne(GroupMember::getUserId, userId)
                        .orderByAsc(GroupMember::getJoinedAt)
                        .last("limit 1"));
        if (nextOwner == null) {
            // 群里没别人了：解散群，删群和所有成员（消息保留）
            groupMemberMapper.delete(
                    new LambdaQueryWrapper<GroupMember>().eq(GroupMember::getGroupId, groupId));
            groupMapper.deleteById(groupId);
        } else {
            // 转让群主：把群主字段改为最早加入的成员，并把该成员的 role 改成 owner
            ChatGroup group = groupMapper.selectById(groupId);
            group.setOwnerId(nextOwner.getUserId());
            groupMapper.updateById(group);

            nextOwner.setRole("owner");
            groupMemberMapper.updateById(nextOwner);

            // 原群主退群 + 系统消息
            groupMemberMapper.deleteById(me.getId());
            insertSystemGroupMessage(groupId, userId, user.getNickname() + " 退出了群聊");
        }
    }

    // ---------- 私有工具方法 ----------

    /** 过滤出 memberIds 中"确实是我的好友"的 id */
    private List<Long> filterMyFriends(Long userId, List<Long> memberIds) {
        if (memberIds == null || memberIds.isEmpty()) {
            return new ArrayList<>();
        }
        List<Friend> friends = friendMapper.selectList(
                new LambdaQueryWrapper<Friend>()
                        .eq(Friend::getUserId, userId)
                        .in(Friend::getFriendId, memberIds));
        return friends.stream().map(Friend::getFriendId).distinct().collect(Collectors.toList());
    }

    /** 校验 userId 是 groupId 的成员，返回群对象；否则抛异常 */
    private ChatGroup requireMember(Long userId, Long groupId) {
        if (getMember(userId, groupId) == null) {
            throw new BusinessException(ResultCode.FORBIDDEN, "你不在该群中");
        }
        ChatGroup group = groupMapper.selectById(groupId);
        if (group == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "群不存在");
        }
        return group;
    }

    private GroupMember getMember(Long userId, Long groupId) {
        return groupMemberMapper.selectOne(
                new LambdaQueryWrapper<GroupMember>()
                        .eq(GroupMember::getGroupId, groupId)
                        .eq(GroupMember::getUserId, userId));
    }

    private List<GroupMemberVO> listMembers(Long groupId) {
        List<GroupMember> members = groupMemberMapper.selectList(
                new LambdaQueryWrapper<GroupMember>()
                        .eq(GroupMember::getGroupId, groupId)
                        .orderByAsc(GroupMember::getJoinedAt));
        List<GroupMemberVO> result = new ArrayList<>();
        for (GroupMember m : members) {
            User u = userMapper.selectById(m.getUserId());
            GroupMemberVO vo = new GroupMemberVO();
            vo.setId(m.getUserId());
            vo.setNickname(u != null ? u.getNickname() : "未知用户");
            vo.setAvatar(u != null ? u.getAvatar() : null);
            vo.setRole(m.getRole());
            result.add(vo);
        }
        return result;
    }

    private GroupVO toGroupVO(ChatGroup group) {
        Long count = groupMemberMapper.selectCount(
                new LambdaQueryWrapper<GroupMember>().eq(GroupMember::getGroupId, group.getId()));
        GroupVO vo = new GroupVO();
        vo.setId(group.getId());
        vo.setName(group.getName());
        vo.setOwnerId(group.getOwnerId());
        vo.setMemberCount(count == null ? 0 : count.intValue());
        return vo;
    }

    private void insertSystemGroupMessage(Long groupId, Long fromUserId, String content) {
        Message msg = new Message();
        msg.setChatType(2);
        msg.setFromUserId(fromUserId);
        msg.setGroupId(groupId);
        msg.setMsgType("system");
        msg.setContent(content);
        messageMapper.insert(msg);
    }
}
