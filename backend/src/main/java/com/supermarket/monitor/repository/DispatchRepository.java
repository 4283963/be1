package com.supermarket.monitor.repository;

import com.supermarket.monitor.entity.Dispatch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DispatchRepository extends JpaRepository<Dispatch, Long> {

    List<Dispatch> findAllByOrderByCreatedAtDesc();

    List<Dispatch> findByStatusOrderByCreatedAtDesc(String status);
}
