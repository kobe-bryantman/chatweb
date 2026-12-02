// ============================================================================
// 文件：chatweb-server/src/main/java/com/example/chat/ChatWebApplication.java
// 作用：Spring Boot 项目的"入口类"（启动类）。运行这个类的 main 方法，整个后端就启动了。
// ----------------------------------------------------------------------------
// 技术栈说明（通俗版）：
//   - @SpringBootApplication 是 Spring Boot 最核心的注解，它等于三个注解的组合：
//       1) @SpringBootConfiguration : 标记这是一个配置类
//       2) @EnableAutoConfiguration : 开启"自动装配"——Spring Boot 根据 pom.xml 里引入的依赖，
//          自动帮你配置好 Tomcat、数据源、Jackson 等，这就是"约定大于配置"的核心。
//       3) @ComponentScan          : 自动扫描本类所在包及其子包下的所有 @Controller/@Service/@Component，
//          把它们注册成 Spring 容器里的 Bean（对象），实现"依赖注入"。
//   - @MapperScan("com.example.chat.mapper")：告诉 MyBatis-Plus 去哪个包下扫描 Mapper 接口，
//     并生成它们的实现类（动态代理），这样 Service 里 @Autowired 注入 Mapper 才能工作。
// ============================================================================
package com.example.chat;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.example.chat.mapper")
public class ChatWebApplication {

    public static void main(String[] args) {
        // SpringApplication.run：启动 Spring 容器 + 内嵌 Tomcat + 完成所有初始化。
        // 启动成功后，就可以通过 http://localhost:8080/api/... 访问接口了。
        SpringApplication.run(ChatWebApplication.class, args);
    }
}
