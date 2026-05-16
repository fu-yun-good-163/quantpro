package com.quantpro.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 调用 Binance / OKX 开放接口：验签、查持仓/余额、下单等；未实现的交易所抛出业务异常。
 */
@Service
@RequiredArgsConstructor
public class ExchangeService {

    /** Binance 现货 REST 根地址。 */
    private static final String BINANCE_BASE = "https://api.binance.com";
    /** Binance U 本位合约 REST 根地址。 */
    private static final String BINANCE_FAPI = "https://fapi.binance.com";
    /** OKX REST 根地址。 */
    private static final String OKX_BASE = "https://www.okx.com";

    /** JSON 解析。 */
    private final ObjectMapper objectMapper;
    /** 同步 HTTP 客户端。 */
    private final RestTemplate restTemplate;

    /** API Key 校验结果：是否通过、权限标签、账户摘要（余额、账户类型等）。 */
    public static class VerifyResult {
        /** 是否通过交易所验钥。 */
        private final boolean valid;
        /** 读/交易等权限标签列表。 */
        private final List<String> permissions;
        /** 账户摘要：uid、余额、accountType 等键值。 */
        private final Map<String, Object> accountInfo;

        /**
         * 构造验钥结果。
         *
         * @param valid        是否验钥通过
         * @param permissions  读/交易等权限标签
         * @param accountInfo  账户摘要键值（uid、余额、账户类型等）
         */
        public VerifyResult(boolean valid, List<String> permissions, Map<String, Object> accountInfo) {
            this.valid = valid;
            this.permissions = permissions;
            this.accountInfo = accountInfo;
        }

        /** @return 是否验钥通过 */
        public boolean isValid() {
            return valid;
        }

        /** @return 读/交易等权限标签 */
        public List<String> getPermissions() {
            return permissions;
        }

        /** @return 账户摘要 Map */
        public Map<String, Object> getAccountInfo() {
            return accountInfo;
        }
    }

    /**
     * 按交易所分发验钥逻辑。
     *
     * @param exchange    交易所标识，如 binance、okx
     * @param apiKey      API Key
     * @param secretKey   Secret
     * @param passphrase  OKX 必填；Binance 可传任意占位
     * @return 验钥结果
     * @throws IllegalArgumentException 不支持的交易所
     */
    public VerifyResult verifyApiKey(String exchange, String apiKey, String secretKey, String passphrase) {
        String ex = exchange.toLowerCase(Locale.ROOT);
        if ("okx".equals(ex)) {
            return verifyOkx(apiKey, secretKey, passphrase);
        }
        if ("binance".equals(ex)) {
            return verifyBinance(apiKey, secretKey);
        }
        throw new IllegalArgumentException("暂不支持的交易所: " + exchange);
    }

    /**
     * 查询非零持仓列表，元素为统一结构的 Map。
     * <p>内部异常时返回空列表，不向上抛出。
     *
     * @param exchange    交易所标识
     * @param apiKey      API Key
     * @param secretKey   Secret
     * @param passphrase  OKX 必填
     * @return 持仓列表；失败或异常时为 {@link Collections#emptyList()}
     */
    public List<Map<String, Object>> getPositions(String exchange, String apiKey, String secretKey, String passphrase) {
        String ex = exchange.toLowerCase(Locale.ROOT);
        try {
            if ("binance".equals(ex)) {
                return binanceGetPositions(apiKey, secretKey);
            }
            if ("okx".equals(ex)) {
                return okxGetPositions(apiKey, secretKey, passphrase);
            }
        } catch (Exception ignored) {
        }
        return Collections.emptyList();
    }

    /**
     * Binance 合约账户 USDT 余额摘要。
     *
     * @param apiKey     API Key
     * @param secretKey  Secret
     * @return balance、availableBalance、unrealizedProfit；无 USDT 行为空 Map
     * @throws Exception 网络或签名校验失败
     */
    public Map<String, Object> binanceGetFuturesBalance(String apiKey, String secretKey) throws Exception {
        JsonNode data = binanceGet("/fapi/v2/balance", apiKey, secretKey, null, true);
        if (!data.isArray()) {
            return new LinkedHashMap<String, Object>();
        }
        for (JsonNode i : data) {
            if (i.path("asset").asText("").equals("USDT")) {
                Map<String, Object> m = new LinkedHashMap<String, Object>();
                m.put("balance", i.path("balance").asText("0"));
                m.put("availableBalance", i.path("availableBalance").asText("0"));
                m.put("unrealizedProfit", i.path("crossUnPnl").asText("0"));
                return m;
            }
        }
        return new LinkedHashMap<String, Object>();
    }

