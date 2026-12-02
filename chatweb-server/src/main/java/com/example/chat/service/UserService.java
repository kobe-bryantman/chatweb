// 文件：chatweb-server/src/main/java/com/example/chat/service/UserService.java
// 作用：用户信息相关业务接口（查看资料、编辑资料、上传头像、搜索用户）。
package com.example.chat.service;

import com.example.chat.dto.UpdateProfileDTO;
import com.example.chat.vo.UserDetailVO;
import com.example.chat.vo.UserVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface UserService {

    /** 查看某个用户的资料（带好友关系状态） */
    UserDetailVO getUserDetail(Long currentUserId, Long targetId);

    /** 编辑自己的资料 */
    UserVO updateProfile(Long userId, UpdateProfileDTO dto);

    /** 上传头像，返回新头像 URL */
    String uploadAvatar(Long userId, MultipartFile file);

    /** 搜索用户：十位数字按账号精确查，否则按昵称模糊查 */
    List<UserVO> search(Long currentUserId, String keyword);
}
