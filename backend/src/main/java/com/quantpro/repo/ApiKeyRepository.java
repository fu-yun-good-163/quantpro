package com.quantpro.repo;

import com.quantpro.entity.ApiKey;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * 用户 API Key 表 {@link com.quantpro.entity.ApiKey} 数据访问。
 */
public interface ApiKeyRepository extends JpaRepository<ApiKey, Integer> {

    /** 某用户全部 Key，按创建时间倒序。 */
    List<ApiKey> findByUserUidOrderByCreatedAtDesc(String userUid);

    /** 某用户已绑定 Key 数量（VIP 限额等）。 */
    long countByUserUid(String userUid);

    /** 按业务 id 与用户 uid 精确定位一条记录（权限校验）。 */
    Optional<ApiKey> findByKeyIdAndUserUid(String keyId, String userUid);

    /** 仅按业务 id 查找（跟单关联 Key 等场景）。 */
    Optional<ApiKey> findByKeyId(String keyId);
}
