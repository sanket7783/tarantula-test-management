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
 * TestArea entity representing organizational areas for test cases
 * Java 11 Compatible Version
 */
@Entity
@Table(name = "test_areas")
@EntityListeners(AuditingEntityListener.class)
public class TestArea {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(unique = true)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id")
    private Project project;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    @ManyToMany(mappedBy = "testAreas", fetch = FetchType.LAZY)
    private Set<Case> cases = new HashSet<>();

    @OneToMany(mappedBy = "testArea", fetch = FetchType.LAZY)
    private Set<ProjectAssignment> assignments = new HashSet<>();

    @OneToMany(mappedBy = "testArea", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<Execution> executions = new HashSet<>();

    public TestArea() {}

    public TestArea(String name, Project project) {
        this.name = name;
        this.project = project;
    }

    public Set<Case> getActiveCases() {
        return cases.stream().filter(Case::isActive).collect(Collectors.toSet());
    }

    public Set<Execution> getActiveExecutions() {
        return executions.stream().filter(e -> !e.isDeleted()).collect(Collectors.toSet());
    }

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Project getProject() { return project; }
    public void setProject(Project project) { this.project = project; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public Set<Case> getCases() { return cases; }
    public void setCases(Set<Case> cases) { this.cases = cases; }

    public Set<ProjectAssignment> getAssignments() { return assignments; }
    public void setAssignments(Set<ProjectAssignment> assignments) { this.assignments = assignments; }

    public Set<Execution> getExecutions() { return executions; }
    public void setExecutions(Set<Execution> executions) { this.executions = executions; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TestArea)) return false;
        TestArea testArea = (TestArea) o;
        return Objects.equals(name, testArea.name) && Objects.equals(project, testArea.project);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, project);
    }

    @Override
    public String toString() {
        return "TestArea{id=" + id + ", name='" + name + "'}";
    }
}