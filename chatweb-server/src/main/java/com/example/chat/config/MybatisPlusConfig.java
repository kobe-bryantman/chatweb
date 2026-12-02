// ============================================================================
// 文件：chatweb-server/src/main/java/com/example/chat/config/MybatisPlusConfig.java
// 作用：MyBatis-Plus 的配置类，注册"分页插件"。
// ----------------------------------------------------------------------------
// 技术栈说明（通俗版）：
//   MyBatis-Plus 默认情况下，用 BaseMapper 自带的分页 selectPage 是不生效的
//   （返回的是全部数据，没有真正 limit）。原因：分页需要拦截 SQL 并改写（加上 LIMIT）。
//
//   PaginationInnerInterceptor 就是一个"SQL 拦截器"：
//     它在 SQL 真正执行前，根据传入的页码和每页条数，自动往 SQL 后面追加 LIMIT x,y，
//     实现真正的物理分页。DbType.MYSQL 告诉它按 MySQL 语法改写。
//   本项目目前主要用游标分页（按消息 id 分页），但好友/歌单等列表将来可能用到分页，
//   所以按规范先注册好，避免用到时才发现没配。
// ============================================================================
package com.example.chat.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MybatisPlusConfig {

    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        // 注册分页插件，指定数据库类型为 MySQL
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        return interceptor;
    }
}
