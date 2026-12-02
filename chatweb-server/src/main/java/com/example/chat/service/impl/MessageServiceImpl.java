// ============================================================================
// 文件：chatweb-server/src/main/java/com/example/chat/service/impl/MessageServiceImpl.java
// 作用：消息业务实现（发送、历史、轮询、已读）。
// ----------------------------------------------------------------------------
// 技术栈说明（通俗版）：
//   1) 消息怎么"发给对方"？
//      发消息其实只是【往数据库插一条记录】。对方之所以能看到，是因为他的前端
//      每 2 秒调一次 /api/messages/poll 轮询接口，后端把新消息查出来返回给他。
//      这就是"轮询"——不是服务器主动推，而是客户端定时来问。
//
//   2) 历史消息为什么用"游标分页"而不是"页码分页"？
//      聊天记录会不断新增，用页码会导致新消息插入后翻页错位（重复/漏看）。
//      游标分页用"上一条消息的 id"作为锚点：每次只取 id < lastId 的前 N 条，
//      无论中间插入多少新消息都不会乱。这是聊天类应用的标准做法。
//
//   3) 组装 MessageVO：
//      数据库只存了 ID（fromUserId、musicId），但前端要直接显示昵称、歌名，
//      所以返回前要把这些 ID 查出来拼成 sender / music / cardUser 对象。
// ============================================================================
package com.example.chat.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.chat.common.BusinessException;
import com.example.chat.common.ResultCode;
import com.example.chat.dto.MessageReadDTO;
import com.example.chat.dto.MessageSendDTO;
import com.example.chat.entity.ChatRead;
import com.example.chat.entity.Friend;
import com.example.chat.entity.GroupMember;
import com.example.chat.entity.Message;
import com.example.chat.entity.Song;
import com.example.chat.entity.User;
import com.example.chat.mapper.ChatReadMapper;
import com.example.chat.mapper.FriendMapper;
import com.example.chat.mapper.FriendRequestMapper;
import com.example.chat.mapper.GroupMemberMapper;
import com.example.chat.mapper.MessageMapper;
import com.example.chat.mapper.SongMapper;
import com.example.chat.mapper.UserMapper;
import com.example.chat.service.ConversationService;
import com.example.chat.service.MessageService;
import com.example.chat.vo.CardUserVO;
import com.example.chat.vo.MessageVO;
import com.example.chat.vo.MusicVO;
import com.example.chat.vo.PollResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MessageServiceImpl implements MessageService {

    @Autowired
    private MessageMapper messageMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private SongMapper songMapper;
    @Autowired
    private ChatReadMapper chatReadMapper;
    @Autowired
    private GroupMemberMapper groupMemberMapper;
    @Autowired
    private FriendMapper friendMapper;
    @Autowired
    private FriendRequestMapper friendRequestMapper;
    @Autowired
    private ConversationService conversationService;

    /** 发送私聊消息 */
    @Override
    public MessageVO sendPrivate(Long userId, MessageSendDTO dto) {
        if (dto.getToUserId() == null) {
            throw new BusinessException("请指定接收者");
        }
        if (userMapper.selectById(dto.getToUserId()) == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }
        // 私聊必须是好友
        Long friendCount = friendMapper.selectCount(
                new LambdaQueryWrapper<Friend>()
                        .eq(Friend::getUserId, userId)
                        .eq(Friend::getFriendId, dto.getToUserId()));
        if (friendCount == null || friendCount == 0) {
            throw new BusinessException("你们还不是好友，无法私聊");
        }
        Message m = validateAndBuild(userId, dto);
        m.setChatType(1);
        m.setToUserId(dto.getToUserId());
        messageMapper.insert(m);
        return toMessageVO(m);
    }

    /** 发送群消息 */
    @Override
    public MessageVO sendGroup(Long userId, MessageSendDTO dto) {
        if (dto.getGroupId() == null) {
            throw new BusinessException("请指定群聊");
        }
        Long inGroup = groupMemberMapper.selectCount(
                new LambdaQueryWrapper<GroupMember>()
                        .eq(GroupMember::getGroupId, dto.getGroupId())
                        .eq(GroupMember::getUserId, userId));
        if (inGroup == null || inGroup == 0) {
            throw new BusinessException(ResultCode.FORBIDDEN, "你不在该群中");
        }
        Message m = validateAndBuild(userId, dto);
        m.setChatType(2);
        m.setGroupId(dto.getGroupId());
        messageMapper.insert(m);
        return toMessageVO(m);
    }

    /** 私聊历史消息：游标分页 + 反转成正序 */
    @Override
    public List<MessageVO> privateHistory(Long userId, Long friendId, Long lastId, Integer size) {
        int limit = normalizeSize(size);
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getChatType, 1)
                .and(w -> w
                        .and(a -> a.eq(Message::getFromUserId, userId).eq(Message::getToUserId, friendId))
                        .or(b -> b.eq(Message::getFromUserId, friendId).eq(Message::getToUserId, userId)));
        if (lastId != null) {
            wrapper.lt(Message::getId, lastId);   // 取比 lastId 更早的消息
        }
        wrapper.orderByDesc(Message::getId).last("limit " + limit);
        List<Message> list = messageMapper.selectList(wrapper);
        Collections.reverse(list);   // 查出来是倒序，反转为正序（从上到下时间递增）
        return toVOList(list);
    }

    /** 群聊历史消息 */
    @Override
    public List<MessageVO> groupHistory(Long userId, Long groupId, Long lastId, Integer size) {
        Long inGroup = groupMemberMapper.selectCount(
                new LambdaQueryWrapper<GroupMember>()
                        .eq(GroupMember::getGroupId, groupId)
                        .eq(GroupMember::getUserId, userId));
        if (inGroup == null || inGroup == 0) {
            throw new BusinessException(ResultCode.FORBIDDEN, "你不在该群中");
        }
        int limit = normalizeSize(size);
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getChatType, 2).eq(Message::getGroupId, groupId);
        if (lastId != null) {
            wrapper.lt(Message::getId, lastId);
        }
        wrapper.orderByDesc(Message::getId).last("limit " + limit);
        List<Message> list = messageMapper.selectList(wrapper);
        Collections.reverse(list);
        return toVOList(list);
    }

    /**
     * 轮询核心：一次返回"新消息 + 会话列表 + 待处理好友申请数"。
     * 前端每 2 秒调用一次，实现"准实时"接收消息。
     */
    @Override
    public PollResultVO poll(Long userId, Long afterId) {
        if (afterId == null) {
            afterId = 0L;
        }
        // 我加入的群 id 列表
        List<Long> groupIds = groupMemberMapper.selectList(
                        new LambdaQueryWrapper<GroupMember>().eq(GroupMember::getUserId, userId))
                .stream().map(GroupMember::getGroupId).collect(Collectors.toList());

        // 查我关心的新消息：私聊(与我相关) 或 群聊(我在的群)
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.gt(Message::getId, afterId);
        wrapper.and(w -> {
            // 私聊：我是发送者或接收者
            w.and(a -> a.eq(Message::getChatType, 1)
                    .and(b -> b.eq(Message::getToUserId, userId).or().eq(Message::getFromUserId, userId)));
            // 群聊：在我加入的群里
            if (!groupIds.isEmpty()) {
                w.or(b -> b.eq(Message::getChatType, 2).in(Message::getGroupId, groupIds));
            }
        });
        wrapper.orderByAsc(Message::getId).last("limit 100");
        List<Message> newMessages = messageMapper.selectList(wrapper);

        // 组装返回
        PollResultVO result = new PollResultVO();
        List<MessageVO> messageVos = toVOList(newMessages);
        result.setMessages(messageVos);
        // latestId：有新消息取最大 id，没有就保持 afterId（前端据此推进游标）
        result.setLatestId(messageVos.isEmpty() ? afterId : messageVos.get(messageVos.size() - 1).getId());
        // 会话列表全量返回（数据量小，简单可靠）
        result.setConversations(conversationService.list(userId));
        // 待处理好友申请数
        Long pending = friendRequestMapper.selectCount(
                new LambdaQueryWrapper<com.example.chat.entity.FriendRequest>()
                        .eq(com.example.chat.entity.FriendRequest::getToUserId, userId)
                        .eq(com.example.chat.entity.FriendRequest::getStatus, 0));
        result.setPendingFriendRequests(pending == null ? 0 : pending.intValue());
        return result;
    }

    /** 更新已读游标：把某会话已读位置推进到当前最大消息 id。 */
    @Override
    public void markRead(Long userId, MessageReadDTO dto) {
        int chatType = dto.getChatType();
        Long targetId = dto.getTargetId();

        // 计算该会话当前最大消息 id
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getChatType, chatType);
        if (chatType == 1) {
            wrapper.and(w -> w
                    .and(a -> a.eq(Message::getFromUserId, userId).eq(Message::getToUserId, targetId))
                    .or(b -> b.eq(Message::getFromUserId, targetId).eq(Message::getToUserId, userId)));
        } else {
            wrapper.eq(Message::getGroupId, targetId);
        }
        wrapper.orderByDesc(Message::getId).last("limit 1");
        Message last = messageMapper.selectOne(wrapper);
        long maxId = last == null ? 0L : last.getId();

        // 已读游标：存在则更新，不存在则插入
        ChatRead read = chatReadMapper.selectOne(
                new LambdaQueryWrapper<ChatRead>()
                        .eq(ChatRead::getUserId, userId)
                        .eq(ChatRead::getChatType, chatType)
                        .eq(ChatRead::getTargetId, targetId));
        if (read == null) {
            read = new ChatRead();
            read.setUserId(userId);
            read.setChatType(chatType);
            read.setTargetId(targetId);
            read.setLastReadId(maxId);
            chatReadMapper.insert(read);
        } else if (maxId > read.getLastReadId()) {
            read.setLastReadId(maxId);
            chatReadMapper.updateById(read);
        }
    }

    // ---------- 私有工具方法 ----------

    /** 校验消息类型和内容，组装基础 Message（不设 chatType/target） */
    private Message validateAndBuild(Long userId, MessageSendDTO dto) {
        String msgType = dto.getMsgType();
        if ("text".equals(msgType)) {
            if (dto.getContent() == null || dto.getContent().trim().isEmpty()) {
                throw new BusinessException("消息内容不能为空");
            }
            if (dto.getContent().length() > 500) {
                throw new BusinessException("消息内容最多500字");
            }
        } else if ("music".equals(msgType)) {
            if (dto.getMusicId() == null) {
                throw new BusinessException("请选择要分享的音乐");
            }
            if (songMapper.selectById(dto.getMusicId()) == null) {
                throw new BusinessException(ResultCode.NOT_FOUND, "歌曲不存在或已被删除");
            }
        } else if ("card".equals(msgType)) {
            if (dto.getCardUserId() == null) {
                throw new BusinessException("请选择要推荐的好友");
            }
            if (userMapper.selectById(dto.getCardUserId()) == null) {
                throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
            }
        } else {
            throw new BusinessException("不支持的消息类型");
        }
        Message m = new Message();
        m.setFromUserId(userId);
        m.setMsgType(msgType);
        m.setContent(dto.getContent() == null ? "" : dto.getContent());
        m.setMusicId(dto.getMusicId());
        m.setCardUserId(dto.getCardUserId());
        return m;
    }

    /** 组装 MessageVO：补齐发送者昵称头像、音乐、名片信息 */
    private MessageVO toMessageVO(Message m) {
        MessageVO vo = new MessageVO();
        vo.setId(m.getId());
        vo.setChatType(m.getChatType());
        vo.setFromUserId(m.getFromUserId());
        vo.setToUserId(m.getToUserId());
        vo.setGroupId(m.getGroupId());
        vo.setMsgType(m.getMsgType());
        vo.setContent(m.getContent());
        vo.setMusicId(m.getMusicId());
        vo.setCardUserId(m.getCardUserId());
        vo.setCreatedAt(m.getCreatedAt());

        User sender = userMapper.selectById(m.getFromUserId());
        vo.setSenderNickname(sender != null ? sender.getNickname() : "未知用户");
        vo.setSenderAvatar(sender != null ? sender.getAvatar() : null);

        if ("music".equals(m.getMsgType()) && m.getMusicId() != null) {
            Song song = songMapper.selectById(m.getMusicId());   // 已删除的会返回 null
            if (song != null) {
                MusicVO music = new MusicVO();
                music.setId(song.getId());
                music.setTitle(song.getTitle());
                music.setArtist(song.getArtist());
                music.setFilePath(song.getFilePath());
                vo.setMusic(music);
            }
        }
        if ("card".equals(m.getMsgType()) && m.getCardUserId() != null) {
            User cardUser = userMapper.selectById(m.getCardUserId());
            if (cardUser != null) {
                CardUserVO cv = new CardUserVO();
                cv.setId(cardUser.getId());
                cv.setAccount(cardUser.getAccount());
                cv.setNickname(cardUser.getNickname());
                cv.setAvatar(cardUser.getAvatar());
                vo.setCardUser(cv);
            }
        }
        return vo;
    }

    private List<MessageVO> toVOList(List<Message> list) {
        if (list == null) {
            return new ArrayList<>();
        }
        List<MessageVO> result = new ArrayList<>();
        for (Message m : list) {
            result.add(toMessageVO(m));
        }
        return result;
    }

    /** 限制 size 在 1~100 之间，默认 20 */
    private int normalizeSize(Integer size) {
        if (size == null || size <= 0) {
            return 20;
        }
        return Math.min(size, 100);
    }
}
