package com.quantpro.repo;

import com.quantpro.entity.TradeRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 成交记录表 {@link com.quantpro.entity.TradeRecord} 数据访问。
 */
public interface TradeRecordRepository extends JpaRepository<TradeRecord, Integer> {

    /** 用户成交分页，按创建时间倒序。 */
    Page<TradeRecord> findByUserUidOrderByCreatedAtDesc(String userUid, Pageable pageable);

    /** 用户成交总条数。 */
    long countByUserUid(String userUid);
}
