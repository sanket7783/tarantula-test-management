package com.tarantula.repository;

import com.tarantula.model.Execution;
import com.tarantula.model.Project;
import com.tarantula.model.TestArea;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for Execution entities
 * Java 11 Compatible Version
 */
@Repository
public interface ExecutionRepository extends JpaRepository<Execution, Long> {

    List<Execution> findByProjectAndDeletedFalse(Project project);

    List<Execution> findByProjectIdAndDeletedFalse(Long projectId);

    @Query("SELECT e FROM Execution e WHERE e.testArea = :testArea AND e.deleted = false")
    List<Execution> findByTestAreaAndNotDeleted(@Param("testArea") TestArea testArea);

    @Query("SELECT e FROM Execution e WHERE e.createdAt BETWEEN :startDate AND :endDate AND e.deleted = false")
    List<Execution> findByCreatedAtBetweenAndDeletedFalse(@Param("startDate") LocalDateTime startDate, 
                                                          @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COUNT(e) FROM Execution e WHERE e.project.id = :projectId AND e.deleted = false")
    long countActiveExecutionsByProjectId(@Param("projectId") Long projectId);

    @Query("SELECT e FROM Execution e JOIN e.caseExecutions ce WHERE ce.testCase.id = :caseId AND e.deleted = false")
    List<Execution> findByCaseId(@Param("caseId") Long caseId);
}