    /**
     * 统一下单；{@code futures} 为 true 时走合约侧参数与接口。
     *
     * @param exchange    binance 或 okx
     * @param apiKey      API Key
     * @param secretKey   Secret
     * @param passphrase  OKX 必填
     * @param symbol      交易对（各所原生格式）
     * @param side        buy / sell
     * @param orderType   market / limit 等
     * @param quantity    数量
     * @param price       限价单价格；市价可为 null
     * @param futures     true 为合约，false 为现货（OKX 为 tdMode cash）
     * @return 统一结构的订单摘要 Map
     * @throws Exception                 网络或解析失败
     * @throws IllegalArgumentException 不支持的交易所或交易所业务错误（Binance/OKX 失败信息）
     */
    public Map<String, Object> placeOrder(
            String exchange,
            String apiKey,
            String secretKey,
            String passphrase,
            String symbol,
            String side,
            String orderType,
            double quantity,
            Double price,
            boolean futures) throws Exception {
        String ex = exchange.toLowerCase(Locale.ROOT);
        if ("binance".equals(ex)) {
            return binancePlaceOrder(apiKey, secretKey, symbol, side, orderType, quantity, price, futures);
        }
        if ("okx".equals(ex)) {
            String tdMode = futures ? "cross" : "cash";
            return okxPlaceOrder(apiKey, secretKey, passphrase, symbol, side, orderType, quantity, price, tdMode);
        }
        throw new IllegalArgumentException("不支持的交易所: " + exchange);
    }

    /**
     * Binance 现货账户信息接口验钥，并组装权限与账户摘要。
     *
     * @param apiKey     API Key
     * @param secretKey  Secret
     * @return 成功含 read/trade 权限与 uid、USDT 余额等；失败含 error 键
     */
    private VerifyResult verifyBinance(String apiKey, String secretKey) {
        try {
            JsonNode data = binanceGet("/api/v3/account", apiKey, secretKey, null, false);
            if (data.has("code") && data.path("code").asInt(0) < 0) {
                return new VerifyResult(false, Collections.<String>emptyList(), mapOf("error", data.path("msg").asText("验证失败")));
            }
            String usdt = "0";
            for (JsonNode b : data.path("balances")) {
                if ("USDT".equals(b.path("asset").asText())) {
                    usdt = b.path("free").asText("0");
                    break;
                }
            }
            List<String> perms = new ArrayList<String>();
            if (data.path("canWithdraw").asBoolean(false) || true) {
                perms.add("read");
            }
            if (data.path("canTrade").asBoolean(false)) {
                perms.add("trade");
            }
            Map<String, Object> info = new LinkedHashMap<String, Object>();
            info.put("uid", String.valueOf(data.path("uid").asLong(0)));
            info.put("totalBalance", usdt);
            info.put("accountType", "spot");
            info.put("accountTypeLabel", "现货账户");
            return new VerifyResult(true, perms, info);
        } catch (Exception e) {
            return new VerifyResult(false, Collections.<String>emptyList(), mapOf("error", e.getMessage()));
        }
    }

    /**
     * Binance 已签名 GET：自动追加 timestamp，query 带 signature。
     *
     * @param path       如 {@code /api/v3/account}、{@code /fapi/v2/balance}
     * @param apiKey     X-MBX-APIKEY
     * @param secretKey  用于 HMAC-SHA256 签 query
     * @param extra      额外 query 参数，可为 null
     * @param futures    true 使用 fapi 域名，false 使用现货域名
     * @return 响应 JSON 根节点
     * @throws Exception 签名、HTTP 或解析失败
     */
    private JsonNode binanceGet(String path, String apiKey, String secretKey, MultiValueMap<String, String> extra, boolean futures)
            throws Exception {
        MultiValueMap<String, String> params = new LinkedMultiValueMap<String, String>();
        if (extra != null) {
            params.addAll(extra);
        }
        params.add("timestamp", String.valueOf(System.currentTimeMillis()));
        String query = signBinanceQuery(params, secretKey);
        String base = futures ? BINANCE_FAPI : BINANCE_BASE;
        String url = base + path + "?" + query;
        HttpHeaders headers = new HttpHeaders();
        headers.add("X-MBX-APIKEY", apiKey);
        HttpEntity<Void> entity = new HttpEntity<Void>(headers);
        ResponseEntity<String> resp = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
        return objectMapper.readTree(resp.getBody());
    }

