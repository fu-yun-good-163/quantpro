package com.quantpro.repo;

import com.quantpro.entity.Notice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface NoticeRepository extends JpaRepository<Notice, Integer> {

    Page<Notice> findByStatus(String status, Pageable pageable);

    Page<Notice> findByType(String type, Pageable pageable);

    Page<Notice> findByStatusAndType(String status, String type, Pageable pageable);

    @Query("SELECT n FROM Notice n WHERE n.status = 'published' " +
           "AND (n.effectiveTime IS NULL OR n.effectiveTime <= :now) " +
           "AND (n.expireTime IS NULL OR n.expireTime >= :now) " +
           "ORDER BY n.top DESC, n.publishTime DESC")
    List<Notice> findEffectiveNotices(@Param("now") LocalDateTime now);

    @Query("SELECT n FROM Notice n WHERE n.status = 'published' " +
           "AND n.type = :type " +
           "AND (n.effectiveTime IS NULL OR n.effectiveTime <= :now) " +
           "AND (n.expireTime IS NULL OR n.expireTime >= :now) " +
           "ORDER BY n.top DESC, n.publishTime DESC")
    List<Notice> findEffectiveNoticesByType(@Param("type") String type, @Param("now") LocalDateTime now);
}
