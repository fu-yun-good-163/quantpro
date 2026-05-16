package com.quantpro.repo;

import com.quantpro.entity.Strategy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * 策略广场表 {@link com.quantpro.entity.Strategy} 数据访问。
 */
public interface StrategyRepository extends JpaRepository<Strategy, Integer> {

    /** 上架且匹配业务 strategyId 的一条。 */
    Optional<Strategy> findByStrategyIdAndActiveTrue(String strategyId);

    /** 上架且指定分类的分页列表。 */
    Page<Strategy> findByActiveTrueAndCategory(String category, Pageable pageable);

    /** 上架策略分页（不按分类过滤）。 */
    Page<Strategy> findByActiveTrue(Pageable pageable);

    /** 上架且指定分类的总条数。 */
    long countByActiveTrueAndCategory(String category);

    /** 上架策略总条数。 */
    long countByActiveTrue();

    /** 按业务 strategyId 查找（含下架，用于跟单关联展示等）。 */
    Optional<Strategy> findByStrategyId(String strategyId);
}
