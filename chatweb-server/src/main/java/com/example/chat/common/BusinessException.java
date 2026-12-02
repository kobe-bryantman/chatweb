// ============================================================================
// 文件：chatweb-server/src/main/java/com/example/chat/common/BusinessException.java
// 作用：自定义的"业务异常"。
// ----------------------------------------------------------------------------
// 技术栈说明（通俗版）：
//   在业务代码里，当出现"可预期的错误"时（比如重复加好友、密码错误、没有权限），
//   我们不想写一堆 if-else 然后返回错误，而是直接 throw new BusinessException("提示语")。
//   这个异常会一路向上抛，最终被全局异常处理器 GlobalExceptionHandler 接住，
//   转成统一的 Result 返回给前端。
//
//   这样做的最大好处：业务方法里不用层层 return 错误码，代码更清爽；
//   错误处理集中在一处，行为统一。
// ============================================================================
package com.example.chat.common;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {

    /** 业务状态码，默认 5000 */
    private final int code;

    public BusinessException(String message) {
        super(message);
        this.code = ResultCode.BUSINESS_ERROR;
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
}
