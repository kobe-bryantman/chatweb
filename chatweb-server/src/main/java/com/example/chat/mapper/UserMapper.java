// ============================================================================
// 文件：chatweb-server/src/main/java/com/example/chat/mapper/UserMapper.java
// 作用：用户表的数据访问接口（Mapper）。
// ----------------------------------------------------------------------------
// 技术栈说明（通俗版）：
//   MyBatis-Plus 里，只要让接口继承 BaseMapper<T>，就自动获得了一堆现成方法：
//   insert / deleteById / updateById / selectById / selectList / selectPage ...
//   我们不需要写任何 SQL 就能完成单表增删改查。
//   需要自定义 SQL 时，用 @Select 注解直接写即可（如下面的 selectMaxAccount）。
//   这个接口会在启动时被 @MapperScan 扫描到，由 MyBatis-Plus 生成动态代理实现类。
// ============================================================================
package com.example.chat.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.chat.entity.User;
import org.apache.ibatis.annotations.Select;

public interface UserMapper extends BaseMapper<User> {

    /**
     * 查询当前最大的账号（account 是十位数字字符串，直接取 MAX 即可）。
     * 注册时用它 +1 生成新账号。
     * 注意：这里用 #{...} 没有参数，纯查询，不存在 SQL 注入风险。
     */
    @Select("SELECT MAX(account) FROM t_user")
    String selectMaxAccount();
}
