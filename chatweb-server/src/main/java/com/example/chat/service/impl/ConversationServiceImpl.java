// ============================================================================
// 文件：chatweb-server/src/main/java/com/example/chat/service/impl/ConversationServiceImpl.java
// 作用：会话列表业务实现。
// ----------------------------------------------------------------------------
// 技术栈说明（通俗版）：
//   会话列表 = 微信左侧那排聊天。一个"会话"就是"我和某人/某群的一段聊天"。
//   会话有两个来源：我的好友（私聊）+ 我加入的群（群聊）。
//
//   实现思路（数据流）：
//     1) 查我的所有好友 -> 每个好友是一个私聊会话；
//     2) 查我加入的所有群 -> 每个群是一个群聊会话；
//     3) 对每个会话，查"最后一条消息"当作摘要，查"未读数"当红点；
//     4) 按最后一条消息的时间倒序排列。
//
//   未读数怎么算？
//     已读游标表 t_chat_read 记录"我读到哪条了"(lastReadId)。
//     未读 = 该会话里 id > lastReadId 且【不是我发的】消息条数。
// ============================================================================
package com.example.chat.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.chat.entity.ChatGroup;
import com.example.chat.entity.ChatRead;
import com.example.chat.entity.Friend;
import com.example.chat.entity.GroupMember;
import com.example.chat.entity.Message;
import com.example.chat.entity.Song;
import com.example.chat.entity.User;
import com.example.chat.mapper.ChatGroupMapper;
import com.example.chat.mapper.ChatReadMapper;
import com.example.chat.mapper.FriendMapper;
import com.example.chat.mapper.GroupMemberMapper;
import com.example.chat.mapper.MessageMapper;
import com.example.chat.mapper.SongMapper;
import com.example.chat.mapper.UserMapper;
import com.example.chat.service.ConversationService;
import com.example.chat.vo.ConversationVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class ConversationServiceImpl implements ConversationService {

    @Autowired
    private FriendMapper friendMapper;
    @Autowired
    private GroupMemberMapper groupMemberMapper;
    @Autowired
    private ChatGroupMapper groupMapper;
    @Autowired
    private MessageMapper messageMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private SongMapper songMapper;
    @Autowired
    private ChatReadMapper chatReadMapper;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** 我的会话列表 */
    @Override
    public List<ConversationVO> list(Long userId) {
        List<Item> items = new ArrayList<>();

        // 1) 私聊会话：遍历好友
        List<Friend> friends = friendMapper.selectList(
                new LambdaQueryWrapper<Friend>().eq(Friend::getUserId, userId));
        for (Friend f : friends) {
            User u = userMapper.selectById(f.getFriendId());
            if (u == null) {
                continue;
            }
            ConversationVO vo = new ConversationVO();
            vo.setChatType(1);
            vo.setTargetId(u.getId());
            vo.setName(u.getNickname());
            vo.setAvatar(u.getAvatar());
            Message last = lastPrivateMessage(userId, u.getId());
            fillLast(vo, last);
            vo.setUnread(unreadPrivate(userId, u.getId()));
            items.add(new Item(vo, last == null ? 0L : last.getId()));
        }

        // 2) 群聊会话：遍历我加入的群
        List<GroupMember> members = groupMemberMapper.selectList(
                new LambdaQueryWrapper<GroupMember>().eq(GroupMember::getUserId, userId));
        for (GroupMember gm : members) {
            ChatGroup g = groupMapper.selectById(gm.getGroupId());
            if (g == null) {
                continue;
            }
            ConversationVO vo = new ConversationVO();
            vo.setChatType(2);
            vo.setTargetId(g.getId());
            vo.setName(g.getName());
            Long count = groupMemberMapper.selectCount(
                    new LambdaQueryWrapper<GroupMember>().eq(GroupMember::getGroupId, g.getId()));
            vo.setMemberCount(count == null ? 0 : count.intValue());
            Message last = lastGroupMessage(g.getId());
            fillLast(vo, last);
            vo.setUnread(unreadGroup(userId, g.getId()));
            items.add(new Item(vo, last == null ? 0L : last.getId()));
        }

        // 3) 按最后一条消息 id 倒序（id 越大越新）
        items.sort(Comparator.comparingLong(Item::getLastMessageId).reversed());
        List<ConversationVO> result = new ArrayList<>();
        for (Item it : items) {
            result.add(it.getVo());
        }
        return result;
    }

    // ---------- 私有工具方法 ----------

    /** 填最后一条消息摘要和时间 */
    private void fillLast(ConversationVO vo, Message last) {
        if (last == null) {
            vo.setLastContent("");
            vo.setLastTime(null);
            return;
        }
        vo.setLastContent(buildLastContent(last));
        vo.setLastTime(last.getCreatedAt() == null ? null : last.getCreatedAt().format(FMT));
    }

    /** 根据消息类型生成摘要文案 */
    private String buildLastContent(Message m) {
        String type = m.getMsgType();
        if ("music".equals(type)) {
            String title = "音乐";
            if (m.getMusicId() != null) {
                Song song = songMapper.selectById(m.getMusicId());
                if (song != null) {
                    title = song.getTitle();
                }
            }
            return "[音乐] " + title;
        }
        if ("card".equals(type)) {
            String nick = "好友";
            if (m.getCardUserId() != null) {
                User u = userMapper.selectById(m.getCardUserId());
                if (u != null) {
                    nick = u.getNickname();
                }
            }
            return "[好友名片] " + nick;
        }
        // text 和 system 都显示文本内容，超 15 字截断
        String content = m.getContent() == null ? "" : m.getContent();
        return content.length() > 15 ? content.substring(0, 15) + "…" : content;
    }

    /** 私聊最后一条消息 */
    private Message lastPrivateMessage(Long userId, Long friendId) {
        return messageMapper.selectOne(
                new LambdaQueryWrapper<Message>()
                        .eq(Message::getChatType, 1)
                        .and(w -> w
                                .and(a -> a.eq(Message::getFromUserId, userId).eq(Message::getToUserId, friendId))
                                .or(b -> b.eq(Message::getFromUserId, friendId).eq(Message::getToUserId, userId)))
                        .orderByDesc(Message::getId)
                        .last("limit 1"));
    }

    /** 群聊最后一条消息 */
    private Message lastGroupMessage(Long groupId) {
        return messageMapper.selectOne(
                new LambdaQueryWrapper<Message>()
                        .eq(Message::getChatType, 2)
                        .eq(Message::getGroupId, groupId)
                        .orderByDesc(Message::getId)
                        .last("limit 1"));
    }

    /** 私聊未读数：对方发给我、且我还没读到的消息数 */
    private Integer unreadPrivate(Long userId, Long friendId) {
        long lastRead = getLastReadId(userId, 1, friendId);
        Long count = messageMapper.selectCount(
                new LambdaQueryWrapper<Message>()
                        .eq(Message::getChatType, 1)
                        .eq(Message::getFromUserId, friendId)
                        .eq(Message::getToUserId, userId)
                        .gt(Message::getId, lastRead));
        return count == null ? 0 : count.intValue();
    }

    /** 群聊未读数：群里别人发的、且我还没读到的消息数 */
    private Integer unreadGroup(Long userId, Long groupId) {
        long lastRead = getLastReadId(userId, 2, groupId);
        Long count = messageMapper.selectCount(
                new LambdaQueryWrapper<Message>()
                        .eq(Message::getChatType, 2)
                        .eq(Message::getGroupId, groupId)
                        .ne(Message::getFromUserId, userId)
                        .gt(Message::getId, lastRead));
        return count == null ? 0 : count.intValue();
    }

    /** 取某会话的已读游标，没有则返回 0 */
    private long getLastReadId(Long userId, int chatType, Long targetId) {
        ChatRead read = chatReadMapper.selectOne(
                new LambdaQueryWrapper<ChatRead>()
                        .eq(ChatRead::getUserId, userId)
                        .eq(ChatRead::getChatType, chatType)
                        .eq(ChatRead::getTargetId, targetId));
        return read == null ? 0L : read.getLastReadId();
    }

    /** 排序用的内部类：把 VO 和"最后消息 id"绑在一起 */
    private static class Item {
        private final ConversationVO vo;
        private final long lastMessageId;

        Item(ConversationVO vo, long lastMessageId) {
            this.vo = vo;
            this.lastMessageId = lastMessageId;
        }

        ConversationVO getVo() {
            return vo;
        }

        long getLastMessageId() {
            return lastMessageId;
        }
    }
}
