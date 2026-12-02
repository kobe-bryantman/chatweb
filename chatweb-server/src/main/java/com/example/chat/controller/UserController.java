// 文件：chatweb-server/src/main/java/com/example/chat/controller/UserController.java
// 作用：用户信息接口（查看资料/编辑资料/上传头像/搜索用户）。
package com.example.chat.controller;

import com.example.chat.common.Result;
import com.example.chat.dto.UpdateProfileDTO;
import com.example.chat.service.UserService;
import com.example.chat.util.UserContext;
import com.example.chat.vo.UserDetailVO;
import com.example.chat.vo.UserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    /** 查看某个用户的资料（含好友关系状态） */
    @GetMapping("/{id}")
    public Result<UserDetailVO> getUser(@PathVariable Long id) {
        return Result.ok(userService.getUserDetail(UserContext.getUserId(), id));
    }

    /** 编辑自己的资料（账号不可改，所以这里没有 account 字段） */
    @PutMapping("/me")
    public Result<UserVO> updateMe(@Valid @RequestBody UpdateProfileDTO dto) {
        return Result.ok(userService.updateProfile(UserContext.getUserId(), dto));
    }

    /** 上传头像：multipart/form-data，字段名为 file，返回新头像 URL */
    @PostMapping("/avatar")
    public Result<String> uploadAvatar(@RequestParam("file") MultipartFile file) {
        return Result.ok(userService.uploadAvatar(UserContext.getUserId(), file));
    }

    /** 搜索用户：keyword 十位数字按账号精确查，否则按昵称模糊查 */
    @GetMapping("/search")
    public Result<List<UserVO>> search(@RequestParam String keyword) {
        return Result.ok(userService.search(UserContext.getUserId(), keyword));
    }
}
