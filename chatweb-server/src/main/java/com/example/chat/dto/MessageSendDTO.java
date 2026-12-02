// 文件：chatweb-server/src/main/java/com/example/chat/dto/MessageSendDTO.java
// 作用：发送消息的入参对象（私聊和群聊共用）。
// ----------------------------------------------------------------------------
// 说明：私聊填 toUserId，群聊填 groupId（二选一，由对应接口路径决定）。
//   msgType 只能是 text / music / card。
//   音乐消息填 musicId；名片消息填 cardUserId；文字消息填 content。
package com.example.chat.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class MessageSendDTO {

    private Long toUserId;      // 私聊接收者ID

    private Long groupId;       // 群聊群ID

    @NotBlank(message = "消息类型不能为空")
    private String msgType;     // text / music / card

    private String content;     // 文字内容

    private Long musicId;       // 音乐消息的歌曲ID

    private Long cardUserId;    // 名片消息的被推荐用户ID
}
