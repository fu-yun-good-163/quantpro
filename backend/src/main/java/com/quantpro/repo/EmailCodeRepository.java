package com.quantpro.repo;

import com.quantpro.entity.EmailCode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;

/**
 * 邮箱验证码表 {@link com.quantpro.entity.EmailCode} 数据访问。
 */
public interface EmailCodeRepository extends JpaRepository<EmailCode, Integer> {

    /**
     * 某邮箱在某类型下、指定时间之后是否已有发送记录（用于 60 秒限流）。
     *
     * @param after 仅查询创建时间晚于该时刻的记录
     */
    Optional<EmailCode> findFirstByEmailAndTypeAndCreatedAtAfterOrderByCreatedAtDesc(
            String email, String type, Instant after);

    /**
     * 匹配邮箱、验证码、类型且未使用、仍有效的最新一条（校验用）。
     *
     * @param used 通常为 {@code "0"} 表示未消费
     * @param now  当前时间，需早于 {@link EmailCode#getExpireAt()}
     */
    Optional<EmailCode> findFirstByEmailAndCodeAndTypeAndUsedAndExpireAtAfter(
            String email, String code, String type, String used, Instant now);
}
