package com.supermarket.monitor.repository;

import com.supermarket.monitor.entity.SlipRiskRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SlipRiskRecordRepository extends JpaRepository<SlipRiskRecord, Long> {
    List<SlipRiskRecord> findTop20ByOrderByCreatedAtDesc();
}
