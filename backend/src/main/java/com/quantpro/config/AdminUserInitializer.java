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
public class AdminUserInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        String adminEmail = "admin@quantpro.com";
        if (!userRepository.findByEmail(adminEmail).isPresent()) {
            User user = new User();
            user.setUid("admin_" + UUID.randomUUID().toString().replace("-", "").substring(0, 8));
            user.setEmail(adminEmail);
            user.setPasswordHash(passwordEncoder.encode("admin123"));
            user.setNickname("系统管理员");
            user.setVip(true);
            user.setAuthStatus(2);
            user.setActive(true);
            user.setInviteCode(UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase());
            user.setTotalAsset("999999.99");
            user.setProfitRate(99.9);
            user.setRank(1);
            user.setTodayProfit(9999.0);
            user.setTodayRate(9.99);
            userRepository.save(user);
            log.info("========================================");
            log.info("管理员账号已创建:");
            log.info("邮箱: admin@quantpro.com");
            log.info("密码: admin123");
            log.info("========================================");
        } else {
            log.info("管理员账号已存在，跳过创建");
        }
    }
}
