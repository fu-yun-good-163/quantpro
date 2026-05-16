package com.quantpro.web;

import com.quantpro.api.ApiResponse;
import com.quantpro.config.CurrentUser;
import com.quantpro.entity.User;
import com.quantpro.repo.UserRepository;
import javax.validation.Valid;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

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
        m.put("isAuth", user.isAuth());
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
}
