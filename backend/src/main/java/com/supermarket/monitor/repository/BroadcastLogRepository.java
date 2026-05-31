package com.supermarket.monitor.repository;

import com.supermarket.monitor.entity.BroadcastLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BroadcastLogRepository extends JpaRepository<BroadcastLog, Long> {
    List<BroadcastLog> findTop20ByOrderByCreatedAtDesc();
}
