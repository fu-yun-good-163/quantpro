package com.quantpro.web;

import com.quantpro.api.ApiResponse;
import com.quantpro.config.CurrentUser;
import com.quantpro.entity.User;
import com.quantpro.repo.UserRepository;
import javax.validation.Valid;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.validation.constraints.NotBlank;

/** 当前用户资料：查询与更新昵称、头像等。 */
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    /** 用户持久化。 */
    private final UserRepository userRepository;

    @GetMapping("/info")
    @Transactional(readOnly = true)
    public ApiResponse<Map<String, Object>> info(@CurrentUser User user) {
        return ApiResponse.ok(userFull(user));
    }

    @PutMapping("/info")
    @Transactional
    public ApiResponse<Map<String, Object>> update(@CurrentUser User user, @Valid @RequestBody UpdateUserReq body) {
        if (body.getNickname() != null) {
            user.setNickname(body.getNickname());
        }
        if (body.getAvatar() != null) {
            user.setAvatar(body.getAvatar());
        }
        userRepository.save(user);
        return ApiResponse.ok(userFull(userRepository.findById(user.getId()).orElseThrow(
                () -> new IllegalStateException("user missing"))));
    }

    /** 「我的」页需要的完整用户字段，含资产快照与排行。 */
    static Map<String, Object> userFull(User user) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("uid", user.getUid());
        m.put("nickname", user.getNickname());
        m.put("email", user.getEmail());
        m.put("avatar", user.getAvatar());
        m.put("isVip", user.isVip());
        m.put("authStatus", user.getAuthStatus());
        m.put("realName", user.getRealName());
        m.put("idCard", user.getIdCard());
        m.put("authRejectReason", user.getAuthRejectReason());
        m.put("authSubmittedAt", user.getAuthSubmittedAt() != null ? user.getAuthSubmittedAt().toString() : "");
        m.put("expireDate", user.getVipExpireDate());
        m.put("totalAsset", user.getTotalAsset());
        m.put("profitRate", user.getProfitRate());
        m.put("rank", user.getRank() == null ? 0 : user.getRank());
        m.put("todayProfit", user.getTodayProfit());
        m.put("todayRate", user.getTodayRate());
        return m;
    }

    /** 更新个人资料请求体，字段均可选。 */
    @Data
    public static class UpdateUserReq {
        /** 新昵称。 */
        private String nickname;
        /** 新头像地址。 */
        private String avatar;
    }

    @PostMapping("/auth")
    @Transactional
    public ApiResponse<Map<String, Object>> submitAuth(@CurrentUser User user, @Valid @RequestBody AuthReq body) {
        if (user.getAuthStatus() == 1) {
            return ApiResponse.fail(2001, "认证审核中，不可重复提交");
        }
        if (user.getAuthStatus() == 2) {
            return ApiResponse.fail(2002, "认证已通过，不可修改");
        }
        // 0=未提交、3=已驳回，允许提交/重新提交

        user.setRealName(body.getRealName().trim());
        user.setIdCard(body.getIdCard().trim());
        user.setAuthStatus(1);
        user.setAuthSubmittedAt(Instant.now());
        user.setAuthRejectReason("");
        userRepository.save(user);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("authStatus", user.getAuthStatus());
        result.put("realName", user.getRealName());
        result.put("idCard", user.getIdCard());
        result.put("authSubmittedAt", user.getAuthSubmittedAt().toString());
        return ApiResponse.ok(result);
    }

    @GetMapping("/auth")
    @Transactional(readOnly = true)
    public ApiResponse<Map<String, Object>> getAuthInfo(@CurrentUser User user) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("authStatus", user.getAuthStatus());
        result.put("realName", user.getRealName());
        result.put("idCard", user.getIdCard());
        result.put("authRejectReason", user.getAuthRejectReason());
        result.put("authSubmittedAt", user.getAuthSubmittedAt() != null ? user.getAuthSubmittedAt().toString() : "");
        return ApiResponse.ok(result);
    }

    /** 实名认证提交请求体。 */
    @Data
    public static class AuthReq {
        @NotBlank(message = "真实姓名不能为空")
        private String realName;

        @NotBlank(message = "身份证号不能为空")
        private String idCard;
    }
}
