package com.polyexecute.repository;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.polyexecute.model.ExecutionHistory;

@Repository
public interface ExecutionHistoryRepository extends JpaRepository<ExecutionHistory, Long> {

    List<ExecutionHistory> findAllByOrderByExecutedAtDesc(Pageable pageable);

    List<ExecutionHistory> findByLanguageOrderByExecutedAtDesc(String language, Pageable pageable);
}
