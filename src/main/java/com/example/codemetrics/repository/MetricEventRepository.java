package com.example.codemetrics.repository;

import com.example.codemetrics.entity.MetricEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MetricEventRepository extends JpaRepository<MetricEvent, Long> {
    Optional<MetricEvent> findByEventId(String eventId);
    boolean existsByEventId(String eventId);
}
