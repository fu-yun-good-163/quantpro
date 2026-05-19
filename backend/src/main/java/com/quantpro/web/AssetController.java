package com.quantpro.web;

import com.quantpro.api.ApiResponse;
import com.quantpro.config.CurrentUser;
import com.quantpro.entity.ProfitRecord;
import com.quantpro.entity.Strategy;
import com.quantpro.entity.TradeRecord;
import com.quantpro.entity.User;
import com.quantpro.entity.UserStrategy;
import com.quantpro.repo.ApiKeyRepository;
import com.quantpro.repo.ProfitRecordRepository;
import com.quantpro.repo.StrategyRepository;
import com.quantpro.repo.TradeRecordRepository;
import com.quantpro.repo.UserStrategyRepository;
import javax.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 资产与收益：总览快照、日收益分页、成交记录、止损相关跟单归档列表。
 */
@RestController
@RequestMapping("/assets")
@RequiredArgsConstructor
public class AssetController {

    /** 日收益明细。 */
    private final ProfitRecordRepository profitRecordRepository;
    /** 成交流水。 */
    private final TradeRecordRepository tradeRecordRepository;
    /** 跟单与止损列表。 */
    private final UserStrategyRepository userStrategyRepository;
    /** 策略名称等展示。 */
    private final StrategyRepository strategyRepository;
    /** 止损列表中展示交易所。 */
    private final ApiKeyRepository apiKeyRepository;

