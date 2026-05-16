package com.quantpro.entity;

import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/** 用户跟单记录：关联策略与 API Key，维护运行/暂停/停止等状态。 */
@Getter
@Setter
@Entity
@Table(name = "user_strategies")
public class UserStrategy {

    /** 数据库主键，自增。 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /** 跟单业务主键，全局唯一。 */
    @Column(name = "follow_id", nullable = false, unique = true, length = 32)
    private String followId;

    /** 所属用户 {@code uid}。 */
    @Column(name = "user_uid", nullable = false, length = 32)
    private String userUid;

    /** 关联 {@link Strategy#getStrategyId()}。 */
    @Column(name = "strategy_id", nullable = false, length = 32)
    private String strategyId;

    /** 使用的交易所 API Key 业务 ID（{@link ApiKey#getKeyId()}）。 */
    @Column(name = "api_key_id", nullable = false, length = 32)
    private String apiKeyId;

    /** 用户投入金额（展示/统计）。 */
    @Column(name = "invest_amount")
    private Double investAmount = 0.0;

    /** 当前累计收益。 */
    @Column(name = "current_profit")
    private Double currentProfit = 0.0;

    /** 当前收益率。 */
    @Column(name = "current_profit_rate")
    private Double currentProfitRate = 0.0;

    /** 最近一次启动运行的时间。 */
    @Column(name = "started_at")
    private Instant startedAt;

    /** 最近一次暂停时间。 */
    @Column(name = "paused_at")
    private Instant pausedAt;

    /** 停止跟单时间。 */
    @Column(name = "stopped_at")
    private Instant stoppedAt;

    /** 停止原因说明（如止损文案）。 */
    @Column(name = "stop_reason", length = 256)
    private String stopReason = "";

    /** 亏损率百分比等。 */
    @Column(name = "loss_rate")
    private Double lossRate = 0.0;

    /** 累计运行时长（秒）。 */
    @Column(name = "duration_seconds")
    private Integer durationSeconds = 0;

    /** 跟单状态：{@code running} / {@code paused} / {@code stopped}。 */
    @Column(length = 16)
    private String status = "running";

    /** 首次跟随时间。 */
    @Column(name = "followed_at")
    private Instant followedAt;

    /** 行级最后更新时间。 */
    @Column(name = "updated_at")
    private Instant updatedAt;

    /** 新建时默认跟随时间与更新时间。 */
    @PrePersist
    public void prePersist() {
        Instant n = Instant.now();
        if (followedAt == null) {
            followedAt = n;
        }
        updatedAt = n;
    }

    /** 每次更新刷新 {@code updated_at}。 */
    @PreUpdate
    public void preUpdate() {
        updatedAt = Instant.now();
    }
}
