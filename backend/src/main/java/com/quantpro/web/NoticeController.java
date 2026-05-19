package com.quantpro.web;

import com.quantpro.api.ApiResponse;
import com.quantpro.config.CurrentUser;
import com.quantpro.entity.Notice;
import com.quantpro.entity.User;
import com.quantpro.repo.NoticeRepository;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
public class NoticeController {

    private final NoticeRepository noticeRepository;

    private static final Map<String, String> TYPE_NAMES = new LinkedHashMap<String, String>();

    static {
        TYPE_NAMES.put("system", "系统公告");
        TYPE_NAMES.put("maintenance", "维护通知");
        TYPE_NAMES.put("activity", "活动公告");
        TYPE_NAMES.put("update", "版本更新");
    }

    // ==================== 后台管理接口 ====================

    @GetMapping("/admin/notices")
    @Transactional(readOnly = true)
    public ApiResponse<Map<String, Object>> getNoticeList(
            @CurrentUser User currentUser,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String type) {

        if (!currentUser.getUid().startsWith("admin_")) {
            return ApiResponse.fail(403, "无权限访问");
        }

        Pageable pageable = PageRequest.of(page - 1, pageSize, Sort.by(Sort.Direction.DESC, "publishTime", "createdAt"));
        Page<Notice> noticePage;
        long total;

        if (status != null && !status.trim().isEmpty() && type != null && !type.trim().isEmpty()) {
            noticePage = noticeRepository.findByStatusAndType(status, type, pageable);
            total = noticePage.getTotalElements();
        } else if (status != null && !status.trim().isEmpty()) {
            noticePage = noticeRepository.findByStatus(status, pageable);
            total = noticePage.getTotalElements();
        } else if (type != null && !type.trim().isEmpty()) {
            noticePage = noticeRepository.findByType(type, pageable);
            total = noticePage.getTotalElements();
        } else {
            noticePage = noticeRepository.findAll(pageable);
            total = noticePage.getTotalElements();
        }

        List<Notice> notices = noticePage.getContent();

        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = keyword.trim().toLowerCase();
            notices = notices.stream()
                    .filter(n -> n.getTitle().toLowerCase().contains(kw))
                    .collect(Collectors.toList());
        }

        List<Map<String, Object>> list = notices.stream()
                .map(this::convertToNoticeVO)
                .collect(Collectors.toList());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("list", list);
        result.put("total", total);
        result.put("page", page);
        result.put("pageSize", pageSize);

