package com.quantpro.repo;

import com.quantpro.entity.ProfitRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * 日收益表 {@link com.quantpro.entity.ProfitRecord}；
 * 继承 {@link org.springframework.data.jpa.repository.JpaSpecificationExecutor} 以支持动态日期条件分页。
 */
public interface ProfitRecordRepository extends JpaRepository<ProfitRecord, Integer>, JpaSpecificationExecutor<ProfitRecord> {
}
