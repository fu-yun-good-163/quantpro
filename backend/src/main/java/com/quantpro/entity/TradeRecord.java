package com.quantpro.entity;

import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/** 用户逐笔成交/订单记录表 {@code trade_records}。 */
@Getter
@Setter
@Entity
@Table(name = "trade_records")
public class TradeRecord {

    /** 数据库主键，自增。 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /** 业务订单号，唯一。 */
    @Column(name = "record_id", nullable = false, unique = true, length = 32)
    private String recordId;

    /** 所属用户 {@code uid}。 */
    @Column(name = "user_uid", nullable = false, length = 32)
    private String userUid;

    /** 交易对，如 BTC/USDT。 */
    @Column(nullable = false, length = 32)
    private String symbol;

    /** 买卖方向：{@code buy} / {@code sell}。 */
    @Column(nullable = false, length = 8)
    private String side;

    /** 成交价格字符串。 */
    @Column(length = 32)
    private String price = "0";

    /** 成交数量字符串。 */
    @Column(length = 32)
    private String amount = "0";

    /** 成交金额字符串。 */
    @Column(length = 32)
    private String total = "0";

    /** 订单状态：如已成交、部分成交等。 */
    @Column(length = 16)
    private String status = "filled";

    /** 交易所代码。 */
    @Column(length = 32)
    private String exchange = "";

    /** 关联策略名称（展示用）。 */
    @Column(name = "strategy_name", length = 128)
    private String strategyName = "";

    /** 成交/记录创建时间。 */
    @Column(name = "created_at")
    private Instant createdAt;

    /** 新建记录时若未设置创建时间则填当前时刻。 */
    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}