        return ApiResponse.ok(result);
    }

    @PostMapping("/admin/notices")
    @Transactional
    public ApiResponse<Map<String, Object>> createNotice(
            @CurrentUser User currentUser,
            @Valid @RequestBody CreateNoticeReq body) {

        if (!currentUser.getUid().startsWith("admin_")) {
            return ApiResponse.fail(403, "无权限访问");
        }

        Notice notice = new Notice();
        notice.setTitle(body.getTitle());
        notice.setType(body.getType() != null ? body.getType() : "system");
        notice.setContent(body.getContent());
        notice.setTop(body.isTop());
        notice.setStatus("published");
        notice.setEffectiveTime(body.getEffectiveTime());
        notice.setExpireTime(body.getExpireTime());
        notice.setPublishTime(LocalDateTime.now());

        noticeRepository.save(notice);

        return ApiResponse.ok(convertToNoticeVO(notice));
    }

    @PutMapping("/admin/notices/{id}")
    @Transactional
    public ApiResponse<Map<String, Object>> updateNotice(
            @CurrentUser User currentUser,
            @PathVariable Integer id,
            @RequestBody UpdateNoticeReq body) {

        if (!currentUser.getUid().startsWith("admin_")) {
            return ApiResponse.fail(403, "无权限访问");
        }

        Notice notice = noticeRepository.findById(id).orElse(null);
        if (notice == null) {
            return ApiResponse.fail(4001, "公告不存在");
        }

        if (body.getTitle() != null) notice.setTitle(body.getTitle());
        if (body.getType() != null) notice.setType(body.getType());
        if (body.getContent() != null) notice.setContent(body.getContent());
        if (body.getTop() != null) notice.setTop(body.getTop());
        if (body.getEffectiveTime() != null) notice.setEffectiveTime(body.getEffectiveTime());
        if (body.getExpireTime() != null) notice.setExpireTime(body.getExpireTime());

        noticeRepository.save(notice);

        return ApiResponse.ok(convertToNoticeVO(notice));
    }

    @PutMapping("/admin/notices/{id}/offline")
    @Transactional
    public ApiResponse<Map<String, Object>> offlineNotice(
            @CurrentUser User currentUser,
            @PathVariable Integer id) {

        if (!currentUser.getUid().startsWith("admin_")) {
            return ApiResponse.fail(403, "无权限访问");
        }

        Notice notice = noticeRepository.findById(id).orElse(null);
        if (notice == null) {
            return ApiResponse.fail(4001, "公告不存在");
        }

        notice.setStatus("offline");
        noticeRepository.save(notice);

        return ApiResponse.ok(convertToNoticeVO(notice));
    }

    @PutMapping("/admin/notices/{id}/publish")
    @Transactional
    public ApiResponse<Map<String, Object>> publishNotice(
            @CurrentUser User currentUser,
            @PathVariable Integer id) {

        if (!currentUser.getUid().startsWith("admin_")) {
            return ApiResponse.fail(403, "无权限访问");
        }

        Notice notice = noticeRepository.findById(id).orElse(null);
        if (notice == null) {
            return ApiResponse.fail(4001, "公告不存在");
        }

        notice.setStatus("published");
        notice.setPublishTime(LocalDateTime.now());
        noticeRepository.save(notice);

        return ApiResponse.ok(convertToNoticeVO(notice));
    }

    // ==================== 用户端接口 ====================

    @GetMapping("/notices")
    @Transactional(readOnly = true)
    public ApiResponse<List<Map<String, Object>>> getUserNotices(
            @RequestParam(required = false) String type) {

        LocalDateTime now = LocalDateTime.now();
        List<Notice> notices;

        if (type != null && !type.trim().isEmpty()) {
            notices = noticeRepository.findEffectiveNoticesByType(type, now);
        } else {
            notices = noticeRepository.findEffectiveNotices(now);
        }

        List<Map<String, Object>> list = notices.stream()
                .map(this::convertToUserNoticeVO)
                .collect(Collectors.toList());

        return ApiResponse.ok(list);
    }

    // ==================== 工具方法 ====================

    private Map<String, Object> convertToNoticeVO(Notice notice) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", notice.getId());
        m.put("title", notice.getTitle());
        m.put("type", notice.getType());
        m.put("typeName", TYPE_NAMES.getOrDefault(notice.getType(), notice.getType()));
        m.put("content", notice.getContent());
        m.put("isTop", notice.isTop());
        m.put("status", notice.getStatus());
        m.put("effectiveTime", notice.getEffectiveTime() != null ? notice.getEffectiveTime().toString() : "");
        m.put("expireTime", notice.getExpireTime() != null ? notice.getExpireTime().toString() : "");
        m.put("publishTime", notice.getPublishTime() != null ? notice.getPublishTime().toString() : "");
        m.put("createdAt", notice.getCreatedAt() != null ? notice.getCreatedAt().toString() : "");
        m.put("updatedAt", notice.getUpdatedAt() != null ? notice.getUpdatedAt().toString() : "");
        return m;
    }

    private Map<String, Object> convertToUserNoticeVO(Notice notice) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", notice.getId());
        m.put("title", notice.getTitle());
        m.put("type", notice.getType());
        m.put("typeName", TYPE_NAMES.getOrDefault(notice.getType(), notice.getType()));
        m.put("content", notice.getContent());
        m.put("isTop", notice.isTop());
        m.put("publishTime", notice.getPublishTime() != null ? notice.getPublishTime().atZone(ZoneId.systemDefault()).toInstant().toString() : "");
        return m;
    }

    // ==================== 请求体 ====================

    @Data
    public static class CreateNoticeReq {
        @NotBlank(message = "公告标题不能为空")
        private String title;

        private String type;

        @NotBlank(message = "公告内容不能为空")
        private String content;

        private boolean top;

        private LocalDateTime effectiveTime;

        private LocalDateTime expireTime;
    }

    @Data
    public static class UpdateNoticeReq {
        private String title;

        private String type;

        private String content;

        private Boolean top;

        private LocalDateTime effectiveTime;

        private LocalDateTime expireTime;
    }
}
