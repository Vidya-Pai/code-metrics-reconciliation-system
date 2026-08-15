package com.example.codemetrics.repository;

import com.example.codemetrics.entity.ReconciledMetric;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ReconciledMetricRepository extends JpaRepository<ReconciledMetric, Long> {
    Optional<ReconciledMetric> findByFilePath(String filePath);
}
