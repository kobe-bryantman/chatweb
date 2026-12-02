// ============================================================================
// 文件：chatweb-server/src/main/java/com/example/chat/common/ResultCode.java
// 作用：统一管理整个项目的"业务状态码"。
// ----------------------------------------------------------------------------
// 技术栈说明（通俗版）：
//   本项目约定：所有接口返回的 HTTP 状态码统一是 200（简单好调试），
//   真正的"成功/失败"用响应体里的 code 字段区分。
//   把这些数字集中定义成常量，好处是：看到 4001 就知道是"未登录"，不用到处写魔法数字，
//   也方便全局异常处理器统一使用。
// ============================================================================
package com.example.chat.common;

public final class ResultCode {

    private ResultCode() {
        // 工具类禁止实例化
    }

    /** 成功 */
    public static final int SUCCESS = 0;

    /** 未登录 / token 失效 */
    public static final int UNAUTHORIZED = 4001;

    /** 无权限（不是群成员、不是歌曲上传者等越权操作） */
    public static final int FORBIDDEN = 4003;

    /** 资源不存在（用户不存在、歌曲已删除等） */
    public static final int NOT_FOUND = 4004;

    /** 参数校验失败（@Valid 校验不通过） */
    public static final int PARAM_ERROR = 4009;

    /** 业务异常（重复加好友、重复添加歌曲等可预期的错误） */
    public static final int BUSINESS_ERROR = 5000;

    /** 系统异常（意料之外的错误，如空指针、数据库连接失败） */
    public static final int SYSTEM_ERROR = 5001;
}
