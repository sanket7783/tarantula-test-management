package com.tarantula.model;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Execution entity representing a test execution session
 * Java 11 Compatible Version
 */
@Entity
@Table(name = "executions")
@EntityListeners(AuditingEntityListener.class)
public class Execution {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    private boolean deleted = false;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id")
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_object_id")
    private TestObject testObject;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_area_id")
    private TestArea testArea;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "execution", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<CaseExecution> caseExecutions = new HashSet<>();

    public Execution() {}

    public Execution(String name, Project project) {
        this.name = name;
        this.project = project;
    }

    public Set<CaseExecution> getActiveCaseExecutions() {
        return caseExecutions.stream()
            .filter(ce -> !ce.getTestCase().isDeleted())
            .collect(Collectors.toSet());
    }

    public long getTotalCases() {
        return caseExecutions.size();
    }

    public long getPassedCases() {
        return caseExecutions.stream()
            .mapToLong(ce -> ce.getResult() == ResultType.PASSED ? 1 : 0)
            .sum();
    }

    public long getFailedCases() {
        return caseExecutions.stream()
            .mapToLong(ce -> ce.getResult() == ResultType.FAILED ? 1 : 0)
            .sum();
    }

    public long getSkippedCases() {
        return caseExecutions.stream()
            .mapToLong(ce -> ce.getResult() == ResultType.SKIPPED ? 1 : 0)
            .sum();
    }

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public boolean isDeleted() { return deleted; }
    public void setDeleted(boolean deleted) { this.deleted = deleted; }

    public Project getProject() { return project; }
    public void setProject(Project project) { this.project = project; }

    public TestObject getTestObject() { return testObject; }
    public void setTestObject(TestObject testObject) { this.testObject = testObject; }

    public TestArea getTestArea() { return testArea; }
    public void setTestArea(TestArea testArea) { this.testArea = testArea; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public Set<CaseExecution> getCaseExecutions() { return caseExecutions; }
    public void setCaseExecutions(Set<CaseExecution> caseExecutions) { this.caseExecutions = caseExecutions; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Execution)) return false;
        Execution execution = (Execution) o;
        return Objects.equals(id, execution.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Execution{id=" + id + ", name='" + name + "', deleted=" + deleted + "}";
    }
}