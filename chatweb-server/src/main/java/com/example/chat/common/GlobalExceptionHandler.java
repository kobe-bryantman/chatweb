// 作用：全局异常处理器，兜底处理整个后端抛出的所有异常。
// 技术栈说明：
//   - @RestControllerAdvice = "全局的、能返回 JSON 的异常拦截器"。
//     它监听所有 Controller 里抛出的异常，按异常类型分发给对应的处理方法。
//   - 好处：Controller 里不用每个方法都 try-catch，异常在这里统一转成友好提示返回，
//     并且保证【不把堆栈信息暴露给前端】（安全要求）。
//
//   异常处理的"数据流"：
//   Service 抛异常 -> Controller 不处理继续向上抛 -> 被这里的 @ExceptionHandler 方法接住
//   -> 转成 Result 对象 -> Spring/Jackson 序列化成 JSON 返回给前端。
package com.example.chat.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@Slf4j//日志注解，方便记录异常信息
// 相当于private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
@RestControllerAdvice/**「监听 所有 Controller 抛出的异常」，
 `@Rest` 前缀表示返回值会被序列化成 JSON（等价于每个方法都加了`@ResponseBody` ）
 配合`@ExceptionHandler(各种类型错误.class)`
 声明的是「当有该类型的异常抛到这里时，用我这个方法来处理」*/
public class GlobalExceptionHandler {

    /**
     * 处理业务异常：这是我们自己在代码里 throw 的 BusinessException，
     * 把里面的 code 和 message 原样返回给前端。
     */
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusiness(BusinessException e) {
        return Result.fail(e.getCode(), e.getMessage());
    }
    //返回类型用`Result<Void>` ：泛型用`Void` 表明「这次响应没有业务数据，只有错误信息」，比`Result<Object>` 更准确地表达意图。
    //get状态码以及信息的操作在BusinessException里getter得到code，message存信息
    /**
     * 处理参数校验异常：当 DTO 上用了 @NotBlank 等注解、Controller 用了 @Valid，
     * 校验不通过时 Spring 会抛 MethodArgumentNotValidException。
     * 这里取出"第一条字段错误"作为提示返回，避免一次性返回一堆。
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleValid(MethodArgumentNotValidException e) {
        FieldError error = e.getBindingResult().getFieldError();
        String msg = error != null ? error.getDefaultMessage() : "参数校验失败";
        return Result.fail(ResultCode.PARAM_ERROR, msg);
    }

    /**
     * 处理文件过大异常：文件上传超过 application.yml 里配置的大小限制时触发。
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public Result<Void> handleUploadSize(MaxUploadSizeExceededException e) {
        return Result.fail(ResultCode.BUSINESS_ERROR, "文件过大，请检查大小限制");
    }

    /**
     * 兜底处理所有其它异常：意料之外的错误（空指针、数据库异常等）。
     * 只记录日志给开发者看，给前端返回一句模糊提示，绝不泄露堆栈细节。
     */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleOther(Exception e) {
        log.error("系统异常", e);  // 详细堆栈只打印到后端控制台日志，方便排查
        return Result.fail(ResultCode.SYSTEM_ERROR, "服务器开小差了，请稍后再试");
    }
}
