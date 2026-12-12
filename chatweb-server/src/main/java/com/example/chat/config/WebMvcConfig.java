// ============================================================================
// 文件：chatweb-server/src/main/java/com/example/chat/config/WebMvcConfig.java
// 作用：Web 层配置类，做两件事：注册登录拦截器、把 /uploads 映射到本地磁盘。
// ----------------------------------------------------------------------------
// 技术栈说明（通俗版）：
//   - 拦截器注册：见 JwtInterceptor 的说明。
//   - 静态资源映射：
//       数据库里存的是相对路径 /uploads/avatar/xxx.png，
//       但磁盘上的真实位置是 ./uploads/avatar/xxx.png。
//       我们通过 addResourceHandler("/uploads/**") + addResourceLocations("file:绝对路径/")
//       告诉 Spring：凡是浏览器请求 /uploads/** 的，直接去磁盘那个目录取文件返回。
//       这样前端 <img src="/uploads/avatar/xxx.png"> 就能显示头像了。
// ============================================================================
package com.example.chat.config;

import com.example.chat.interceptor.JwtInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private JwtInterceptor jwtInterceptor;

    /** 上传根目录，从 application.yml 的 app.upload-dir 读取 */
    @Value("${app.upload-dir}")
    private String uploadDir;

    /**
     * 注册拦截器：拦截所有 /api/** 接口，这代表像换头像这类操作都必须先登录/api/users/avatar前面得带api
     * 但放行登录 /api/auth/login 和注册 /api/auth/register（这两个无需登录）。
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/api/**")//‘**’表示匹配任意多层路径
                .excludePathPatterns("/api/auth/login", "/api/auth/register");
    }
/**addInterceptor(jwtInterceptor)把拦截器对象挂进拦截器链
 *"addPathPatterns(""/api/**"")"只拦 /api/ 开头的请求，** 表示任意多层路径，黑名单写法
 *excludePathPatterns(...)登录、注册必须放行——用户还没 token 的时候，不能要求他带 token
 * 相当于/api/**形式的全部拦截，单独放行"/api/auth/login", "/api/auth/register"
 * 因为登录时需要调用，如果全部拦截就不能正常注册和登录
 * 前面的确保未登录时类似于头像等数据请求都会被拦截
 * /

 /**
     * 静态资源映射：把 URL /uploads/** 映射到本地磁盘的上传目录。
     * 用 Paths.toUri() 生成规范的 file:/// 地址，跨平台（Windows/Linux）都不会出错。
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 用 Paths.toUri() 生成规范的 file:/// 地址，跨平台都不会出错。
        // 注意：1) upload-dir 必须是不含中文/空格的路径，否则 URI 编码后 Spring 可能解析失败；
        //       2) 必须以 / 结尾，否则 Spring 拼接 avatar/xxx.png 时会丢掉上一级目录。
        //规范化文件位置用来找上传头像等文件位置
        String location = Paths.get(uploadDir).toAbsolutePath().normalize().toUri().toString();
        if (!location.endsWith("/")) {
            location = location + "/";
        }
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(location);
    }
}
/**浏览器请求 /uploads/avatar/abc.png
 → 匹配到 /uploads/** 这个 handler
 → 剥掉前缀，剩下 avatar/abc.png
 → 拼到 location 后面：file:///D:/chatweb-uploads/ + avatar/abc.png
 → 读这个文件，按扩展名设置 Content-Type: image/png
 → 把字节流写回浏览器
 * */