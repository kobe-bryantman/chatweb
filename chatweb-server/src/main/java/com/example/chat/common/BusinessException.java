// 作用：自定义的"业务异常"。
// 技术栈说明：
//   在业务代码里，当出现"可预期的错误"时（比如重复加好友、密码错误、没有权限），
//   我们不想写一堆 if-else 然后返回错误，而是直接 throw new BusinessException("提示语")。
//   这个异常会一路向上抛，最终被全局异常处理器 GlobalExceptionHandler 接住，
//   转成统一的 Result 返回给前端。
//
//   这样做的最大好处：业务方法里不用层层 return 错误码，代码更清爽；
//   错误处理集中在一处，行为统一。
package com.example.chat.common;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {

    /** 业务状态码，默认 5000 */
    private final int code;
    /**常规处理，报错就行，这一步前端不用操作，是给用户看的，所以只传message提示哪里错了*/
    public BusinessException(String message) {
        super(message);
        this.code = ResultCode.BUSINESS_ERROR;
    }
    /**需要前端根据报错来做一些页面上的操作和变化，比如登录失败就要记录登录的错误状态码，返回提示信息，所以有两个传参，由前端
     * 及调用方决定，同时利用这个状态码做类似回到某一界面的操作，所以这个地方要多传一个调用方决定的code方便前端操作*/
    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
}
