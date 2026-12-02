// ============================================================================
// 文件：chatweb-server/src/main/java/com/example/chat/util/UserContext.java
// 作用：在当前线程里临时保存"当前登录用户的 id"，供业务代码随手取出。
// ----------------------------------------------------------------------------
// 技术栈说明（通俗版）：
//   ThreadLocal 是 Java 提供的"线程本地变量"——每个线程都有一份独立副本，互不干扰。
//   服务器每收到一个请求，Tomcat 会用（或分配）一个线程来处理它。
//   我们在拦截器里把"这个请求是谁发的（userId）"放进 ThreadLocal，
//   那么这个请求后续在 Controller -> Service 的整条调用链里，都能直接拿到 userId，
//   而不必一层层往下传参数。
//
//   关键点：请求处理完后【必须 remove()】，否则：
//     1) 可能造成内存泄漏（ThreadLocal 强引用一直不释放）；
//     2) 更严重的是，Tomcat 线程是复用的，如果不清理，下一个请求可能读到上一个请求的 userId，
//        导致"串号"这种越权 bug。所以清理动作放在拦截器的 afterCompletion 里执行。
// ============================================================================
package com.example.chat.util;

public final class UserContext {

    private UserContext() {
    }

    /** ThreadLocal 容器：线程级别的 userId 存这里 */
    private static final ThreadLocal<Long> USER_ID = new ThreadLocal<>();

    /** 放入当前用户 id（登录拦截器调用） */
    public static void setUserId(Long userId) {
        USER_ID.set(userId);
    }

    /** 取出当前用户 id（Controller/Service 调用） */
    public static Long getUserId() {
        return USER_ID.get();
    }

    /** 清理，防止内存泄漏和线程复用导致的串号（拦截器 afterCompletion 调用） */
    public static void remove() {
        USER_ID.remove();
    }
}