    @GetMapping("/overview")
    @Transactional(readOnly = true)
    public ApiResponse<Map<String, Object>> overview(@CurrentUser User user) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("totalAsset", user.getTotalAsset());
        m.put("totalProfit", "0.00");
        m.put("totalProfitRate", user.getProfitRate());
        m.put("todayProfit", user.getTodayProfit());
        m.put("todayRate", user.getTodayRate());
        return ApiResponse.ok(m);
    }

    @GetMapping("/profit-detail")
    @Transactional(readOnly = true)
    public ApiResponse<Map<String, Object>> profitDetail(
            @CurrentUser User user,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        int p = Math.max(1, page);
        int ps = Math.min(100, Math.max(1, pageSize));
        Specification<ProfitRecord> spec = (root, q, cb) -> {
            List<Predicate> parts = new ArrayList<>();
            parts.add(cb.equal(root.get("userUid"), user.getUid()));
            if (startDate != null && !startDate.trim().isEmpty()) {
                parts.add(cb.greaterThanOrEqualTo(root.get("date"), startDate));
            }
            if (endDate != null && !endDate.trim().isEmpty()) {
                parts.add(cb.lessThanOrEqualTo(root.get("date"), endDate));
            }
            return cb.and(parts.toArray(new Predicate[parts.size()]));
        };
        Page<ProfitRecord> result = profitRecordRepository.findAll(spec, PageRequest.of(p - 1, ps,
                org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "date")));
        List<Map<String, Object>> list = new ArrayList<>();
        for (ProfitRecord r : result.getContent()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("date", r.getDate());
            row.put("profit", r.getProfit());
            row.put("rate", r.getRate());
            row.put("strategyName", r.getStrategyName());
            list.add(row);
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("list", list);
        data.put("total", result.getTotalElements());
        return ApiResponse.ok(data);
    }

    @GetMapping("/trade-records")
    @Transactional(readOnly = true)
    public ApiResponse<Map<String, Object>> tradeRecords(
            @CurrentUser User user,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        int p = Math.max(1, page);
        int ps = Math.min(100, Math.max(1, pageSize));
        Page<TradeRecord> result = tradeRecordRepository.findByUserUidOrderByCreatedAtDesc(
                user.getUid(), PageRequest.of(p - 1, ps));
        List<Map<String, Object>> list = new ArrayList<>();
        for (TradeRecord r : result.getContent()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", r.getRecordId());
            row.put("symbol", r.getSymbol());
            row.put("side", r.getSide());
            row.put("price", r.getPrice());
            row.put("amount", r.getAmount());
            row.put("total", r.getTotal());
            row.put("status", r.getStatus());
            row.put("exchange", r.getExchange());
            row.put("strategyName", r.getStrategyName());
            row.put("createdAt", DateTimeFormatter.ISO_INSTANT.format(r.getCreatedAt()) + "Z");
            list.add(row);
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("list", list);
        data.put("total", result.getTotalElements());
        return ApiResponse.ok(data);
    }

    @GetMapping("/stoploss")
    @Transactional(readOnly = true)
    public ApiResponse<Map<String, Object>> stoploss(
            @CurrentUser User user,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        int p = Math.max(1, page);
        int ps = Math.min(100, Math.max(1, pageSize));
        Page<UserStrategy> result = userStrategyRepository.pageStoplossByUser(user.getUid(), PageRequest.of(p - 1, ps));
        List<Map<String, Object>> list = new ArrayList<>();
        for (UserStrategy us : result.getContent()) {
            Strategy s = strategyRepository.findByStrategyId(us.getStrategyId()).orElse(null);
            if (s == null) {
                continue;
            }
            String exchange = apiKeyRepository.findByKeyId(us.getApiKeyId())
                    .map(k -> k.getExchange().toLowerCase(Locale.ROOT))
                    .orElse("");
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("followId", us.getFollowId());
            row.put("name", s.getName());
            row.put("exchange", exchange);
            row.put("type", s.getCategory());
            row.put("profit", us.getCurrentProfit());
            row.put("startTime", us.getStartedAt() != null ? DateTimeFormatter.ISO_INSTANT.format(us.getStartedAt()) + "Z" : "");
            row.put("duration", formatDuration(us.getDurationSeconds()));
            row.put("stopTime", us.getStoppedAt() != null ? DateTimeFormatter.ISO_INSTANT.format(us.getStoppedAt()) + "Z" : "");
            row.put("stopReason", us.getStopReason());
            row.put("lossRate", us.getLossRate());
            list.add(row);
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("list", list);
        data.put("total", result.getTotalElements());
        return ApiResponse.ok(data);
    }

    @GetMapping("/chart")
    @Transactional(readOnly = true)
    public ApiResponse<Map<String, Object>> chart(
            @CurrentUser User user,
            @RequestParam(defaultValue = "6m") String period) {
        Map<String, Object> data = new LinkedHashMap<>();
        Map<String, List<Map<String, Object>>> chartData = new LinkedHashMap<>();

        List<Map<String, Object>> sixMonth = new ArrayList<>();
        sixMonth.add(createChartPoint("1月", 18500));
        sixMonth.add(createChartPoint("2月", 19200));
        sixMonth.add(createChartPoint("3月", 21000));
        sixMonth.add(createChartPoint("4月", 23100));
        sixMonth.add(createChartPoint("5月", 26300));
        sixMonth.add(createChartPoint("6月", 28640));
        chartData.put("6m", sixMonth);

        List<Map<String, Object>> oneYear = new ArrayList<>();
        oneYear.add(createChartPoint("7月", 15000));
        oneYear.add(createChartPoint("8月", 15800));
        oneYear.add(createChartPoint("9月", 16200));
        oneYear.add(createChartPoint("10月", 15900));
        oneYear.add(createChartPoint("11月", 17500));
        oneYear.add(createChartPoint("12月", 18800));
        oneYear.add(createChartPoint("1月", 18500));
        oneYear.add(createChartPoint("2月", 19800));
        oneYear.add(createChartPoint("3月", 21000));
        oneYear.add(createChartPoint("4月", 23100));
        oneYear.add(createChartPoint("5月", 26300));
        oneYear.add(createChartPoint("6月", 28640));
        chartData.put("1y", oneYear);

        List<Map<String, Object>> all = new ArrayList<>();
        all.add(createChartPoint("24/1", 10000));
        all.add(createChartPoint("24/3", 11200));
        all.add(createChartPoint("24/5", 12800));
        all.add(createChartPoint("24/7", 13500));
        all.add(createChartPoint("24/9", 14900));
        all.add(createChartPoint("24/11", 16000));
        all.add(createChartPoint("25/1", 17200));
        all.add(createChartPoint("25/3", 19500));
        all.add(createChartPoint("25/5", 22000));
        all.add(createChartPoint("25/6", 28640));
        chartData.put("all", all);

        data.put("chartData", chartData);
        return ApiResponse.ok(data);
    }

    private Map<String, Object> createChartPoint(String label, int value) {
        Map<String, Object> point = new LinkedHashMap<>();
        point.put("label", label);
        point.put("value", value);
        return point;
    }

    private static String formatDuration(Integer seconds) {
        if (seconds == null || seconds == 0) {
            return "0天";
        }
        int s = seconds;
        int days = s / 86400;
        int hours = (s % 86400) / 3600;
        if (days > 0) {
            return days + "天" + hours + "小时";
        }
        return hours + "小时";
    }
}
