package com.quantpro.web;

import com.quantpro.api.ApiResponse;
import com.quantpro.config.CurrentUser;
import com.quantpro.entity.ApiKey;
import com.quantpro.entity.Strategy;
import com.quantpro.entity.User;
import com.quantpro.entity.UserStrategy;
import com.quantpro.repo.ApiKeyRepository;
import com.quantpro.repo.StrategyRepository;
import com.quantpro.repo.UserStrategyRepository;
import com.quantpro.service.CryptoService;
import com.quantpro.service.ExchangeService;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * 策略相关接口：广场列表/详情、我的跟单、跟随/取消/状态控制、持仓查询、手动下单等。
 */
@RestController
@RequiredArgsConstructor
public class StrategyController {

    /** 策略分类 code → 中文展示名。 */
    private static final Map<String, String> TYPE_NAMES = new LinkedHashMap<String, String>();

    static {
        TYPE_NAMES.put("trend", "趋势");
        TYPE_NAMES.put("grid", "网格");
        TYPE_NAMES.put("arbitrage", "套利");
        TYPE_NAMES.put("dca", "DCA");
        TYPE_NAMES.put("martingale", "马丁");
        TYPE_NAMES.put("ai", "AI策略");
    }

    /** 策略定义。 */
    private final StrategyRepository strategyRepository;
    /** 用户跟单。 */
    private final UserStrategyRepository userStrategyRepository;
    /** 解析跟单所用 API Key。 */
    private final ApiKeyRepository apiKeyRepository;
    /** 解密交易所密钥。 */
    private final CryptoService cryptoService;
    /** 持仓与下单。 */
    private final ExchangeService exchangeService;

