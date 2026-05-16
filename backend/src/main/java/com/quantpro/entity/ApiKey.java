package com.quantpro.entity;

import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** 用户绑定的交易所 API 密钥；敏感字段为 AES-GCM 密文存储。 */
@Getter
@Setter
@Entity
@Table(name = "api_keys")
public class ApiKey {

    /** 数据库主键，自增。 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /** 业务主键，如 {@code ak_xxxxxxxxxx}。 */
    @Column(name = "key_id", nullable = false, unique = true, length = 32)
    private String keyId;

    /** 所属用户 {@code uid}。 */
    @Column(name = "user_uid", nullable = false, length = 32)
    private String userUid;

    /** 交易所代码小写：{@code okx}、{@code binance} 等。 */
    @Column(nullable = false, length = 32)
    private String exchange;

    /** 交易所展示名称。 */
    @Column(name = "exchange_name", length = 64)
    private String exchangeName = "";

    /** 用户自定义备注名。 */
    @Column(name = "remark_name", length = 64)
    private String remarkName = "";

    /** API Key 密文（AES-GCM + Base64）。 */
    @Column(name = "api_key_encrypted", nullable = false, columnDefinition = "TEXT")
    private String apiKeyEncrypted;

    /** Secret Key 密文。 */
    @Column(name = "secret_key_encrypted", nullable = false, columnDefinition = "TEXT")
    private String secretKeyEncrypted;

    /** OKX 等需要的 Passphrase 密文；无则空串。 */
    @Column(name = "passphrase_encrypted", columnDefinition = "TEXT")
    private String passphraseEncrypted = "";

    /** 账户类型中文描述（验钥后回填）。 */
    @Column(name = "account_type", length = 32)
    private String accountType = "";

    /** 账户类型键：{@code spot} / {@code contract} / {@code unified} 等。 */
    @Column(name = "account_type_key", length = 16)
    private String accountTypeKey = "";

    /** 是否启用该 Key。 */
    private boolean enabled = true;

    /** 运行中策略名称列表，JSON 数组存储。 */
    @Type(type = "json")
    @Column(name = "running_strategies", columnDefinition = "json")
    private List<String> runningStrategies = new ArrayList<>();

    /** 创建时间。 */
    @Column(name = "created_at")
    private Instant createdAt;

    /** 最后更新时间。 */
    @Column(name = "updated_at")
    private Instant updatedAt;

    /** 插入前初始化时间与 JSON 列表。 */
    @PrePersist
    public void prePersist() {
        Instant n = Instant.now();
        if (createdAt == null) {
            createdAt = n;
        }
        updatedAt = n;
        if (runningStrategies == null) {
            runningStrategies = new ArrayList<>();
        }
    }

    /** 更新前刷新 {@code updated_at}。 */
    @PreUpdate
    public void preUpdate() {
        updatedAt = Instant.now();
    }
}
