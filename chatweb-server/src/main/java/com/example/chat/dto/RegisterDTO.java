// ============================================================================
// 文件：chatweb-server/src/main/java/com/example/chat/dto/RegisterDTO.java
// 作用：注册接口的入参对象（DTO = Data Transfer Object，数据传输对象）。
// ----------------------------------------------------------------------------
// 技术栈说明（通俗版）：
//   前端注册时会把表单数据转成 JSON 发给后端，例如：
//     {"nickname":"小明","password":"123456","confirmPassword":"123456","gender":1}
//   Spring 会用 Jackson 把这个 JSON 自动"反序列化"成一个 RegisterDTO 对象，
//   字段名对上了就自动填值。这样 Controller 拿到的就是有类型的对象，而不是原始字符串。
//
//   为什么用 DTO 而不是直接用 Entity？
//   Entity 是数据库表映射（含 password、createdAt 等），而前端传的数据是"入参"，
//   两者结构不同。用专门的 DTO 接收前端输入，可以加校验注解、字段更贴合前端表单，
//   也避免把不该暴露的字段（如 id、createdAt）交给前端随意传。
//
//   校验注解（@NotBlank 等）配合 Controller 上的 @Valid：
//   数据不合规时自动抛异常，由全局异常处理器转成友好提示返回。
// ============================================================================
package com.example.chat.dto;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Data
public class RegisterDTO {

    @NotBlank(message = "昵称不能为空")
    @Size(min = 1, max = 20, message = "昵称长度需在1-20字之间")
    private String nickname;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度需在6-20位之间")
    private String password;

    @NotBlank(message = "请再次输入密码")
    private String confirmPassword;

    @Min(value = 0, message = "性别不合法")
    @Max(value = 2, message = "性别不合法")
    private Integer gender;
}
