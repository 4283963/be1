package com.supermarket.monitor.repository;

import com.supermarket.monitor.entity.Alarm;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlarmRepository extends JpaRepository<Alarm, Long> {

    List<Alarm> findByStatusOrderByCreatedAtDesc(String status);

    List<Alarm> findAllByOrderByCreatedAtDesc();
}
