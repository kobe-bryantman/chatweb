// 文件：chatweb-server/src/main/java/com/example/chat/service/FriendService.java
// 作用：好友相关业务接口（申请/处理/列表）。
package com.example.chat.service;

import com.example.chat.dto.FriendRequestCreateDTO;
import com.example.chat.vo.FriendRequestVO;
import com.example.chat.vo.FriendVO;

import java.util.List;

public interface FriendService {

    /** 发起好友申请 */
    void sendRequest(Long userId, FriendRequestCreateDTO dto);

    /** 我收到的好友申请列表 */
    List<FriendRequestVO> listRequests(Long userId);

    /** 处理申请：agree 同意 / reject 拒绝 */
    void handleRequest(Long userId, Long requestId, String action);

    /** 我的好友列表 */
    List<FriendVO> listFriends(Long userId);

    /** 待处理申请数 */
    Integer pendingCount(Long userId);
}