    /**
     * Binance 已签名 POST：参数放 query（与官方 REST 一致），body 为空。
     *
     * @param path       如 {@code /fapi/v1/order}
     * @param apiKey     X-MBX-APIKEY
     * @param secretKey  签 query
     * @param params     业务参数（会追加 timestamp 与 signature）
     * @param futures    域名选择同 {@link #binanceGet}
     * @return 响应 JSON
     * @throws Exception 同上
     */
    private JsonNode binancePost(String path, String apiKey, String secretKey, MultiValueMap<String, String> params, boolean futures)
            throws Exception {
        params.add("timestamp", String.valueOf(System.currentTimeMillis()));
        String query = signBinanceQuery(params, secretKey);
        String base = futures ? BINANCE_FAPI : BINANCE_BASE;
        String url = base + path + "?" + query;
        HttpHeaders headers = new HttpHeaders();
        headers.add("X-MBX-APIKEY", apiKey);
        HttpEntity<Void> entity = new HttpEntity<Void>(headers);
        ResponseEntity<String> resp = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);
        return objectMapper.readTree(resp.getBody());
    }

    /**
     * 将 Binance query 按键名排序拼接后做 HMAC-SHA256，输出 {@code key=val&...&signature=hex}。
     *
     * @param params  多值 Map（每键取第一个值参与签名）
     * @param secret  API Secret
     * @return 带 signature 的完整 query 字符串
     * @throws Exception Mac 初始化失败等
     */
    private static String signBinanceQuery(MultiValueMap<String, String> params, String secret) throws Exception {
        TreeMap<String, String> sorted = new TreeMap<String, String>();
        for (Map.Entry<String, List<String>> e : params.entrySet()) {
            if (!e.getValue().isEmpty()) {
                sorted.put(e.getKey(), e.getValue().get(0));
            }
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> en : sorted.entrySet()) {
            if (sb.length() > 0) {
                sb.append('&');
            }
            sb.append(en.getKey()).append('=').append(en.getValue());
        }
        String sign = hmacSha256Hex(secret, sb.toString());
        return sb.toString() + "&signature=" + sign;
    }

    /**
     * Binance U 本位 {@code /fapi/v2/positionRisk}，过滤持仓量为 0 的项，转为统一 Map 列表。
     *
     * @param apiKey     API Key
     * @param secretKey  Secret
     * @return 非空持仓列表；非数组响应时返回空列表
     * @throws Exception 请求或解析失败
     */
    private List<Map<String, Object>> binanceGetPositions(String apiKey, String secretKey) throws Exception {
        JsonNode data = binanceGet("/fapi/v2/positionRisk", apiKey, secretKey, null, true);
        if (!data.isArray()) {
            return Collections.emptyList();
        }
        List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
        for (JsonNode p : data) {
            double amt = p.path("positionAmt").asDouble(0);
            if (amt == 0) {
                continue;
            }
            Map<String, Object> m = new LinkedHashMap<String, Object>();
            m.put("symbol", p.path("symbol").asText());
            m.put("side", amt > 0 ? "long" : "short");
            m.put("amount", Math.abs(amt));
            m.put("entryPrice", p.path("entryPrice").asDouble(0));
            m.put("markPrice", p.path("markPrice").asDouble(0));
            m.put("unrealizedPnl", p.path("unRealizedProfit").asDouble(0));
            m.put("leverage", p.path("leverage").asInt(0));
            m.put("liquidationPrice", p.path("liquidationPrice").asDouble(0));
            out.add(m);
        }
        return out;
    }

    /**
     * Binance 下单：合约先设杠杆 1x 再 {@code /fapi/v1/order}；现货走 {@code /api/v3/order}。
     *
     * @param apiKey     API Key
     * @param secretKey  Secret
     * @param symbol     合约/现货 symbol
     * @param side       BUY / SELL（内部转大写）
     * @param orderType  LIMIT / MARKET 等
     * @param quantity   数量
     * @param price      限价必填
     * @param futures    true 合约（positionSide BOTH）
     * @return orderId、symbol、status、side、price、quantity
     * @throws Exception 交易所返回 code&lt;0 时转为 {@link IllegalArgumentException}
     */
    private Map<String, Object> binancePlaceOrder(
            String apiKey, String secretKey, String symbol, String side, String orderType,
            double quantity, Double price, boolean futures) throws Exception {
        if (futures) {
            MultiValueMap<String, String> lev = new LinkedMultiValueMap<String, String>();
            lev.add("symbol", symbol);
            lev.add("leverage", "1");
            binancePost("/fapi/v1/leverage", apiKey, secretKey, lev, true);

            MultiValueMap<String, String> params = new LinkedMultiValueMap<String, String>();
            params.add("symbol", symbol);
            params.add("side", side.toUpperCase(Locale.ROOT));
            params.add("type", orderType.toUpperCase(Locale.ROOT));
            params.add("quantity", String.valueOf(quantity));
            params.add("positionSide", "BOTH");
            if ("LIMIT".equalsIgnoreCase(orderType) && price != null) {
                params.add("price", String.valueOf(price));
                params.add("timeInForce", "GTC");
            }
            JsonNode data = binancePost("/fapi/v1/order", apiKey, secretKey, params, true);
            if (data.has("code") && data.path("code").asInt(0) < 0) {
                throw new IllegalArgumentException("Binance下单失败: " + data.path("msg").asText());
            }
            Map<String, Object> r = new LinkedHashMap<String, Object>();
            r.put("orderId", String.valueOf(data.path("orderId").asLong()));
            r.put("symbol", data.path("symbol").asText());
            r.put("status", data.path("status").asText());
            r.put("side", data.path("side").asText());
            r.put("price", data.path("price").asText("0"));
            r.put("quantity", data.path("origQty").asText(String.valueOf(quantity)));
            return r;
        }
        MultiValueMap<String, String> params = new LinkedMultiValueMap<String, String>();
        params.add("symbol", symbol);
        params.add("side", side.toUpperCase(Locale.ROOT));
        params.add("type", orderType.toUpperCase(Locale.ROOT));
        params.add("quantity", String.valueOf(quantity));
        if ("LIMIT".equalsIgnoreCase(orderType) && price != null) {
            params.add("price", String.valueOf(price));
            params.add("timeInForce", "GTC");
        }
        JsonNode data = binancePost("/api/v3/order", apiKey, secretKey, params, false);
        if (data.has("code") && data.path("code").asInt(0) < 0) {
            throw new IllegalArgumentException("Binance下单失败: " + data.path("msg").asText());
        }
        Map<String, Object> r = new LinkedHashMap<String, Object>();
        r.put("orderId", String.valueOf(data.path("orderId").asLong()));
        r.put("symbol", data.path("symbol").asText());
        r.put("status", data.path("status").asText());
        r.put("side", data.path("side").asText());
        r.put("price", data.path("price").asText("0"));
        r.put("quantity", data.path("origQty").asText(String.valueOf(quantity)));
        return r;
    }

    /**
     * OKX {@code /api/v5/account/balance} 验钥；成功时填充 USDT 余额与统一账户标签。
     *
     * @param apiKey      OK-ACCESS-KEY
     * @param secretKey   用于签名
     * @param passphrase  OK-ACCESS-PASSPHRASE
     * @return 成功含 read+trade；失败含 error
     */
    private VerifyResult verifyOkx(String apiKey, String secretKey, String passphrase) {
        try {
            JsonNode root = okxGet("/api/v5/account/balance", apiKey, secretKey, passphrase, null);
            if (!"0".equals(root.path("code").asText())) {
                return new VerifyResult(false, Collections.<String>emptyList(), mapOf("error", root.path("msg").asText("验证失败")));
            }
            JsonNode details = root.path("data").path(0).path("details");
            String balance = "0";
            if (details.isArray()) {
                for (JsonNode d : details) {
                    if ("USDT".equals(d.path("ccy").asText())) {
                        balance = d.path("cashBal").asText("0");
                        break;
                    }
                }
            }
            Map<String, Object> info = new LinkedHashMap<String, Object>();
            info.put("uid", "");
            info.put("totalBalance", balance);
            info.put("accountType", "unified");
            info.put("accountTypeLabel", "统一账户");
            List<String> perms = new ArrayList<String>();
            perms.add("read");
            perms.add("trade");
            return new VerifyResult(true, perms, info);
        } catch (Exception e) {
            return new VerifyResult(false, Collections.<String>emptyList(), mapOf("error", e.getMessage()));
        }
    }

    /**
     * OKX 私有 GET：ISO 时间戳 + method + path + query 拼成 payload 后 Base64(HMAC-SHA256)。
     *
     * @param path         如 {@code /api/v5/account/balance}
     * @param apiKey       OK-ACCESS-KEY
     * @param secretKey    Secret
     * @param passphrase   Passphrase
     * @param queryParams  可选 query，null 或空则无 query 段
     * @return JSON 根节点（含 code、msg、data）
     * @throws Exception 网络或解析失败
     */
    private JsonNode okxGet(String path, String apiKey, String secretKey, String passphrase, MultiValueMap<String, String> queryParams)
            throws Exception {
        String query = "";
        if (queryParams != null && !queryParams.isEmpty()) {
            StringBuilder q = new StringBuilder();
            for (Map.Entry<String, List<String>> e : queryParams.entrySet()) {
                for (String v : e.getValue()) {
                    if (q.length() > 0) {
                        q.append('&');
                    }
                    q.append(e.getKey()).append('=').append(v);
                }
            }
            query = "?" + q;
        }
        String ts = DateTimeFormatter.ISO_INSTANT.format(Instant.now());
        String signPayload = ts + "GET" + path + query;
        String sign = okxSign(signPayload, secretKey);
        String url = OKX_BASE + path + query;
        HttpHeaders headers = new HttpHeaders();
        headers.add("OK-ACCESS-KEY", apiKey);
        headers.add("OK-ACCESS-SIGN", sign);
        headers.add("OK-ACCESS-TIMESTAMP", ts);
        headers.add("OK-ACCESS-PASSPHRASE", passphrase);
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Void> entity = new HttpEntity<Void>(headers);
        ResponseEntity<String> resp = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
        return objectMapper.readTree(resp.getBody());
    }

    /**
     * OKX 私有 POST：签名字段为 timestamp + {@code "POST"} + path + body（无换行拼接）。
     *
     * @param path         如 {@code /api/v5/trade/order}
     * @param apiKey       OK-ACCESS-KEY
     * @param secretKey    Secret
     * @param passphrase   Passphrase
     * @param jsonBody     请求体 JSON 字符串（参与签名）
     * @return JSON 根节点
     * @throws Exception 同上
     */
    private JsonNode okxPost(String path, String apiKey, String secretKey, String passphrase, String jsonBody) throws Exception {
        String ts = DateTimeFormatter.ISO_INSTANT.format(Instant.now());
        String signPayload = ts + "POST" + path + jsonBody;
        String sign = okxSign(signPayload, secretKey);
        HttpHeaders headers = new HttpHeaders();
        headers.add("OK-ACCESS-KEY", apiKey);
        headers.add("OK-ACCESS-SIGN", sign);
        headers.add("OK-ACCESS-TIMESTAMP", ts);
        headers.add("OK-ACCESS-PASSPHRASE", passphrase);
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> entity = new HttpEntity<String>(jsonBody, headers);
        String body = restTemplate.postForObject(OKX_BASE + path, entity, String.class);
        return objectMapper.readTree(body);
    }

    /**
     * OKX v5 私有接口签名：HMAC-SHA256(payload) 再 Base64 编码。
     *
     * @param payload  timestamp + method + path + (query|body) 拼接串
     * @param secret   Secret Key 字节为 UTF-8
     * @return Base64 签名字符串
     * @throws Exception Mac 相关异常
     */
    private static String okxSign(String payload, String secret) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return Base64.getEncoder().encodeToString(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
    }

    /**
     * OKX {@code /api/v5/account/positions}，过滤 pos 为 0，映射为与 Binance 侧相近的 Map 字段名。
     *
     * @param apiKey      API Key
     * @param secretKey   Secret
     * @param passphrase  Passphrase
     * @return 持仓列表；code 非 0 时返回空列表
     * @throws Exception 请求失败
     */
    private List<Map<String, Object>> okxGetPositions(String apiKey, String secretKey, String passphrase) throws Exception {
        JsonNode root = okxGet("/api/v5/account/positions", apiKey, secretKey, passphrase, null);
        if (!"0".equals(root.path("code").asText())) {
            return Collections.emptyList();
        }
        List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
        for (JsonNode p : root.path("data")) {
            if (p.path("pos").asDouble(0) == 0) {
                continue;
            }
            Map<String, Object> m = new LinkedHashMap<String, Object>();
            m.put("symbol", p.path("instId").asText());
            m.put("side", p.path("posSide").asText());
            m.put("amount", p.path("pos").asDouble(0));
            m.put("entryPrice", p.path("avgPx").asDouble(0));
            m.put("markPrice", p.path("markPx").asDouble(0));
            m.put("unrealizedPnl", p.path("upl").asDouble(0));
            m.put("leverage", (int) p.path("lever").asDouble(1));
            m.put("liquidationPrice", p.path("liqPx").asDouble(0));
            out.add(m);
        }
        return out;
    }

    /**
     * OKX {@code /api/v5/trade/order}：instId、tdMode、side、ordType、sz，限价带 px。
     *
     * @param apiKey       API Key
     * @param secretKey    Secret
     * @param passphrase   Passphrase
     * @param symbol       产品 ID（如 BTC-USDT-SWAP）
     * @param side         buy / sell（转小写）
     * @param orderType    market / limit
     * @param quantity     sz
     * @param price        limit 时写入 px
     * @param tdMode       cross（合约）或 cash（现货）
     * @return 统一订单摘要；code 非 0 抛 {@link IllegalArgumentException}
     * @throws Exception 序列化或 HTTP 失败
     */
    private Map<String, Object> okxPlaceOrder(
            String apiKey, String secretKey, String passphrase,
            String symbol, String side, String orderType, double quantity, Double price, String tdMode) throws Exception {
        Map<String, Object> bodyMap = new LinkedHashMap<String, Object>();
        bodyMap.put("instId", symbol);
        bodyMap.put("tdMode", tdMode);
        bodyMap.put("side", side.toLowerCase(Locale.ROOT));
        bodyMap.put("ordType", "market".equalsIgnoreCase(orderType) ? "market" : "limit");
        bodyMap.put("sz", String.valueOf(quantity));
        if (price != null && "limit".equalsIgnoreCase(orderType)) {
            bodyMap.put("px", String.valueOf(price));
        }
        String jsonBody = objectMapper.writeValueAsString(bodyMap);
        JsonNode root = okxPost("/api/v5/trade/order", apiKey, secretKey, passphrase, jsonBody);
        if (!"0".equals(root.path("code").asText())) {
            throw new IllegalArgumentException("OKX下单失败: " + root.path("msg").asText());
        }
        JsonNode od = root.path("data").path(0);
        Map<String, Object> r = new LinkedHashMap<String, Object>();
        r.put("orderId", od.path("ordId").asText(""));
        r.put("symbol", symbol);
        r.put("status", "submitted");
        r.put("side", side);
        r.put("price", String.valueOf(price != null ? price : "market"));
        r.put("quantity", String.valueOf(quantity));
        return r;
    }

    /**
     * Binance 风格：HMAC-SHA256(secret, message)，摘要转小写十六进制字符串（无 Base64）。
     *
     * @param secret  API Secret
     * @param message query 串（不含 signature 字段）
     * @return 64 字符 hex
     * @throws Exception Mac 异常
     */
    private static String hmacSha256Hex(String secret, String message) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        byte[] raw = mac.doFinal(message.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        for (byte x : raw) {
            sb.append(String.format("%02x", x));
        }
        return sb.toString();
    }

    /**
     * 单键值 Map，用于错误信息等轻量结构。
     *
     * @param k1 键
     * @param v1 值
     * @return 新的 {@link LinkedHashMap}
     */
    private static Map<String, Object> mapOf(String k1, Object v1) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        m.put(k1, v1);
        return m;
    }
}
