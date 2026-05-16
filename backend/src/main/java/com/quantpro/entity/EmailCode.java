package com.quantpro.entity;

import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/** 邮箱验证码记录：注册/重置密码等场景，带过期时间与一次性使用标记。 */
@Getter
@Setter
@Entity
@Table(name = "email_codes")
public class EmailCode {

    /** 数据库主键，自增。 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /** 接收验证码的邮箱。 */
    @Column(nullable = false, length = 128)
    private String email;

    /** 验证码内容，通常数字串。 */
    @Column(nullable = false, length = 8)
    private String code;

    /** 业务类型：{@code register}、{@code reset} 等。 */
    @Column(length = 16)
    private String type = "register";

    /** 过期时间点（UTC）。 */
    @Column(name = "expire_at", nullable = false)
    private Instant expireAt;

    /** 是否已使用：{@code 0} 未使用，{@code 1} 已使用。 */
    @Column(length = 1)
    private String used = "0";

    /** 发送记录创建时间。 */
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
