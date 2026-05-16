package com.quantpro.web;

import com.quantpro.api.ApiResponse;
import com.quantpro.config.CurrentUser;
import com.quantpro.entity.ApiKey;
import com.quantpro.entity.User;
import com.quantpro.repo.ApiKeyRepository;
import com.quantpro.service.CryptoService;
import com.quantpro.service.ExchangeService;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * 交易所 API Key：列表、添加（远端校验）、验证、启用/禁用、重命名、删除；敏感数据经 {@link com.quantpro.service.CryptoService} 加密存储。
 */
@RestController
@RequestMapping("/api-keys")
@RequiredArgsConstructor
public class ApiKeyController {

    /** 前端展示用的交易所图标/颜色/中文名（与 key 本身无关）。 */
    private static final Map<String, Map<String, String>> EXCHANGE_META = new LinkedHashMap<String, Map<String, String>>();

    static {
        EXCHANGE_META.put("okx", meta("🟠", "#f0b429", "OKX"));
        EXCHANGE_META.put("binance", meta("🟡", "#f3ba2f", "Binance"));
        EXCHANGE_META.put("bybit", meta("🟤", "#f7a600", "Bybit"));
        EXCHANGE_META.put("gate", meta("🔵", "#3a6cf4", "Gate.io"));
    }

    /** 构建单条交易所展示用元数据（logo、主题色、名称）。 */
    private static Map<String, String> meta(String logo, String color, String name) {
        Map<String, String> m = new LinkedHashMap<String, String>();
        m.put("logo", logo);
        m.put("color", color);
        m.put("name", name);
        return m;
    }

    /** API Key 持久化。 */
    private final ApiKeyRepository apiKeyRepository;
    /** 加解密存储字段。 */
    private final CryptoService cryptoService;
    /** 交易所 HTTP 验钥与行情。 */
    private final ExchangeService exchangeService;

    @GetMapping("/list")
    @Transactional(readOnly = true)
    public ApiResponse<List<Map<String, Object>>> list(@CurrentUser User user) {
        List<Map<String, Object>> out = new ArrayList<>();
        for (ApiKey k : apiKeyRepository.findByUserUidOrderByCreatedAtDesc(user.getUid())) {
            out.add(toDict(k));
        }
        return ApiResponse.ok(out);
    }

    @PostMapping("/add")
    @Transactional
    public ApiResponse<Map<String, Object>> add(@CurrentUser User user, @Valid @RequestBody AddReq body) {
        ExchangeService.VerifyResult vr;
        try {
            vr = exchangeService.verifyApiKey(
                    body.getExchange(),
                    body.getApiKey(),
                    body.getSecretKey(),
                    body.getPassphrase() == null ? "" : body.getPassphrase());
        } catch (IllegalArgumentException e) {
            return ApiResponse.fail(2001, e.getMessage());
        }
        if (!vr.isValid()) {
            return ApiResponse.fail(2002, "API Key 验证失败，请检查 Key 权限和信息是否正确");
        }
        long count = apiKeyRepository.countByUserUid(user.getUid());
        if (!user.isVip() && count >= 3) {
            return ApiResponse.fail(2003, "API Key 数量已达上限，升级 VIP 可绑定更多");
        }
        ApiKey key = new ApiKey();
        key.setKeyId("ak_" + UUID.randomUUID().toString().replace("-", "").substring(0, 10));
        key.setUserUid(user.getUid());
        key.setExchange(body.getExchange().toLowerCase(Locale.ROOT));
        key.setExchangeName(body.getExchangeName() == null ? "" : body.getExchangeName());
        key.setRemarkName(body.getRemarkName() == null ? "" : body.getRemarkName());
        key.setApiKeyEncrypted(cryptoService.encrypt(body.getApiKey()));
        key.setSecretKeyEncrypted(cryptoService.encrypt(body.getSecretKey()));
        key.setPassphraseEncrypted(
                body.getPassphrase() != null && !body.getPassphrase().isEmpty()
                        ? cryptoService.encrypt(body.getPassphrase())
                        : "");
        Map<String, Object> info = vr.getAccountInfo();
        key.setAccountType(String.valueOf(info.getOrDefault("accountTypeLabel", "")));
        key.setAccountTypeKey(String.valueOf(info.getOrDefault("accountType", "spot")));
        apiKeyRepository.save(key);
        return ApiResponse.ok(toDict(key));
    }

    @PostMapping("/verify")
    @Transactional(readOnly = true)
    public ApiResponse<Map<String, Object>> verify(@CurrentUser User user, @RequestBody VerifyReq body) {
        String apiKeyPlain;
        String secretPlain;
        String passPlain;
        String exchange;
        if (body.getId() != null && !body.getId().trim().isEmpty()) {
            ApiKey key = apiKeyRepository.findByKeyIdAndUserUid(body.getId(), user.getUid()).orElse(null);
            if (key == null) {
                return ApiResponse.fail(2004, "API Key 不存在");
            }
            apiKeyPlain = cryptoService.decrypt(key.getApiKeyEncrypted());
            secretPlain = cryptoService.decrypt(key.getSecretKeyEncrypted());
            passPlain = key.getPassphraseEncrypted() != null && !key.getPassphraseEncrypted().isEmpty()
                    ? cryptoService.decrypt(key.getPassphraseEncrypted())
                    : "";
            exchange = key.getExchange();
        } else {
            if (body.getExchange() == null || body.getApiKey() == null || body.getSecretKey() == null) {
                return ApiResponse.fail(9001, "参数缺失: exchange / apiKey / secretKey");
            }
            apiKeyPlain = body.getApiKey();
            secretPlain = body.getSecretKey();
            passPlain = body.getPassphrase() == null ? "" : body.getPassphrase();
            exchange = body.getExchange();
        }
        ExchangeService.VerifyResult vr;
        try {
            vr = exchangeService.verifyApiKey(exchange, apiKeyPlain, secretPlain, passPlain);
        } catch (IllegalArgumentException e) {
            return ApiResponse.fail(2001, e.getMessage());
        }
        Map<String, Object> accountInfo = new LinkedHashMap<>();
        accountInfo.put("uid", String.valueOf(vr.getAccountInfo().getOrDefault("uid", "")));
        accountInfo.put("totalBalance", String.valueOf(vr.getAccountInfo().getOrDefault("totalBalance", "0")));
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("valid", vr.isValid());
        data.put("permissions", vr.getPermissions());
        data.put("accountInfo", accountInfo);
        return ApiResponse.ok(data);
    }

