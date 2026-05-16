package com.quantpro.entity;

import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/** 按日聚合的收益明细，供资产页图表/列表展示。 */
@Getter
@Setter
@Entity
@Table(name = "profit_records")
public class ProfitRecord {

    /** 数据库主键，自增。 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /** 所属用户 {@code uid}。 */
    @Column(name = "user_uid", nullable = false, length = 32)
    private String userUid;

    /** 收益日期，如 {@code 2026-03-23}。 */
    @Column(nullable = false, length = 12)
    private String date;

    /** 当日收益金额。 */
    private Double profit = 0.0;

    /** 当日收益率。 */
    private Double rate = 0.0;

    /** 关联策略名称。 */
    @Column(name = "strategy_name", length = 128)
    private String strategyName = "";

    /** 行创建时间。 */
    @Column(name = "created_at")
    private Instant createdAt;

    /** 插入前默认创建时间。 */
    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}
