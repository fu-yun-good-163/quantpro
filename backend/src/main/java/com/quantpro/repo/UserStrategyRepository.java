package com.quantpro.repo;

import com.quantpro.entity.UserStrategy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * 用户跟单表 {@link com.quantpro.entity.UserStrategy} 数据访问。
 */
public interface UserStrategyRepository extends JpaRepository<UserStrategy, Integer> {

    /** 用户全部跟单，按更新时间倒序。 */
    List<UserStrategy> findByUserUidOrderByUpdatedAtDesc(String userUid);

    /** 用户指定状态的跟单列表。 */
    List<UserStrategy> findByUserUidAndStatusOrderByUpdatedAtDesc(String userUid, String status);

    /** 非 stopped 状态的跟单数（用于免费用户上限）。 */
    long countByUserUidAndStatusNot(String userUid, String status);

    /** 用户在某策略下处于 running 的一条（防重复跟随）。 */
    Optional<UserStrategy> findByUserUidAndStrategyIdAndStatus(String userUid, String strategyId, String status);

    /** 用户在某策略下非 stopped 的一条（取消跟单时定位）。 */
    Optional<UserStrategy> findByUserUidAndStrategyIdAndStatusNot(String userUid, String strategyId, String status);

    /** 按跟单 id 与用户校验归属。 */
    Optional<UserStrategy> findByFollowIdAndUserUid(String followId, String userUid);

    /** 已停止且有止损/停止原因说明的跟单，用于「止损记录」列表。 */
    @Query("SELECT u FROM UserStrategy u WHERE u.userUid = :uid AND u.status = 'stopped' AND u.stopReason <> '' ORDER BY u.stoppedAt DESC")
    Page<UserStrategy> pageStoplossByUser(@Param("uid") String userUid, Pageable pageable);
}
