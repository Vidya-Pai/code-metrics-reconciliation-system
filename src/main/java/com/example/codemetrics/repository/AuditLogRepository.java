package com.example.codemetrics.repository;

import com.example.codemetrics.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findByFilePathOrderByReconciledAtDesc(String filePath);
}
