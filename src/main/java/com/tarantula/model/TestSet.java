package com.tarantula.model;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * TestSet entity representing a collection of test cases
 * Java 11 Compatible Version
 */
@Entity
@Table(name = "test_sets")
@EntityListeners(AuditingEntityListener.class)
public class TestSet {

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

    @Version
    private Long version = 0L;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    @ManyToMany(mappedBy = "testSets", fetch = FetchType.LAZY)
    private Set<Case> cases = new HashSet<>();

    public TestSet() {}

    public TestSet(String name, String description, Project project) {
        this.name = name;
        this.description = description;
        this.project = project;
    }

    public Set<Case> getActiveCases() {
        return cases.stream().filter(Case::isActive).collect(Collectors.toSet());
    }

    public long getCaseCount() {
        return getActiveCases().size();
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

    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public Set<Case> getCases() { return cases; }
    public void setCases(Set<Case> cases) { this.cases = cases; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TestSet)) return false;
        TestSet testSet = (TestSet) o;
        return Objects.equals(name, testSet.name) && Objects.equals(project, testSet.project);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, project);
    }

    @Override
    public String toString() {
        return "TestSet{id=" + id + ", name='" + name + "'}";
    }
}