    @GetMapping("/public/strategy/list")
    @Transactional(readOnly = true)
    public ApiResponse<Map<String, Object>> publicListStrategies(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String category) {
        int p = Math.max(1, page);
        int ps = Math.min(100, Math.max(1, pageSize));
        Page<Strategy> result = (category == null || category.trim().isEmpty())
                ? strategyRepository.findByActiveTrue(PageRequest.of(p - 1, ps))
                : strategyRepository.findByActiveTrueAndCategory(category, PageRequest.of(p - 1, ps));
        long total = (category == null || category.trim().isEmpty())
                ? strategyRepository.countByActiveTrue()
                : strategyRepository.countByActiveTrueAndCategory(category);
        List<Map<String, Object>> list = new ArrayList<>();
        for (Strategy s : result.getContent()) {
            list.add(strategyToDict(s));
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("list", list);
        data.put("total", total);
        data.put("page", p);
        data.put("pageSize", ps);
        return ApiResponse.ok(data);
    }

    @GetMapping("/public/strategy/detail/{id}")
    @Transactional(readOnly = true)
    public ApiResponse<Map<String, Object>> publicDetail(@org.springframework.web.bind.annotation.PathVariable String id) {
        Strategy s = strategyRepository.findByStrategyIdAndActiveTrue(id).orElse(null);
        if (s == null) {
            return ApiResponse.fail(3001, "策略不存在");
        }
        return ApiResponse.ok(strategyToDict(s));
    }

    @GetMapping("/strategies/list")
    @Transactional(readOnly = true)
    public ApiResponse<Map<String, Object>> listStrategies(
            @CurrentUser User user,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String category) {
        int p = Math.max(1, page);
        int ps = Math.min(100, Math.max(1, pageSize));
        Page<Strategy> result = (category == null || category.trim().isEmpty())
                ? strategyRepository.findByActiveTrue(PageRequest.of(p - 1, ps))
                : strategyRepository.findByActiveTrueAndCategory(category, PageRequest.of(p - 1, ps));
        long total = (category == null || category.trim().isEmpty())
                ? strategyRepository.countByActiveTrue()
                : strategyRepository.countByActiveTrueAndCategory(category);
        List<Map<String, Object>> list = new ArrayList<>();
        for (Strategy s : result.getContent()) {
            list.add(strategyToDict(s));
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("list", list);
        data.put("total", total);
        data.put("page", p);
        data.put("pageSize", ps);
        return ApiResponse.ok(data);
    }

    @GetMapping("/strategies/detail")
    @Transactional(readOnly = true)
    public ApiResponse<Map<String, Object>> detail(@CurrentUser User user, @RequestParam String id) {
        Strategy s = strategyRepository.findByStrategyIdAndActiveTrue(id).orElse(null);
        if (s == null) {
            return ApiResponse.fail(3001, "策略不存在");
        }
        return ApiResponse.ok(strategyToDict(s));
    }

    @GetMapping("/my-strategies/list")
    @Transactional(readOnly = true)
    public ApiResponse<List<Map<String, Object>>> myList(
            @CurrentUser User user,
            @RequestParam(required = false) String status) {
        List<UserStrategy> records = (status == null || status.trim().isEmpty())
                ? userStrategyRepository.findByUserUidOrderByUpdatedAtDesc(user.getUid())
                : userStrategyRepository.findByUserUidAndStatusOrderByUpdatedAtDesc(user.getUid(), status);
        List<Map<String, Object>> out = new ArrayList<>();
        for (UserStrategy us : records) {
            Optional<Strategy> opt = strategyRepository.findByStrategyId(us.getStrategyId());
            if (opt.isPresent()) {
                out.add(userStrategyToDict(us, opt.get()));
            }
        }
        return ApiResponse.ok(out);
    }

    @PostMapping("/strategies/follow")
    @Transactional
    public ApiResponse<Map<String, Object>> follow(@CurrentUser User user, @Valid @RequestBody FollowReq body) {
        Strategy s = strategyRepository.findByStrategyIdAndActiveTrue(body.getStrategyId()).orElse(null);
        if (s == null) {
            return ApiResponse.fail(3001, "策略不存在");
        }
        if (body.getAmount() < s.getMinAmount()) {
            return ApiResponse.fail(3003, "投入金额不足最低要求 $" + String.format("%.0f", s.getMinAmount()));
        }
        long count = userStrategyRepository.countByUserUidAndStatusNot(user.getUid(), "stopped");
        if (!user.isVip() && count >= 3) {
            return ApiResponse.fail(3002, "跟随策略数量已达上限，升级 VIP 可解锁更多");
        }
        if (userStrategyRepository
                .findByUserUidAndStrategyIdAndStatus(user.getUid(), body.getStrategyId(), "running")
                .isPresent()) {
            return ApiResponse.fail(3004, "已在跟随该策略");
        }
        UserStrategy us = new UserStrategy();
        us.setFollowId("follow_" + UUID.randomUUID().toString().replace("-", "").substring(0, 8));
        us.setUserUid(user.getUid());
        us.setStrategyId(body.getStrategyId());
        us.setApiKeyId(body.getApiKeyId());
        us.setInvestAmount(body.getAmount());
        us.setStatus("running");
        userStrategyRepository.save(us);
        s.setFollowers((s.getFollowers() == null ? 0 : s.getFollowers()) + 1);
        strategyRepository.save(s);
        Map<String, Object> fd = new LinkedHashMap<String, Object>();
        fd.put("followId", us.getFollowId());
        fd.put("status", us.getStatus());
        return ApiResponse.ok(fd);
    }

    @PostMapping("/strategies/unfollow")
    @Transactional
    public ApiResponse<Void> unfollow(@CurrentUser User user, @RequestBody UnfollowReq body) {
        UserStrategy us = userStrategyRepository
                .findByUserUidAndStrategyIdAndStatusNot(user.getUid(), body.getStrategyId(), "stopped")
                .orElse(null);
        if (us == null) {
            return ApiResponse.fail(3001, "未找到跟随记录");
        }
        us.setStatus("stopped");
        userStrategyRepository.save(us);
        Optional<Strategy> optS = strategyRepository.findByStrategyId(body.getStrategyId());
        if (optS.isPresent()) {
            Strategy s = optS.get();
            if (s.getFollowers() != null && s.getFollowers() > 0) {
                s.setFollowers(s.getFollowers() - 1);
                strategyRepository.save(s);
            }
        }
        return ApiResponse.ok(null);
    }

    @PostMapping("/strategies/control")
    @Transactional
    public ApiResponse<Map<String, Object>> control(@CurrentUser User user, @RequestBody ControlReq body) {
        UserStrategy us = userStrategyRepository.findByFollowIdAndUserUid(body.getFollowId(), user.getUid()).orElse(null);
        if (us == null) {
            return ApiResponse.fail(3001, "未找到跟单记录");
        }
        String action = body.getAction();
        String current = us.getStatus();
        // 各 action 允许的状态迁移：当前状态必须落在内层 Map 的 key 上
        Map<String, Map<String, String>> transitions = new HashMap<String, Map<String, String>>();
        Map<String, String> pause = new HashMap<String, String>();
        pause.put("running", "paused");
        transitions.put("pause", pause);
        Map<String, String> resume = new HashMap<String, String>();
        resume.put("paused", "running");
        transitions.put("resume", resume);
        Map<String, String> stop = new HashMap<String, String>();
        stop.put("running", "stopped");
        stop.put("paused", "stopped");
        transitions.put("stop", stop);
        Map<String, String> restart = new HashMap<String, String>();
        restart.put("stopped", "running");
        restart.put("paused", "running");
        transitions.put("restart", restart);
        Map<String, String> allowed = transitions.get(action);
        if (allowed == null || !allowed.containsKey(current)) {
            return ApiResponse.fail(3005, "当前状态 [" + current + "] 不允许执行 [" + action + "]");
        }
        us.setStatus(allowed.get(current));
        userStrategyRepository.save(us);
        Map<String, Object> cr = new LinkedHashMap<String, Object>();
        cr.put("followId", us.getFollowId());
        cr.put("status", us.getStatus());
        cr.put("action", action);
        return ApiResponse.ok(cr);
    }

    @GetMapping("/strategies/positions")
    @Transactional(readOnly = true)
    public ApiResponse<Map<String, Object>> positions(@CurrentUser User user, @RequestParam String followId) {
        UserStrategy us = userStrategyRepository.findByFollowIdAndUserUid(followId, user.getUid()).orElse(null);
        if (us == null) {
            return ApiResponse.fail(3001, "未找到跟单记录");
        }
        if (!"running".equals(us.getStatus())) {
            Map<String, Object> emptyPos = new LinkedHashMap<String, Object>();
            emptyPos.put("positions", Collections.emptyList());
            emptyPos.put("balance", new LinkedHashMap<String, Object>());
            return ApiResponse.ok(emptyPos);
        }
        ApiKey key = apiKeyRepository.findByKeyId(us.getApiKeyId()).orElse(null);
        if (key == null) {
            return ApiResponse.fail(2004, "关联 API Key 不存在");
        }
        try {
            String apiKey = cryptoService.decrypt(key.getApiKeyEncrypted());
            String secret = cryptoService.decrypt(key.getSecretKeyEncrypted());
            String pass = key.getPassphraseEncrypted() != null && !key.getPassphraseEncrypted().isEmpty()
                    ? cryptoService.decrypt(key.getPassphraseEncrypted())
                    : "";
            List<Map<String, Object>> positions = exchangeService.getPositions(key.getExchange(), apiKey, secret, pass);
            Map<String, Object> balance = new LinkedHashMap<>();
            if ("binance".equalsIgnoreCase(key.getExchange())) {
                balance.putAll(exchangeService.binanceGetFuturesBalance(apiKey, secret));
            }
            Map<String, Object> posData = new LinkedHashMap<String, Object>();
            posData.put("positions", positions);
            posData.put("balance", balance);
            return ApiResponse.ok(posData);
        } catch (Exception e) {
            return ApiResponse.fail(5001, "查询持仓失败: " + e.getMessage());
        }
    }

    @PostMapping("/strategies/place-order")
    @Transactional(readOnly = true)
    public ApiResponse<Map<String, Object>> placeOrder(@CurrentUser User user, @Valid @RequestBody PlaceOrderReq body) {
        UserStrategy us = userStrategyRepository.findByFollowIdAndUserUid(body.getFollowId(), user.getUid()).orElse(null);
        if (us == null) {
            return ApiResponse.fail(3001, "未找到跟单记录");
        }
        if (!"running".equals(us.getStatus())) {
            return ApiResponse.fail(3006, "策略未运行，无法下单");
        }
        ApiKey key = apiKeyRepository.findByKeyId(us.getApiKeyId()).orElse(null);
        if (key == null) {
            return ApiResponse.fail(2004, "关联 API Key 不存在");
        }
        Strategy s = strategyRepository.findByStrategyId(us.getStrategyId()).orElse(null);
        boolean futures = s != null && ("contract".equals(s.getAccountTypeSupport()) || "both".equals(s.getAccountTypeSupport()));
        try {
            String apiKey = cryptoService.decrypt(key.getApiKeyEncrypted());
            String secret = cryptoService.decrypt(key.getSecretKeyEncrypted());
            String pass = key.getPassphraseEncrypted() != null && !key.getPassphraseEncrypted().isEmpty()
                    ? cryptoService.decrypt(key.getPassphraseEncrypted())
                    : "";
            Map<String, Object> result = exchangeService.placeOrder(
                    key.getExchange(),
                    apiKey,
                    secret,
                    pass,
                    body.getSymbol(),
                    body.getSide(),
                    body.getOrderType(),
                    body.getQuantity(),
                    body.getPrice(),
                    futures);
            return ApiResponse.ok(result);
        } catch (Exception e) {
            return ApiResponse.fail(5002, "下单失败: " + e.getMessage());
        }
    }

    private Map<String, Object> strategyToDict(Strategy s) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", s.getStrategyId());
        m.put("name", s.getName());
        m.put("category", s.getCategory());
        m.put("typeName", TYPE_NAMES.getOrDefault(s.getCategory(), s.getCategory()));
        m.put("description", s.getDescription());
        m.put("profitRate", s.getProfitRate());
        m.put("maxDrawdown", s.getMaxDrawdown());
        m.put("followers", s.getFollowers());
        m.put("monthlyReturn", s.getMonthlyReturn());
        m.put("riskLevel", s.getRiskLevel());
        m.put("accountTypeSupport", s.getAccountTypeSupport());
        m.put("supportedExchanges", s.getSupportedExchanges() == null ? Collections.emptyList() : s.getSupportedExchanges());
        m.put("minAmount", s.getMinAmount());
        m.put("createdAt", DateTimeFormatter.ISO_INSTANT.format(s.getCreatedAt()) + "Z");
        return m;
    }

    private Map<String, Object> userStrategyToDict(UserStrategy us, Strategy s) {
        Map<String, Object> d = strategyToDict(s);
        d.put("followId", us.getFollowId());
        d.put("apiKeyId", us.getApiKeyId());
        d.put("followedAt", DateTimeFormatter.ISO_INSTANT.format(us.getFollowedAt()) + "Z");
        d.put("status", us.getStatus());
        d.put("investAmount", us.getInvestAmount());
        d.put("currentProfit", us.getCurrentProfit());
        d.put("currentProfitRate", us.getCurrentProfitRate());
        return d;
    }

    /** 开始跟随某策略。 */
    @Data
    public static class FollowReq {
        /** 策略业务 id。 */
        @NotBlank
        private String strategyId;
        /** 使用的 API Key 业务 id。 */
        @NotBlank
        private String apiKeyId;
        /** 投入金额。 */
        private double amount;
    }

    /** 取消跟随（按策略 id 定位非 stopped 记录）。 */
    @Data
    public static class UnfollowReq {
        /** 策略业务 id。 */
        @NotBlank
        private String strategyId;
    }

    /** 暂停/恢复/停止/重启跟单。 */
    @Data
    public static class ControlReq {
        /** 跟单 followId。 */
        @NotBlank
        private String followId;
        /** pause | resume | stop | restart。 */
        @NotBlank
        private String action;
    }

    /** 手动下单（高级），需跟单为 running。 */
    @Data
    public static class PlaceOrderReq {
        /** 跟单 id。 */
        @NotBlank
        private String followId;
        /** 交易对，与交易所约定一致。 */
        @NotBlank
        private String symbol;
        /** buy / sell。 */
        @NotBlank
        private String side;
        /** market / limit。 */
        @NotBlank
        private String orderType;
        /** 数量。 */
        private double quantity;
        /** 限价单价格，市价可为 null。 */
        private Double price;
    }
}
