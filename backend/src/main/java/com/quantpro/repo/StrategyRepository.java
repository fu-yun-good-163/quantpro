package com.quantpro.repo;

import com.quantpro.entity.Strategy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

/**
 * 策略广场表 {@link com.quantpro.entity.Strategy} 数据访问。
 */
public interface StrategyRepository extends JpaRepository<Strategy, Integer> {

    /** 上架且匹配业务 strategyId 的一条。 */
    @Query("SELECT s FROM Strategy s WHERE s.strategyId = :strategyId AND s.active = true")
    Optional<Strategy> findByStrategyIdAndActiveTrue(@Param("strategyId") String strategyId);

    /** 上架且指定分类的分页列表。 */
    @Query("SELECT s FROM Strategy s WHERE s.active = true AND s.category = :category")
    Page<Strategy> findByActiveTrueAndCategory(@Param("category") String category, Pageable pageable);

    /** 上架策略分页（不按分类过滤）。 */
    @Query("SELECT s FROM Strategy s WHERE s.active = true")
    Page<Strategy> findByActiveTrue(Pageable pageable);

    /** 上架且指定分类的总条数。 */
    @Query("SELECT COUNT(s) FROM Strategy s WHERE s.active = true AND s.category = :category")
    long countByActiveTrueAndCategory(@Param("category") String category);

    /** 上架策略总条数。 */
    @Query("SELECT COUNT(s) FROM Strategy s WHERE s.active = true")
    long countByActiveTrue();

    /** 按业务 strategyId 查找（含下架，用于跟单关联展示等）。 */
    Optional<Strategy> findByStrategyId(String strategyId);

    /** 按状态分页查询。 */
    Page<Strategy> findByStatus(String status, Pageable pageable);

    /** 按状态和分类分页查询。 */
    Page<Strategy> findByStatusAndCategory(String status, String category, Pageable pageable);

    /** 按状态统计。 */
    long countByStatus(String status);

    /** 按状态和分类统计。 */
    long countByStatusAndCategory(String status, String category);

    /** 按分类分页查询（所有状态）。 */
    Page<Strategy> findByCategory(String category, Pageable pageable);

    /** 按分类统计（所有状态）。 */
    long countByCategory(String category);
}
