// ============================================================================
// 文件：chatweb-server/src/main/java/com/example/chat/config/BeanConfig.java
// 作用：注册一些"工具类"到 Spring 容器，供其它地方 @Autowired 注入使用。
// ----------------------------------------------------------------------------
// 技术栈说明（通俗版）：
//   @Bean 注解 = "把一个对象交给 Spring 容器管理"。
//   被 @Bean 标注的方法返回的对象，会成为 Spring 容器里的一个单例（默认全局唯一），
//   之后任何类里写 @Autowired 就能拿到同一个实例，不用自己 new。
//
//   这里注册 BCryptPasswordEncoder 的原因：
//     1) 统一一个实例，避免到处 new（它内部持有随机盐生成器，复用更高效）；
//     2) 依赖注入让代码更符合 Spring 风格，测试时也方便替换。
// ============================================================================
package com.example.chat.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
public class BeanConfig {

    /**
     * BCrypt 密码加密器：
     * - encode(明文)  -> 生成密文（不可逆，且每次结果不同，因为含随机盐）
     * - matches(明文, 密文) -> 校验明文是否匹配
     * 密码永远只存密文，登录时用 matches 校验，绝不存明文、也绝不"解密"。
     */
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
