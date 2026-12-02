// ============================================================================
// 文件：chatweb-server/src/main/java/com/example/chat/service/impl/FriendServiceImpl.java
// 作用：好友业务实现（申请、同意/拒绝、好友列表）。
// ----------------------------------------------------------------------------
// 技术栈说明（通俗版）：
//   好友关系设计为"双向存两行"：同意后同时插入 (我,对方) 和 (对方,我) 两行。
//   这样"查我的好友列表"只需 where user_id=我，不用写复杂的双向判断 SQL。
//
//   事务：同意好友时要做 4 步（插两行好友 + 改申请状态 + 发系统消息），
//   用 @Transactional 保证要么全成功、要么全回滚。
// ============================================================================
package com.example.chat.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.chat.common.BusinessException;
import com.example.chat.common.ResultCode;
import com.example.chat.dto.FriendRequestCreateDTO;
import com.example.chat.entity.Friend;
import com.example.chat.entity.FriendRequest;
import com.example.chat.entity.Message;
import com.example.chat.entity.User;
import com.example.chat.mapper.FriendMapper;
import com.example.chat.mapper.FriendRequestMapper;
import com.example.chat.mapper.MessageMapper;
import com.example.chat.mapper.UserMapper;
import com.example.chat.service.FriendService;
import com.example.chat.vo.FriendRequestVO;
import com.example.chat.vo.FriendVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class FriendServiceImpl implements FriendService {

    @Autowired
    private FriendMapper friendMapper;
    @Autowired
    private FriendRequestMapper friendRequestMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private MessageMapper messageMapper;

    /** 发起好友申请，做一系列合法性校验。 */
    @Override
    public void sendRequest(Long userId, FriendRequestCreateDTO dto) {
        Long toUserId = dto.getToUserId();
        // 1) 不能加自己
        if (userId.equals(toUserId)) {
            throw new BusinessException("不能添加自己为好友");
        }
        // 2) 目标用户必须存在
        if (userMapper.selectById(toUserId) == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }
        // 3) 不能是已经是好友的人
        Long friendCount = friendMapper.selectCount(
                new LambdaQueryWrapper<Friend>()
                        .eq(Friend::getUserId, userId)
                        .eq(Friend::getFriendId, toUserId));
        if (friendCount != null && friendCount > 0) {
            throw new BusinessException("你们已经是好友了");
        }
        // 4) 不能重复提交待处理申请（我 -> 对方 已有 status=0）
        Long pending = friendRequestMapper.selectCount(
                new LambdaQueryWrapper<FriendRequest>()
                        .eq(FriendRequest::getFromUserId, userId)
                        .eq(FriendRequest::getToUserId, toUserId)
                        .eq(FriendRequest::getStatus, 0));
        if (pending != null && pending > 0) {
            throw new BusinessException("申请已发送，请等待对方处理");
        }
        // 5) 若对方已向我发过待处理申请，提示去处理，避免互相重复申请
        Long reverse = friendRequestMapper.selectCount(
                new LambdaQueryWrapper<FriendRequest>()
                        .eq(FriendRequest::getFromUserId, toUserId)
                        .eq(FriendRequest::getToUserId, userId)
                        .eq(FriendRequest::getStatus, 0));
        if (reverse != null && reverse > 0) {
            throw new BusinessException("对方已向你发送好友申请，请到通讯录处理");
        }

        // 6) 插入申请记录
        FriendRequest req = new FriendRequest();
        req.setFromUserId(userId);
        req.setToUserId(toUserId);
        req.setMessage(dto.getMessage() == null ? "" : dto.getMessage());
        req.setStatus(0);
        friendRequestMapper.insert(req);
    }

    /** 我收到的好友申请列表（待处理排最前，其余按时间倒序）。 */
    @Override
    public List<FriendRequestVO> listRequests(Long userId) {
        List<FriendRequest> list = friendRequestMapper.selectList(
                new LambdaQueryWrapper<FriendRequest>()
                        .eq(FriendRequest::getToUserId, userId)
                        .orderByAsc(FriendRequest::getStatus)      // status=0 待处理排最前
                        .orderByDesc(FriendRequest::getCreatedAt));
        return list.stream().map(this::toRequestVO).collect(Collectors.toList());
    }

    /** 处理申请：同意则建立双向好友关系并发系统消息。 */
    @Override
    @Transactional
    public void handleRequest(Long userId, Long requestId, String action) {
        FriendRequest req = friendRequestMapper.selectById(requestId);
        if (req == null || !req.getToUserId().equals(userId)) {
            throw new BusinessException(ResultCode.NOT_FOUND, "申请不存在");
        }
        if (req.getStatus() != 0) {
            throw new BusinessException("该申请已处理");
        }
        if ("agree".equals(action)) {
            // 双向插入两行好友关系；若已存在则忽略（唯一索引兜底）
            insertFriendRow(userId, req.getFromUserId());
            insertFriendRow(req.getFromUserId(), userId);
            // 更新申请状态
            req.setStatus(1);
            req.setHandledAt(LocalDateTime.now());
            friendRequestMapper.updateById(req);
            // 发一条系统私聊消息，让双方会话列表立刻出现这个会话
            Message msg = new Message();
            msg.setChatType(1);
            msg.setFromUserId(userId);                 // 触发者 = 同意方
            msg.setToUserId(req.getFromUserId());      // 接收者 = 申请方
            msg.setMsgType("system");
            msg.setContent("我们已经成为好友，开始聊天吧");
            messageMapper.insert(msg);
        } else if ("reject".equals(action)) {
            req.setStatus(2);
            req.setHandledAt(LocalDateTime.now());
            friendRequestMapper.updateById(req);
        } else {
            throw new BusinessException("操作不合法");
        }
    }

    /** 我的好友列表 */
    @Override
    public List<FriendVO> listFriends(Long userId) {
        List<Friend> friends = friendMapper.selectList(
                new LambdaQueryWrapper<Friend>()
                        .eq(Friend::getUserId, userId)
                        .orderByDesc(Friend::getCreatedAt));
        List<FriendVO> result = new ArrayList<>();
        for (Friend f : friends) {
            User u = userMapper.selectById(f.getFriendId());
            if (u == null) {
                continue;   // 好友用户已不存在则跳过
            }
            FriendVO vo = new FriendVO();
            vo.setId(u.getId());
            vo.setAccount(u.getAccount());
            vo.setNickname(u.getNickname());
            vo.setAvatar(u.getAvatar());
            vo.setGender(u.getGender());
            vo.setIntro(u.getIntro());
            result.add(vo);
        }
        return result;
    }

    /** 待处理申请数 */
    @Override
    public Integer pendingCount(Long userId) {
        Long count = friendRequestMapper.selectCount(
                new LambdaQueryWrapper<FriendRequest>()
                        .eq(FriendRequest::getToUserId, userId)
                        .eq(FriendRequest::getStatus, 0));
        return count == null ? 0 : count.intValue();
    }

    // ---------- 私有工具方法 ----------

    private void insertFriendRow(Long userId, Long friendId) {
        try {
            Friend f = new Friend();
            f.setUserId(userId);
            f.setFriendId(friendId);
            friendMapper.insert(f);
        } catch (DuplicateKeyException ignored) {
            // 已存在这行关系则忽略（唯一索引 uk_user_friend 兜底）
        }
    }

    private FriendRequestVO toRequestVO(FriendRequest req) {
        User from = userMapper.selectById(req.getFromUserId());
        FriendRequestVO vo = new FriendRequestVO();
        vo.setId(req.getId());
        vo.setFromUserId(req.getFromUserId());
        vo.setFromNickname(from != null ? from.getNickname() : "未知用户");
        vo.setFromAvatar(from != null ? from.getAvatar() : null);
        vo.setMessage(req.getMessage());
        vo.setStatus(req.getStatus());
        vo.setCreatedAt(req.getCreatedAt());
        return vo;
    }
}
