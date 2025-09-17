package com.tarantula.model;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * CaseExecution entity representing execution of a test case within an execution
 * Java 11 Compatible Version
 */
@Entity
@Table(name = "case_executions")
@EntityListeners(AuditingEntityListener.class)
public class CaseExecution {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "case_id")
    private Case testCase;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "execution_id")
    private Execution execution;

    @Enumerated(EnumType.STRING)
    private ResultType result = ResultType.NOT_RUN;

    private Integer position;

    private String title;

    private Long caseVersion;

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

    @OneToMany(mappedBy = "caseExecution", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<StepExecution> stepExecutions = new HashSet<>();

    public CaseExecution() {}

    public CaseExecution(Case testCase, Execution execution, Integer position) {
        this.testCase = testCase;
        this.execution = execution;
        this.position = position;
        this.title = testCase.getTitle();
        this.caseVersion = testCase.getVersion();
    }

    public boolean isCompleted() { return result != ResultType.NOT_RUN; }
    public boolean isPassed() { return result == ResultType.PASSED; }
    public boolean isFailed() { return result == ResultType.FAILED; }

    public long getDuration() {
        if (stepExecutions.isEmpty()) return 0;

        LocalDateTime earliest = stepExecutions.stream()
            .map(StepExecution::getExecutedAt)
            .filter(Objects::nonNull)
            .min(LocalDateTime::compareTo)
            .orElse(null);

        LocalDateTime latest = stepExecutions.stream()
            .map(StepExecution::getExecutedAt)
            .filter(Objects::nonNull)
            .max(LocalDateTime::compareTo)
            .orElse(null);

        if (earliest != null && latest != null) {
            return java.time.Duration.between(earliest, latest).toMinutes();
        }

        return 0;
    }

    public void updateCaseVersion(Long newVersion, User updater) {
        this.caseVersion = newVersion;
        this.title = testCase.getTitle();
    }

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Case getTestCase() { return testCase; }
    public void setTestCase(Case testCase) { this.testCase = testCase; }

    public Execution getExecution() { return execution; }
    public void setExecution(Execution execution) { this.execution = execution; }

    public ResultType getResult() { return result; }
    public void setResult(ResultType result) { this.result = result; }

    public Integer getPosition() { return position; }
    public void setPosition(Integer position) { this.position = position; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public Long getCaseVersion() { return caseVersion; }
    public void setCaseVersion(Long caseVersion) { this.caseVersion = caseVersion; }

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

    public Set<StepExecution> getStepExecutions() { return stepExecutions; }
    public void setStepExecutions(Set<StepExecution> stepExecutions) { this.stepExecutions = stepExecutions; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CaseExecution)) return false;
        CaseExecution that = (CaseExecution) o;
        return Objects.equals(testCase, that.testCase) && Objects.equals(execution, that.execution);
    }

    @Override
    public int hashCode() {
        return Objects.hash(testCase, execution);
    }

    @Override
    public String toString() {
        return "CaseExecution{id=" + id + ", title='" + title + "', result=" + result + "}";
    }
}