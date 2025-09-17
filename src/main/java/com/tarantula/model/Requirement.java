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
 * Requirement entity representing system requirements linked to test cases
 * Java 11 Compatible Version
 */
@Entity
@Table(name = "requirements")
@EntityListeners(AuditingEntityListener.class)
public class Requirement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String externalId;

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

    @ManyToMany(mappedBy = "requirements", fetch = FetchType.LAZY)
    private Set<Case> cases = new HashSet<>();

    public Requirement() {}

    public Requirement(String name, String description, Project project) {
        this.name = name;
        this.description = description;
        this.project = project;
    }

    public void addCase(Case testCase) {
        cases.add(testCase);
        testCase.getRequirements().add(this);
    }

    public void removeCase(Case testCase) {
        cases.remove(testCase);
        testCase.getRequirements().remove(this);
    }

    public Set<Case> getActiveCases() {
        return cases.stream().filter(Case::isActive).collect(Collectors.toSet());
    }

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getExternalId() { return externalId; }
    public void setExternalId(String externalId) { this.externalId = externalId; }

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
        if (!(o instanceof Requirement)) return false;
        Requirement that = (Requirement) o;
        return Objects.equals(name, that.name) && Objects.equals(project, that.project);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, project);
    }

    @Override
    public String toString() {
        return "Requirement{id=" + id + ", name='" + name + "'}";
    }
}