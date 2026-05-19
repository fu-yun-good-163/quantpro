package com.quantpro.repo;

import com.quantpro.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * 用户表 {@link com.quantpro.entity.User} 数据访问。
 */
public interface UserRepository extends JpaRepository<User, Integer> {

    /** 按邮箱精确查找（登录）。 */
    Optional<User> findByEmail(String email);

    /** 按 uid 查找且账号为启用状态（JWT 鉴权后加载用户）。 */
    Optional<User> findByUidAndActiveTrue(String uid);

    /** 按邀请码查找邀请人（注册校验）。 */
    Optional<User> findByInviteCode(String inviteCode);

    /** 按认证状态查找用户。 */
    List<User> findByAuthStatus(int authStatus);
}
