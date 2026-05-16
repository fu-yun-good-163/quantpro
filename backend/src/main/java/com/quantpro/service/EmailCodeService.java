package com.quantpro.service;

import com.quantpro.entity.EmailCode;
import com.quantpro.repo.EmailCodeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 邮箱验证码：限流写库后发信；校验通过后标记已使用。
 */
@Service
@RequiredArgsConstructor
public class EmailCodeService {

    /** 验证码持久化。 */
    private final EmailCodeRepository emailCodeRepository;
    /** Spring 邮件发送器。 */
    private final JavaMailSender mailSender;
    /** 读取 {@code spring.mail.username} 等配置。 */
    private final org.springframework.core.env.Environment env;

    /** 生成验证码并入库，尝试发邮件；返回有效秒数。同一邮箱同类 60 秒内重复调用会抛 {@link IllegalArgumentException}。 */
    @Transactional
    public int sendCode(String email, String type) {
        Instant cutoff = Instant.now().minus(60, ChronoUnit.SECONDS);
        if (emailCodeRepository.findFirstByEmailAndTypeAndCreatedAtAfterOrderByCreatedAtDesc(email, type, cutoff)
                .isPresent()) {
            throw new IllegalArgumentException("发送太频繁，请稍后再试");
        }
        String code = String.format("%06d", ThreadLocalRandom.current().nextInt(1_000_000));
        int expireSeconds = 300;
        EmailCode row = new EmailCode();
        row.setEmail(email);
        row.setCode(code);
        row.setType(type);
        row.setExpireAt(Instant.now().plus(expireSeconds, ChronoUnit.SECONDS));
        row.setUsed("0");
        emailCodeRepository.save(row);

        String from = env.getProperty("spring.mail.username", "");
        if (from == null || from.trim().isEmpty()) {
            return expireSeconds;
        }
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(from);
            msg.setTo(email);
            msg.setSubject("QuantPro 验证码");
            msg.setText("您的验证码是：" + code + "，5 分钟内有效，请勿泄露给他人。");
            mailSender.send(msg);
        } catch (Exception ignored) {
            // SMTP 未配置或发送失败时仍返回过期时间（开发环境）
        }
        return expireSeconds;
    }

    /** 校验未使用且未过期的验证码，通过后标记为已使用。 */
    @Transactional
    public boolean verify(String email, String code, String type) {
        Optional<EmailCode> opt = emailCodeRepository.findFirstByEmailAndCodeAndTypeAndUsedAndExpireAtAfter(
                email, code, type, "0", Instant.now());
        if (!opt.isPresent()) {
            return false;
        }
        EmailCode row = opt.get();
        row.setUsed("1");
        emailCodeRepository.save(row);
        return true;
    }
}
