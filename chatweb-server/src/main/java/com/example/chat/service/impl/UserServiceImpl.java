// ============================================================================
// 文件：chatweb-server/src/main/java/com/example/chat/service/impl/UserServiceImpl.java
// 作用：用户信息业务实现。
// ----------------------------------------------------------------------------
// 技术栈说明（通俗版）：
//   LambdaQueryWrapper 是 MyBatis-Plus 的"条件构造器"：
//     用 Lambda 表达式拼查询条件（如 eq = 等于、like = 模糊匹配），
//     好处是：1) 不用手写 SQL 字符串；2) 用 getter 方法引用（User::getNickname），
//     字段名写错会在编译期报错，不会等到运行才发现。
//
//   关于 SQL 注入：
//     like 条件如果用字符串拼接 "nickname like '%" + keyword + "%'" 就危险了——
//     攻击者传 keyword = "' or '1'='1" 就能拼出恶意 SQL。
//     而 MyBatis-Plus 的 .like() 内部用的是 #{...} 占位符（预编译），
//     把用户输入当成"纯数据"处理，绝不参与 SQL 结构，所以安全。
// ============================================================================
package com.example.chat.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.chat.common.BusinessException;
import com.example.chat.common.ResultCode;
import com.example.chat.dto.UpdateProfileDTO;
import com.example.chat.entity.Friend;
import com.example.chat.entity.FriendRequest;
import com.example.chat.entity.User;
import com.example.chat.mapper.FriendMapper;
import com.example.chat.mapper.FriendRequestMapper;
import com.example.chat.mapper.UserMapper;
import com.example.chat.service.UserService;
import com.example.chat.util.FileUtil;
import com.example.chat.vo.UserDetailVO;
import com.example.chat.vo.UserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private FriendMapper friendMapper;
    @Autowired
    private FriendRequestMapper friendRequestMapper;
    @Autowired
    private FileUtil fileUtil;

    /**
     * 查看某用户资料，额外返回"是否好友"和"是否有待处理申请"两个状态。
     * 前端据此决定资料卡按钮显示"发消息 / 加好友 / 已申请"。
     */
    @Override
    public UserDetailVO getUserDetail(Long currentUserId, Long targetId) {
        User target = userMapper.selectById(targetId);
        if (target == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }
        UserDetailVO vo = new UserDetailVO();
        vo.setId(target.getId());
        vo.setAccount(target.getAccount());
        vo.setNickname(target.getNickname());
        vo.setAvatar(target.getAvatar());
        vo.setGender(target.getGender());
        vo.setIntro(target.getIntro());

        // 是否已经是好友：好友表里存在 (我 -> 对方) 这一行
        Long isFriend = friendMapper.selectCount(
                new LambdaQueryWrapper<Friend>()
                        .eq(Friend::getUserId, currentUserId)
                        .eq(Friend::getFriendId, targetId));
        vo.setIsFriend(isFriend != null && isFriend > 0);

        // 是否已发过待处理申请：(我 -> 对方) 存在 status=0 的申请
        Long pending = friendRequestMapper.selectCount(
                new LambdaQueryWrapper<FriendRequest>()
                        .eq(FriendRequest::getFromUserId, currentUserId)
                        .eq(FriendRequest::getToUserId, targetId)
                        .eq(FriendRequest::getStatus, 0));
        vo.setRequestPending(pending != null && pending > 0);

        return vo;
    }

    /** 编辑资料：昵称/介绍/性别。账号不可改，所以这里没有 account。 */
    @Override
    public UserVO updateProfile(Long userId, UpdateProfileDTO dto) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }
        user.setNickname(dto.getNickname().trim());
        user.setIntro(dto.getIntro() == null ? "" : dto.getIntro().trim());
        user.setGender(dto.getGender());
        userMapper.updateById(user);
        return toUserVO(user);
    }

    /** 上传头像：校验格式和大小，保存文件，更新头像路径，返回 URL。 */
    @Override
    public String uploadAvatar(Long userId, MultipartFile file) {
        // 允许的图片格式白名单（不含点，小写）
        Set<String> allowed = new HashSet<>(Arrays.asList("jpg", "jpeg", "png", "gif", "webp"));
        // 保存文件，最大 5MB，返回 /uploads/avatar/xxx.png
        String url = fileUtil.saveFile(file, "avatar", allowed, 5 * 1024 * 1024);
        // 更新数据库里的头像字段
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }
        user.setAvatar(url);
        userMapper.updateById(user);
        return url;
    }

    /**
     * 搜索用户。
     * 规则：keyword 是十位数字 -> 按账号精确匹配；否则 -> 按昵称模糊匹配。
     * 排除自己，最多返回 20 条。
     */
    @Override
    public List<UserVO> search(Long currentUserId, String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return java.util.Collections.emptyList();
        }
        String kw = keyword.trim();
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.ne(User::getId, currentUserId);   // 排除自己
        if (kw.matches("\\d{10}")) {
            wrapper.eq(User::getAccount, kw);     // 十位数字按账号精确查
        } else {
            wrapper.like(User::getNickname, kw);  // 否则按昵称模糊查
        }
        wrapper.last("limit 20");                 // 最多 20 条
        List<User> users = userMapper.selectList(wrapper);
        return users.stream().map(this::toUserVO).collect(Collectors.toList());
    }

    private UserVO toUserVO(User user) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setAccount(user.getAccount());
        vo.setNickname(user.getNickname());
        vo.setAvatar(user.getAvatar());
        vo.setGender(user.getGender());
        vo.setIntro(user.getIntro());
        return vo;
    }
}
