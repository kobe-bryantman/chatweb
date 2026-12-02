// ============================================================================
// 文件：chatweb-server/src/main/java/com/example/chat/common/Result.java
// 作用：统一的后端返回体。所有接口都返回 Result<T>，前端只要认这一种结构即可。
// ----------------------------------------------------------------------------
// 技术栈说明（通俗版）：
//   如果没有统一返回体，每个接口返回的 JSON 结构都不一样（有的 {ok:true}、有的 {success:true}），
//   前端就要写 N 套判断逻辑。统一成 { code, msg, data } 后：
//     - code = 0 表示成功，data 里是业务数据
//     - code != 0 表示失败，msg 里是错误提示
//   前端 axios 拦截器只要看 code 就能统一处理，代码干净很多。
//
//   数据是怎么返回给前端的？
//   Controller 方法 return 一个 Result 对象 -> Spring 用 Jackson（JSON 序列化器）
//   把这个对象转成 JSON 字符串 -> 通过 HTTP 响应体发给浏览器/前端。
// ============================================================================
package com.example.chat.common;

import lombok.Data;

@Data
public class Result<T> {

    /** 状态码：0 成功，其余见 ResultCode */
    private int code;

    /** 提示信息：成功为 "ok"，失败为具体错误说明 */
    private String msg;

    /** 真正的业务数据，可以是对象、数组、null */
    private T data;

    // ---------- 下面是一堆便捷静态方法，让 Controller 写起来更简洁 ----------

    /** 成功（无数据） */
    public static <T> Result<T> ok() {
        return build(ResultCode.SUCCESS, "ok", null);
    }

    /** 成功（带数据） */
    public static <T> Result<T> ok(T data) {
        return build(ResultCode.SUCCESS, "ok", data);
    }

    /** 失败：只传提示信息，默认用业务异常码 5000 */
    public static <T> Result<T> fail(String msg) {
        return build(ResultCode.BUSINESS_ERROR, msg, null);
    }

    /** 失败：自定义 code + 提示信息 */
    public static <T> Result<T> fail(int code, String msg) {
        return build(code, msg, null);
    }

    /** 构造 Result 的私有工具方法 */
    private static <T> Result<T> build(int code, String msg, T data) {
        Result<T> r = new Result<>();
        r.setCode(code);
        r.setMsg(msg);
        r.setData(data);
        return r;
    }
}
