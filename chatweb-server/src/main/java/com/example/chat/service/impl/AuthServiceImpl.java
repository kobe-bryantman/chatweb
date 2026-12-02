// ============================================================================
// 文件：chatweb-server/src/main/java/com/example/chat/service/impl/AuthServiceImpl.java
// 作用：认证业务实现（注册、登录、获取当前用户）。
// ----------------------------------------------------------------------------
// 技术栈说明（通俗版）：
//   @Service 把本类标记为业务层组件，交给 Spring 管理；@Autowired 自动注入依赖。
//   @Transactional 开启"数据库事务"：方法里多步数据库操作要么全部成功、要么全部回滚。
//     例如注册里"插用户 + 建默认歌单"，如果建歌单失败，用户也会回滚，不会留下半成品数据。
//
//   密码处理（数据安全核心）：
//     注册时用 BCryptPasswordEncoder.encode(明文) 生成密文存库；
//     登录时用 matches(明文, 密文) 校验，全程不存、不传、不解密明文。
// ============================================================================
package com.example.chat.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.chat.common.BusinessException;
import com.example.chat.common.ResultCode;
import com.example.chat.dto.LoginDTO;
import com.example.chat.dto.RegisterDTO;
import com.example.chat.entity.Playlist;
import com.example.chat.entity.User;
import com.example.chat.mapper.PlaylistMapper;
import com.example.chat.mapper.UserMapper;
import com.example.chat.service.AuthService;
import com.example.chat.util.JwtUtil;
import com.example.chat.vo.LoginVO;
import com.example.chat.vo.UserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private PlaylistMapper playlistMapper;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    /**
     * 注册。数据流：
     * 前端 JSON -> RegisterDTO -> 校验两次密码一致 -> 生成十位账号 -> BCrypt 加密密码
     * -> 插入 t_user -> 建默认歌单 -> 签发 JWT -> 返回 token + 用户信息。
     */
    @Override
    @Transactional
    public LoginVO register(RegisterDTO dto) {
        // 1) 两次密码一致性校验（后端也要校验，不能只靠前端）
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new BusinessException("两次输入的密码不一致");
        }

        // 2) 组装用户对象
        User user = new User();
        user.setAccount(generateAccount());          // 生成十位数字账号
        user.setPassword(passwordEncoder.encode(dto.getPassword()));  // 密码只存密文
        user.setNickname(dto.getNickname().trim());  // 去掉首尾空格
        user.setGender(dto.getGender() == null ? 0 : dto.getGender());
        user.setIntro("");                           // 个人介绍默认空
        user.setAvatar(null);                        // 头像默认空，前端用昵称首字兜底

        // 3) 插入用户，账号唯一索引冲突时重新生成账号重试（最多 3 次）
        boolean inserted = false;
        for (int i = 0; i < 3; i++) {
            try {
                userMapper.insert(user);   // 成功则 MyBatis-Plus 会自动回填 user.id
                inserted = true;
                break;
            } catch (DuplicateKeyException e) {
                // 极小概率：账号撞了唯一索引，重新生成一个再试
                user.setAccount(generateAccount());
            }
        }
        if (!inserted) {
            throw new BusinessException("注册繁忙，请重试");
        }

        // 4) 自动创建默认歌单"我的音乐"（不可删不可改名）
        Playlist playlist = new Playlist();
        playlist.setUserId(user.getId());
        playlist.setName("我的音乐");
        playlist.setIsDefault(1);
        playlistMapper.insert(playlist);

        // 5) 直接签发 token，注册即登录
        String token = jwtUtil.generateToken(user.getId());
        return buildLoginVO(user, token);
    }

    /**
     * 登录。数据流：
     * 前端 JSON -> LoginDTO -> 按账号查用户 -> 用 BCrypt 校验密码 -> 签发 JWT。
     * 注意：账号不存在和密码错误返回同一句提示，避免泄露"账号是否存在"。
     */
    @Override
    public LoginVO login(LoginDTO dto) {
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getAccount, dto.getAccount()));
        // 统一提示，不区分账号不存在 / 密码错误
        if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException("账号或密码错误");
        }
        String token = jwtUtil.generateToken(user.getId());
        return buildLoginVO(user, token);
    }

    /** 获取当前登录用户信息 */
    @Override
    public UserVO me(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }
        return toUserVO(user);
    }

    // ---------- 私有工具方法 ----------

    /**
     * 生成十位数字账号：从 1000000001 开始，取当前最大账号 +1。
     * 数据库没有用户时，从 1000000001 开始。
     */
    private String generateAccount() {
        String max = userMapper.selectMaxAccount();
        long next = 1000000001L;
        if (max != null && !max.isEmpty()) {
            try {
                next = Long.parseLong(max) + 1;
            } catch (NumberFormatException ignored) {
                // 库里数据异常时兜底从起始账号开始
            }
        }
        return String.format("%010d", next);   // %010d = 补齐到 10 位，前面补 0
    }

    /** Entity -> UserVO，剔除 password 等敏感字段 */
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

    private LoginVO buildLoginVO(User user, String token) {
        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setUser(toUserVO(user));
        return vo;
    }
}
