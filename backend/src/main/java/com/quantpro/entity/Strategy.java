package com.quantpro.entity;

import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** 策略广场上架策略元数据（收益率、风险、支持交易所等为展示/校验用）。 */
@Getter
@Setter
@Entity
@Table(name = "strategies")
public class Strategy {

    /** 数据库主键，自增。 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /** 策略业务 ID，唯一。 */
    @Column(name = "strategy_id", nullable = false, unique = true, length = 32)
    private String strategyId;

    /** 策略名称。 */
    @Column(nullable = false, length = 128)
    private String name;

    /** 策略分类：趋势、网格、套利、AI 等。 */
    @Column(length = 32)
    private String category = "trend";

    /** 策略说明文案。 */
    @Column(columnDefinition = "TEXT")
    private String description = "";

    /** 展示用总收益率（%）。 */
    @Column(name = "profit_rate")
    private Double profitRate = 0.0;

    /** 展示用最大回撤（%）。 */
    @Column(name = "max_drawdown")
    private Double maxDrawdown = 0.0;

    /** 跟随人数统计。 */
    private Integer followers = 0;

    /** 月均收益率（%）等展示字段。 */
    @Column(name = "monthly_return")
    private Double monthlyReturn = 0.0;

    /** 风险等级：{@code low} / {@code medium} / {@code high}。 */
    @Column(name = "risk_level", length = 16)
    private String riskLevel = "medium";

    /** 支持的账户类型：现货、合约或两者。 */
    @Column(name = "account_type_support", length = 16)
    private String accountTypeSupport = "both";

    /** 支持的交易所代码列表，JSON 数组。 */
    @Type(type = "json")
    @Column(name = "supported_exchanges", columnDefinition = "json")
    private List<String> supportedExchanges = new ArrayList<>();

    /** 最低跟单金额（美元等，业务约定）。 */
    @Column(name = "min_amount")
    private Double minAmount = 100.0;

    /** 是否上架展示。 */
    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    /** 创建时间。 */
    @Column(name = "created_at")
    private Instant createdAt;

    /** 最后更新时间。 */
    @Column(name = "updated_at")
    private Instant updatedAt;

    /** 插入前初始化时间与 JSON。 */
    @PrePersist
    public void prePersist() {
        Instant n = Instant.now();
        if (createdAt == null) {
            createdAt = n;
        }
        updatedAt = n;
        if (supportedExchanges == null) {
            supportedExchanges = new ArrayList<>();
        }
    }

    /** 更新前刷新 {@code updated_at}。 */
    @PreUpdate
    public void preUpdate() {
        updatedAt = Instant.now();
    }
}
