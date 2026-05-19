package com.quantpro.entity;

import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/** 用户主表：登录凭证、VIP/KYC 标记、资产快照字段等。 */
@Getter
@Setter
@Entity
@Table(name = "users")
public class User {

    /** 数据库主键，自增。 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /** 业务用户唯一标识，如 {@code u_xxxxxxxxxxxx}。 */
    @Column(nullable = false, unique = true, length = 32)
    private String uid;

    /** 登录邮箱，唯一。 */
    @Column(nullable = false, unique = true, length = 128)
    private String email;

    /** BCrypt 等算法哈希后的密码，不落明文。 */
    @Column(name = "password_hash", nullable = false, length = 256)
    private String passwordHash;

    /** 展示用昵称。 */
    @Column(length = 64)
    private String nickname = "QuantPro用户";

    /** 头像 URL 或资源地址。 */
    @Column(length = 512)
    private String avatar = "";

    /** 是否 VIP 会员。 */
    @Column(name = "is_vip", nullable = false)
    private boolean vip;

    /** 实名认证状态：0=未提交，1=待审核，2=已通过，3=已拒绝。 */
    @Column(name = "is_auth", nullable = false)
    private int authStatus;

    /** 真实姓名。 */
    @Column(name = "real_name", length = 64)
    private String realName = "";

    /** 身份证号码。 */
    @Column(name = "id_card", length = 32)
    private String idCard = "";

    /** 认证拒绝原因。 */
    @Column(name = "auth_reject_reason", length = 256)
    private String authRejectReason = "";

    /** 认证提交时间。 */
    @Column(name = "auth_submitted_at")
    private Instant authSubmittedAt;

    /** 账号是否可用；{@code false} 表示封禁。 */
    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    /** VIP 到期日期字符串，格式由业务约定。 */
    @Column(name = "vip_expire_date", length = 20)
    private String vipExpireDate = "";

    /** 用户自己的邀请码，供他人注册时填写。 */
    @Column(name = "invite_code", length = 16)
    private String inviteCode = "";

    /** 注册时填写的邀请人邀请码。 */
    @Column(name = "invited_by", length = 16)
    private String invitedBy = "";

    /** 总资产快照字符串，由定时任务等更新。 */
    @Column(name = "total_asset", length = 32)
    private String totalAsset = "0.00";

    /** 总收益率等快照数值。 */
    @Column(name = "profit_rate")
    private Double profitRate = 0.0;

    /** 收益排名，整数名次。 */
    @Column(name = "`rank`")
    private Integer rank = 0;

    /** 当日收益金额快照。 */
    @Column(name = "today_profit")
    private Double todayProfit = 0.0;

    /** 当日收益率快照。 */
    @Column(name = "today_rate")
    private Double todayRate = 0.0;

    /** 记录创建时间（UTC）。 */
    @Column(name = "created_at")
    private Instant createdAt;

    /** 记录最后更新时间（UTC）。 */
    @Column(name = "updated_at")
    private Instant updatedAt;

    /** 首次插入时补齐创建/更新时间。 */
    @PrePersist
    public void prePersist() {
        Instant n = Instant.now();
        if (createdAt == null) {
            createdAt = n;
        }
        updatedAt = n;
    }

    /** 每次更新时刷新 {@code updated_at}。 */
    @PreUpdate
    public void preUpdate() {
        updatedAt = Instant.now();
    }
}
