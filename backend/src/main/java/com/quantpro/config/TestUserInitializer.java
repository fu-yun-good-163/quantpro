package com.quantpro.config;

import com.quantpro.entity.User;
import com.quantpro.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
@Profile("!production")
@RequiredArgsConstructor
public class TestUserInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        String testEmail = "test@quantpro.dev";
        if (!userRepository.findByEmail(testEmail).isPresent()) {
            User user = new User();
            user.setUid("u_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12));
            user.setEmail(testEmail);
            user.setPasswordHash(passwordEncoder.encode("Test123456"));
            user.setNickname("测试用户");
            user.setVip(true);
            user.setAuthStatus(2);
            user.setActive(true);
            user.setInviteCode(UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase());
            user.setTotalAsset("100000.00");
            user.setProfitRate(15.5);
            user.setRank(100);
            user.setTodayProfit(520.0);
            user.setTodayRate(0.52);
            userRepository.save(user);
            log.info("========================================");
            log.info("测试用户已创建:");
            log.info("邮箱: test@quantpro.dev");
            log.info("密码: Test123456");
            log.info("========================================");
        } else {
            log.info("测试用户已存在，跳过创建");
        }
    }
}
