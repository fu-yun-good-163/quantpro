package com.quantpro.web;

import com.quantpro.api.ApiResponse;
import com.quantpro.config.CurrentUser;
import com.quantpro.entity.Strategy;
import com.quantpro.entity.User;
import com.quantpro.repo.StrategyRepository;
import com.quantpro.repo.UserRepository;
import javax.validation.Valid;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final StrategyRepository strategyRepository;

    @GetMapping("/users")
    @Transactional(readOnly = true)
    public ApiResponse<Map<String, Object>> getUserList(
            @CurrentUser User currentUser,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String type) {

        if (!currentUser.getUid().startsWith("admin_")) {
            return ApiResponse.fail(403, "无权限访问");
        }

        Pageable pageable = PageRequest.of(page - 1, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<User> userPage = userRepository.findAll(pageable);

        List<User> users = userPage.getContent();
        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = keyword.trim().toLowerCase();
            users = users.stream()
                    .filter(u -> u.getUid().toLowerCase().contains(kw)
                            || u.getEmail().toLowerCase().contains(kw)
                            || u.getNickname().toLowerCase().contains(kw))
                    .collect(Collectors.toList());
        }

        if (status != null && !status.trim().isEmpty()) {
            users = users.stream()
                    .filter(u -> {
                        if ("active".equals(status)) return u.isActive();
                        if ("banned".equals(status)) return !u.isActive();
                        return true;
                    })
                    .collect(Collectors.toList());
        }

        if (type != null && !type.trim().isEmpty()) {
            users = users.stream()
                    .filter(u -> {
                        if ("vip".equals(type)) return u.isVip();
                        if ("free".equals(type)) return !u.isVip();
                        return true;
                    })
                    .collect(Collectors.toList());
        }

        List<Map<String, Object>> list = users.stream()
                .map(this::convertToUserVO)
                .collect(Collectors.toList());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("list", list);
        result.put("total", userPage.getTotalElements());
        result.put("page", page);
        result.put("pageSize", pageSize);

        return ApiResponse.ok(result);
    }

    @PostMapping("/users")
    @Transactional
    public ApiResponse<Map<String, Object>> createUser(
            @CurrentUser User currentUser,
            @Valid @RequestBody CreateUserReq body) {

        if (!currentUser.getUid().startsWith("admin_")) {
            return ApiResponse.fail(403, "无权限访问");
        }

        String email = body.getEmail().trim().toLowerCase();
        if (userRepository.findByEmail(email).isPresent()) {
            return ApiResponse.fail(1003, "该邮箱已注册");
        }

        User user = new User();
        user.setUid("u_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12));
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(body.getPassword()));
        user.setNickname(body.getNickname() != null && !body.getNickname().trim().isEmpty()
                ? body.getNickname().trim() : "QuantPro用户");
        user.setInviteCode(UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase());
        user.setActive(true);
        user.setVip(false);
        user.setAuthStatus(0);

        userRepository.save(user);

        return ApiResponse.ok(convertToUserVO(user));
    }

    @PutMapping("/users/{id}/status")
    @Transactional
    public ApiResponse<Map<String, Object>> updateUserStatus(
            @CurrentUser User currentUser,
            @PathVariable Integer id,
            @RequestBody Map<String, Boolean> body) {

        if (!currentUser.getUid().startsWith("admin_")) {
            return ApiResponse.fail(403, "无权限访问");
        }

        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            return ApiResponse.fail(1001, "用户不存在");
        }

        Boolean active = body.get("active");
        if (active != null) {
            user.setActive(active);
            userRepository.save(user);
        }

        return ApiResponse.ok(convertToUserVO(user));
    }

    private Map<String, Object> convertToUserVO(User user) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", user.getId());
        m.put("uid", user.getUid());
        m.put("email", user.getEmail());
        m.put("nickname", user.getNickname());
        m.put("avatar", user.getAvatar());
        m.put("isVip", user.isVip());
        m.put("authStatus", user.getAuthStatus());
        m.put("realName", user.getRealName());
        m.put("idCard", user.getIdCard());
        m.put("authRejectReason", user.getAuthRejectReason());
        m.put("authSubmittedAt", user.getAuthSubmittedAt() != null ? user.getAuthSubmittedAt().toString() : "");
        m.put("active", user.isActive());
        m.put("vipExpireDate", user.getVipExpireDate());
        m.put("totalAsset", user.getTotalAsset());
        m.put("profitRate", user.getProfitRate());
        m.put("rank", user.getRank() == null ? 0 : user.getRank());
        m.put("todayProfit", user.getTodayProfit());
        m.put("todayRate", user.getTodayRate());
        m.put("inviteCode", user.getInviteCode());
        m.put("invitedBy", user.getInvitedBy());
        m.put("createdAt", user.getCreatedAt() != null ? user.getCreatedAt().toString() : "");
        m.put("updatedAt", user.getUpdatedAt() != null ? user.getUpdatedAt().toString() : "");
        m.put("apiKeyCount", 0);
        m.put("runningStrategies", 0);
        return m;
    }

    @Data
    public static class CreateUserReq {
        @Email
        @NotBlank
        private String email;

        @NotBlank
        private String password;

        private String nickname;
    }

    @GetMapping("/auth/list")
    @Transactional(readOnly = true)
    public ApiResponse<Map<String, Object>> getAuthList(
            @CurrentUser User currentUser,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {

        if (!currentUser.getUid().startsWith("admin_")) {
            return ApiResponse.fail(403, "无权限访问");
        }

        Pageable pageable = PageRequest.of(page - 1, pageSize, Sort.by(Sort.Direction.DESC, "authSubmittedAt"));
        Page<User> userPage = userRepository.findAll(pageable);

        List<User> users = userPage.getContent();

        if (status != null) {
            users = users.stream()
                    .filter(u -> u.getAuthStatus() == status)
                    .collect(Collectors.toList());
        } else {
            users = users.stream()
                    .filter(u -> u.getAuthStatus() > 0)
                    .collect(Collectors.toList());
        }

        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = keyword.trim().toLowerCase();
            users = users.stream()
                    .filter(u -> u.getUid().toLowerCase().contains(kw)
                            || u.getEmail().toLowerCase().contains(kw)
                            || u.getNickname().toLowerCase().contains(kw)
                            || u.getRealName().toLowerCase().contains(kw))
                    .collect(Collectors.toList());
        }

        List<Map<String, Object>> list = users.stream()
                .map(this::convertToAuthVO)
                .collect(Collectors.toList());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("list", list);
        result.put("total", users.size());
        result.put("page", page);
        result.put("pageSize", pageSize);

        return ApiResponse.ok(result);
    }

    @PutMapping("/auth/{id}/approve")
    @Transactional
    public ApiResponse<Map<String, Object>> approveAuth(
            @CurrentUser User currentUser,
            @PathVariable Integer id) {

        if (!currentUser.getUid().startsWith("admin_")) {
            return ApiResponse.fail(403, "无权限访问");
        }

        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            return ApiResponse.fail(1001, "用户不存在");
        }
        if (user.getAuthStatus() != 1) {
            return ApiResponse.fail(2003, "该用户不是待审核状态");
        }

        user.setAuthStatus(2);
        userRepository.save(user);

        return ApiResponse.ok(convertToAuthVO(user));
    }

    @PutMapping("/auth/{id}/reject")
    @Transactional
    public ApiResponse<Map<String, Object>> rejectAuth(
            @CurrentUser User currentUser,
            @PathVariable Integer id,
            @RequestBody Map<String, String> body) {

        if (!currentUser.getUid().startsWith("admin_")) {
            return ApiResponse.fail(403, "无权限访问");
        }

        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            return ApiResponse.fail(1001, "用户不存在");
        }
        if (user.getAuthStatus() != 1) {
            return ApiResponse.fail(2003, "该用户不是待审核状态");
        }

        String reason = body.get("reason");
        user.setAuthStatus(3);
        user.setAuthRejectReason(reason != null ? reason : "认证信息不符合要求");
        userRepository.save(user);

        return ApiResponse.ok(convertToAuthVO(user));
    }

    private Map<String, Object> convertToAuthVO(User user) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", user.getId());
        m.put("uid", user.getUid());
        m.put("email", user.getEmail());
        m.put("nickname", user.getNickname());
        m.put("realName", user.getRealName());
        m.put("idCard", maskIdCard(user.getIdCard()));
        m.put("authStatus", user.getAuthStatus());
        m.put("authRejectReason", user.getAuthRejectReason());
        m.put("authSubmittedAt", user.getAuthSubmittedAt() != null ? user.getAuthSubmittedAt().toString() : "");
        return m;
    }

    private String maskIdCard(String idCard) {
        if (idCard == null || idCard.length() < 8) {
            return idCard;
        }
        return idCard.substring(0, 3) + "***********" + idCard.substring(idCard.length() - 4);
    }

    private static final Map<String, String> CATEGORY_NAMES = new LinkedHashMap<String, String>();

    static {
        CATEGORY_NAMES.put("trend", "趋势跟踪");
        CATEGORY_NAMES.put("grid", "网格交易");
        CATEGORY_NAMES.put("arbitrage", "套利策略");
        CATEGORY_NAMES.put("dca", "DCA策略");
        CATEGORY_NAMES.put("martingale", "马丁策略");
        CATEGORY_NAMES.put("ai", "AI策略");
    }

    @GetMapping("/strategies")
    @Transactional(readOnly = true)
    public ApiResponse<Map<String, Object>> getStrategyList(
            @CurrentUser User currentUser,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String riskLevel,
            @RequestParam(required = false) String accountType) {

        if (!currentUser.getUid().startsWith("admin_")) {
            return ApiResponse.fail(403, "无权限访问");
        }

        Pageable pageable = PageRequest.of(page - 1, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Strategy> strategyPage;
        long total;

        if (status != null && !status.trim().isEmpty() && category != null && !category.trim().isEmpty()) {
            strategyPage = strategyRepository.findByStatusAndCategory(status, category, pageable);
            total = strategyRepository.countByStatusAndCategory(status, category);
        } else if (status != null && !status.trim().isEmpty()) {
            strategyPage = strategyRepository.findByStatus(status, pageable);
            total = strategyRepository.countByStatus(status);
        } else if (category != null && !category.trim().isEmpty()) {
            strategyPage = strategyRepository.findByCategory(category, pageable);
            total = strategyRepository.countByCategory(category);
        } else {
            strategyPage = strategyRepository.findAll(pageable);
            total = strategyRepository.count();
        }

        List<Strategy> strategies = strategyPage.getContent();

        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = keyword.trim().toLowerCase();
            strategies = strategies.stream()
                    .filter(s -> s.getName().toLowerCase().contains(kw)
                            || s.getStrategyId().toLowerCase().contains(kw))
                    .collect(Collectors.toList());
        }

        if (riskLevel != null && !riskLevel.trim().isEmpty()) {
            strategies = strategies.stream()
                    .filter(s -> riskLevel.equals(s.getRiskLevel()))
                    .collect(Collectors.toList());
        }

        if (accountType != null && !accountType.trim().isEmpty()) {
            strategies = strategies.stream()
                    .filter(s -> accountType.equals(s.getAccountTypeSupport()))
                    .collect(Collectors.toList());
        }

        List<Map<String, Object>> list = strategies.stream()
                .map(this::convertToStrategyVO)
                .collect(Collectors.toList());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("list", list);
        result.put("total", total);
        result.put("page", page);
        result.put("pageSize", pageSize);

        return ApiResponse.ok(result);
    }

    @PostMapping("/strategies")
    @Transactional
    public ApiResponse<Map<String, Object>> createStrategy(
            @CurrentUser User currentUser,
            @Valid @RequestBody CreateStrategyReq body) {

        if (!currentUser.getUid().startsWith("admin_")) {
            return ApiResponse.fail(403, "无权限访问");
        }

        Strategy strategy = new Strategy();
        strategy.setStrategyId("strat_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12));
        strategy.setName(body.getName());
        strategy.setCategory(body.getCategory() != null ? body.getCategory() : "trend");
        strategy.setDescription(body.getDescription() != null ? body.getDescription() : "");
        strategy.setRiskLevel(body.getRiskLevel() != null ? body.getRiskLevel() : "medium");
        strategy.setMinAmount(body.getMinAmount() != null ? body.getMinAmount() : 100.0);
        strategy.setProfitRate(body.getProfitRate() != null ? body.getProfitRate() : 0.0);
        strategy.setMaxDrawdown(body.getMaxDrawdown() != null ? body.getMaxDrawdown() : 0.0);
        strategy.setMonthlyReturn(body.getMonthlyReturn() != null ? body.getMonthlyReturn() : 0.0);
        strategy.setAccountTypeSupport(body.getAccountTypeSupport() != null ? body.getAccountTypeSupport() : "both");
        strategy.setSupportedExchanges(body.getSupportedExchanges() != null ? body.getSupportedExchanges() : new ArrayList<>());
        strategy.setProvider(body.getProvider() != null ? body.getProvider() : "系统策略");
        strategy.setStatus("pending");
        strategy.setActive(false);

        strategyRepository.save(strategy);

        return ApiResponse.ok(convertToStrategyVO(strategy));
    }

    @PutMapping("/strategies/{id}")
    @Transactional
    public ApiResponse<Map<String, Object>> updateStrategy(
            @CurrentUser User currentUser,
            @PathVariable Integer id,
            @RequestBody UpdateStrategyReq body) {

        if (!currentUser.getUid().startsWith("admin_")) {
            return ApiResponse.fail(403, "无权限访问");
        }

        Strategy strategy = strategyRepository.findById(id).orElse(null);
        if (strategy == null) {
            return ApiResponse.fail(3001, "策略不存在");
        }

        if (body.getName() != null) strategy.setName(body.getName());
        if (body.getCategory() != null) strategy.setCategory(body.getCategory());
        if (body.getDescription() != null) strategy.setDescription(body.getDescription());
        if (body.getRiskLevel() != null) strategy.setRiskLevel(body.getRiskLevel());
        if (body.getMinAmount() != null) strategy.setMinAmount(body.getMinAmount());
        if (body.getProfitRate() != null) strategy.setProfitRate(body.getProfitRate());
        if (body.getMaxDrawdown() != null) strategy.setMaxDrawdown(body.getMaxDrawdown());
        if (body.getMonthlyReturn() != null) strategy.setMonthlyReturn(body.getMonthlyReturn());
        if (body.getAccountTypeSupport() != null) strategy.setAccountTypeSupport(body.getAccountTypeSupport());
        if (body.getSupportedExchanges() != null) strategy.setSupportedExchanges(body.getSupportedExchanges());
        if (body.getProvider() != null) strategy.setProvider(body.getProvider());

        strategyRepository.save(strategy);

        return ApiResponse.ok(convertToStrategyVO(strategy));
    }

    @PutMapping("/strategies/{id}/approve")
    @Transactional
    public ApiResponse<Map<String, Object>> approveStrategy(
            @CurrentUser User currentUser,
            @PathVariable Integer id) {

        if (!currentUser.getUid().startsWith("admin_")) {
            return ApiResponse.fail(403, "无权限访问");
        }

        Strategy strategy = strategyRepository.findById(id).orElse(null);
        if (strategy == null) {
            return ApiResponse.fail(3001, "策略不存在");
        }
        if (!"pending".equals(strategy.getStatus())) {
            return ApiResponse.fail(3002, "该策略不是待审核状态");
        }

        strategy.setStatus("active");
        strategy.setActive(true);
        strategyRepository.save(strategy);

        return ApiResponse.ok(convertToStrategyVO(strategy));
    }

    @PutMapping("/strategies/{id}/reject")
    @Transactional
    public ApiResponse<Map<String, Object>> rejectStrategy(
            @CurrentUser User currentUser,
            @PathVariable Integer id,
            @RequestBody(required = false) Map<String, String> body) {

        if (!currentUser.getUid().startsWith("admin_")) {
            return ApiResponse.fail(403, "无权限访问");
        }

        Strategy strategy = strategyRepository.findById(id).orElse(null);
        if (strategy == null) {
            return ApiResponse.fail(3001, "策略不存在");
        }
        if (!"pending".equals(strategy.getStatus())) {
            return ApiResponse.fail(3002, "该策略不是待审核状态");
        }

        strategy.setStatus("rejected");
        strategy.setActive(false);
        strategyRepository.save(strategy);

        return ApiResponse.ok(convertToStrategyVO(strategy));
    }

    @PutMapping("/strategies/{id}/online")
    @Transactional
    public ApiResponse<Map<String, Object>> onlineStrategy(
            @CurrentUser User currentUser,
            @PathVariable Integer id) {

        if (!currentUser.getUid().startsWith("admin_")) {
            return ApiResponse.fail(403, "无权限访问");
        }

        Strategy strategy = strategyRepository.findById(id).orElse(null);
        if (strategy == null) {
            return ApiResponse.fail(3001, "策略不存在");
        }

        strategy.setStatus("active");
        strategy.setActive(true);
        strategyRepository.save(strategy);

        return ApiResponse.ok(convertToStrategyVO(strategy));
    }

    @PutMapping("/strategies/{id}/offline")
    @Transactional
    public ApiResponse<Map<String, Object>> offlineStrategy(
            @CurrentUser User currentUser,
            @PathVariable Integer id) {

        if (!currentUser.getUid().startsWith("admin_")) {
            return ApiResponse.fail(403, "无权限访问");
        }

        Strategy strategy = strategyRepository.findById(id).orElse(null);
        if (strategy == null) {
            return ApiResponse.fail(3001, "策略不存在");
        }

        strategy.setStatus("inactive");
        strategy.setActive(false);
        strategyRepository.save(strategy);

        return ApiResponse.ok(convertToStrategyVO(strategy));
    }

    private Map<String, Object> convertToStrategyVO(Strategy strategy) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", strategy.getId());
        m.put("strategyId", strategy.getStrategyId());
        m.put("name", strategy.getName());
        m.put("category", strategy.getCategory());
        m.put("categoryName", CATEGORY_NAMES.getOrDefault(strategy.getCategory(), strategy.getCategory()));
        m.put("description", strategy.getDescription());
        m.put("profitRate", strategy.getProfitRate());
        m.put("maxDrawdown", strategy.getMaxDrawdown());
        m.put("monthlyReturn", strategy.getMonthlyReturn());
        m.put("riskLevel", strategy.getRiskLevel());
        m.put("accountTypeSupport", strategy.getAccountTypeSupport());
        m.put("supportedExchanges", strategy.getSupportedExchanges() == null ? Collections.emptyList() : strategy.getSupportedExchanges());
        m.put("minAmount", strategy.getMinAmount());
        m.put("followers", strategy.getFollowers() == null ? 0 : strategy.getFollowers());
        m.put("provider", strategy.getProvider());
        m.put("status", strategy.getStatus());
        m.put("active", strategy.isActive());
        m.put("createdAt", strategy.getCreatedAt() != null ? strategy.getCreatedAt().toString() : "");
        m.put("updatedAt", strategy.getUpdatedAt() != null ? strategy.getUpdatedAt().toString() : "");
        return m;
    }

    @Data
    public static class CreateStrategyReq {
        @NotBlank
        private String name;

        private String category;

        private String description;

        private String riskLevel;

        private Double minAmount;

        private Double profitRate;

        private Double maxDrawdown;

        private Double monthlyReturn;

        private String accountTypeSupport;

        private List<String> supportedExchanges;

        private String provider;
    }

    @Data
    public static class UpdateStrategyReq {
        private String name;

        private String category;

        private String description;

        private String riskLevel;

        private Double minAmount;

        private Double profitRate;

        private Double maxDrawdown;

        private Double monthlyReturn;

        private String accountTypeSupport;

        private List<String> supportedExchanges;

        private String provider;
    }
}
