package com.quantpro.web;

import com.quantpro.api.ApiResponse;
import com.quantpro.entity.User;
import com.quantpro.repo.UserRepository;
import com.quantpro.security.JwtService;
import com.quantpro.service.EmailCodeService;
import javax.validation.Valid;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 认证：登录、注册、验证码、忘记/重置密码、登出（JWT 无状态，登出仅语义接口）。
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    /** 用户数据。 */
    private final UserRepository userRepository;
    /** 密码哈希与校验。 */
    private final PasswordEncoder passwordEncoder;
    /** JWT 签发。 */
    private final JwtService jwtService;
    /** 邮箱验证码。 */
    private final EmailCodeService emailCodeService;

    @PostMapping("/login")
    @Transactional(readOnly = true)
    public ApiResponse<Map<String, Object>> login(@Valid @RequestBody LoginReq body) {
        User user = userRepository.findByEmail(body.getEmail().trim().toLowerCase()).orElse(null);
        if (user == null || !passwordEncoder.matches(body.getPassword(), user.getPasswordHash())) {
            return ApiResponse.fail(1001, "邮箱或密码错误");
        }
        if (!user.isActive()) {
            return ApiResponse.fail(1005, "账号已被封禁，请联系客服");
        }
        String token = jwtService.createToken(user.getUid());
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("token", token);
        data.put("userInfo", userBrief(user));
        return ApiResponse.ok(data);
    }

    @PostMapping("/register")
    @Transactional
    public ApiResponse<Map<String, Object>> register(@Valid @RequestBody RegisterReq body) {
        String email = body.getEmail().trim().toLowerCase();
        if (userRepository.findByEmail(email).isPresent()) {
            return ApiResponse.fail(1003, "该邮箱已注册，请直接登录");
        }
        if (!emailCodeService.verify(email, body.getEmailCode(), "register")) {
            return ApiResponse.fail(1002, "验证码错误或已过期");
        }
        if (body.getInviteCode() != null && !body.getInviteCode().trim().isEmpty()) {
            if (!userRepository.findByInviteCode(body.getInviteCode().trim()).isPresent()) {
                return ApiResponse.fail(1004, "邀请码无效");
            }
        }
        User user = new User();
        user.setUid("u_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12));
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(body.getPassword()));
        user.setInviteCode(UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase());
        user.setInvitedBy(body.getInviteCode() == null ? "" : body.getInviteCode().trim());
        userRepository.save(user);

        String token = jwtService.createToken(user.getUid());
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("token", token);
        data.put("userInfo", userBrief(user));
        return ApiResponse.ok(data);
    }

    @PostMapping("/send-code")
    @Transactional
    public ApiResponse<Map<String, Integer>> sendCode(@Valid @RequestBody SendCodeReq body) {
        try {
            int sec = emailCodeService.sendCode(body.getEmail().trim().toLowerCase(), body.getType());
            Map<String, Integer> exp = new LinkedHashMap<String, Integer>();
            exp.put("expireSeconds", sec);
            return ApiResponse.ok(exp);
        } catch (IllegalArgumentException e) {
            return ApiResponse.fail(9001, e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail(9999, "邮件发送失败，请稍后重试");
        }
    }

    @PostMapping("/forgot-password")
    @Transactional(readOnly = true)
    public ApiResponse<Void> forgotPassword(@Valid @RequestBody ForgotReq body) {
        userRepository.findByEmail(body.getEmail().trim().toLowerCase()).ifPresent(u -> {
            try {
                emailCodeService.sendCode(body.getEmail().trim().toLowerCase(), "reset");
            } catch (Exception ignored) {
            }
        });
        return ApiResponse.ok(null);
    }

    @PostMapping("/reset-password")
    @Transactional
    public ApiResponse<Void> resetPassword(@Valid @RequestBody ResetReq body) {
        String email = body.getEmail().trim().toLowerCase();
        if (!emailCodeService.verify(email, body.getEmailCode(), "reset")) {
            return ApiResponse.fail(1002, "验证码错误或已过期");
        }
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) {
            return ApiResponse.fail(1001, "用户不存在");
        }
        user.setPasswordHash(passwordEncoder.encode(body.getNewPassword()));
        userRepository.save(user);
        return ApiResponse.ok(null);
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        return ApiResponse.ok(null);
    }

    /** 登录/注册成功时返回给前端的精简用户信息（不含资产排行等扩展字段）。 */
    static Map<String, Object> userBrief(User user) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("uid", user.getUid());
        m.put("nickname", user.getNickname());
        m.put("email", user.getEmail());
        m.put("avatar", user.getAvatar());
        m.put("isVip", user.isVip());
        m.put("authStatus", user.getAuthStatus());
        m.put("expireDate", user.getVipExpireDate());
        return m;
    }

    /** 登录请求体。 */
    @Data
    public static class LoginReq {
        /** 邮箱。 */
        @Email
        @NotBlank
        private String email;
        /** 明文密码。 */
        @NotBlank
        private String password;
    }

    /** 注册请求体。 */
    @Data
    public static class RegisterReq {
        /** 注册邮箱。 */
        @Email
        @NotBlank
        private String email;
        /** 登录密码。 */
        @NotBlank
        private String password;
        /** 邮箱收到的验证码。 */
        @NotBlank
        private String emailCode;
        /** 选填：他人邀请码。 */
        private String inviteCode = "";
    }

    /** 发送邮箱验证码请求体。 */
    @Data
    public static class SendCodeReq {
        /** 目标邮箱。 */
        @Email
        @NotBlank
        private String email;
        /** 场景类型：{@code register}、{@code reset} 等。 */
        private String type = "register";
    }

    /** 忘记密码：仅触发发 reset 验证码（邮箱存在与否不区分提示）。 */
    @Data
    public static class ForgotReq {
        /** 账号邮箱。 */
        @Email
        @NotBlank
        private String email;
    }

    /** 重置密码请求体。 */
    @Data
    public static class ResetReq {
        /** 账号邮箱。 */
        @Email
        @NotBlank
        private String email;
        /** 邮箱验证码。 */
        @NotBlank
        private String emailCode;
        /** 新密码明文。 */
        @NotBlank
        private String newPassword;
    }
}