    @PostMapping("/toggle")
    @Transactional
    public ApiResponse<Map<String, Object>> toggle(@CurrentUser User user, @RequestBody ToggleReq body) {
        ApiKey key = apiKeyRepository.findByKeyIdAndUserUid(body.getId(), user.getUid()).orElse(null);
        if (key == null) {
            return ApiResponse.fail(2004, "API Key 不存在");
        }
        key.setEnabled(body.isEnabled());
        apiKeyRepository.save(key);
        Map<String, Object> t = new LinkedHashMap<String, Object>();
        t.put("id", key.getKeyId());
        t.put("enabled", key.isEnabled());
        return ApiResponse.ok(t);
    }

    @PutMapping("/rename")
    @Transactional
    public ApiResponse<Map<String, Object>> rename(@CurrentUser User user, @RequestBody RenameReq body) {
        ApiKey key = apiKeyRepository.findByKeyIdAndUserUid(body.getId(), user.getUid()).orElse(null);
        if (key == null) {
            return ApiResponse.fail(2004, "API Key 不存在");
        }
        key.setRemarkName(body.getName());
        apiKeyRepository.save(key);
        return ApiResponse.ok(toDict(key));
    }

    @DeleteMapping("/delete")
    @Transactional
    public ApiResponse<Void> delete(@CurrentUser User user, @RequestBody DeleteReq body) {
        ApiKey key = apiKeyRepository.findByKeyIdAndUserUid(body.getId(), user.getUid()).orElse(null);
        if (key == null) {
            return ApiResponse.fail(2004, "API Key 不存在");
        }
        apiKeyRepository.delete(key);
        return ApiResponse.ok(null);
    }

    private Map<String, Object> toDict(ApiKey k) {
        Map<String, String> meta = EXCHANGE_META.get(k.getExchange().toLowerCase(Locale.ROOT));
        if (meta == null) {
            meta = Collections.emptyMap();
        }
        String masked = CryptoService.maskApiKey(cryptoService.decrypt(k.getApiKeyEncrypted()));
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", k.getKeyId());
        m.put("name", (k.getRemarkName() != null && !k.getRemarkName().isEmpty()) ? k.getRemarkName() : meta.getOrDefault("name", k.getExchange()));
        m.put("exchange", meta.getOrDefault("name", k.getExchange()));
        m.put("exchangeKey", k.getExchange().toLowerCase(Locale.ROOT));
        m.put("accountType", k.getAccountType());
        m.put("accountTypeKey", k.getAccountTypeKey());
        m.put("logo", meta.getOrDefault("logo", "🏦"));
        m.put("color", meta.getOrDefault("color", "#999"));
        m.put("apiKey", masked);
        m.put("enabled", k.isEnabled());
        m.put("runningStrategies", k.getRunningStrategies() == null ? Collections.emptyList() : k.getRunningStrategies());
        m.put("createdAt", DateTimeFormatter.ISO_INSTANT.format(k.getCreatedAt()) + "Z");
        return m;
    }

    /** 新增 API Key 请求体（明文上传，服务端加密后落库）。 */
    @Data
    public static class AddReq {
        /** 交易所代码，如 okx、binance。 */
        @NotBlank
        private String exchange;
        /** 展示用交易所名称。 */
        private String exchangeName = "";
        /** 用户备注名。 */
        private String remarkName = "";
        /** API Key 明文。 */
        @NotBlank
        private String apiKey;
        /** Secret 明文。 */
        @NotBlank
        private String secretKey;
        /** OKX 等需要的 passphrase，无则空串。 */
        private String passphrase = "";
    }

    /**
     * 验钥请求：要么传 {@code id} 验已存 Key，要么传 exchange+三密钥验新 Key。
     */
    @Data
    public static class VerifyReq {
        /** 与明文三密钥一起使用。 */
        private String exchange;
        private String apiKey;
        private String secretKey;
        private String passphrase = "";
        /** 已保存 Key 的业务 id。 */
        private String id;
    }

    /** 启用/禁用 Key。 */
    @Data
    public static class ToggleReq {
        /** Key 业务 id。 */
        @NotBlank
        private String id;
        /** true 启用，false 禁用。 */
        private boolean enabled;
    }

    /** 修改备注名。 */
    @Data
    public static class RenameReq {
        /** Key 业务 id。 */
        @NotBlank
        private String id;
        /** 新备注名。 */
        @NotBlank
        private String name;
    }

    /** 删除 Key（请求体带 id）。 */
    @Data
    public static class DeleteReq {
        /** Key 业务 id。 */
        @NotBlank
        private String id;
    }
}
