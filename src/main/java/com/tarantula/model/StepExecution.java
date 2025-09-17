package com.tarantula.model;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * StepExecution entity representing execution of individual test steps
 * Java 11 Compatible Version
 */
@Entity
@Table(name = "step_executions")
@EntityListeners(AuditingEntityListener.class)
public class StepExecution {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "step_id")
    private Step step;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "case_execution_id")
    private CaseExecution caseExecution;

    @Enumerated(EnumType.STRING)
    private ResultType result = ResultType.NOT_RUN;

    @Column(columnDefinition = "TEXT")
    private String actualResult;

    @Column(columnDefinition = "TEXT")
    private String notes;

    private LocalDateTime executedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "executed_by")
    private User executedBy;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    public StepExecution() {}

    public StepExecution(Step step, CaseExecution caseExecution) {
        this.step = step;
        this.caseExecution = caseExecution;
    }

    public boolean isCompleted() { return result != ResultType.NOT_RUN; }
    public boolean isPassed() { return result == ResultType.PASSED; }
    public boolean isFailed() { return result == ResultType.FAILED; }

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Step getStep() { return step; }
    public void setStep(Step step) { this.step = step; }

    public CaseExecution getCaseExecution() { return caseExecution; }
    public void setCaseExecution(CaseExecution caseExecution) { this.caseExecution = caseExecution; }

    public ResultType getResult() { return result; }
    public void setResult(ResultType result) { this.result = result; }

    public String getActualResult() { return actualResult; }
    public void setActualResult(String actualResult) { this.actualResult = actualResult; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public LocalDateTime getExecutedAt() { return executedAt; }
    public void setExecutedAt(LocalDateTime executedAt) { this.executedAt = executedAt; }

    public User getExecutedBy() { return executedBy; }
    public void setExecutedBy(User executedBy) { this.executedBy = executedBy; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof StepExecution)) return false;
        StepExecution that = (StepExecution) o;
        return Objects.equals(step, that.step) && Objects.equals(caseExecution, that.caseExecution);
    }

    @Override
    public int hashCode() {
        return Objects.hash(step, caseExecution);
    }

    @Override
    public String toString() {
        return "StepExecution{id=" + id + ", result=" + result + "}";
    }
}