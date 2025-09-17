package com.tarantula.model;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Project entity representing a test management project
 * Based on Rails Project model from original Tarantula
 * Access rights are given on a per-project basis
 * Java 11 Compatible Version
 */
@Entity
@Table(name = "projects")
@EntityListeners(AuditingEntityListener.class)
public class Project {

    public enum Priority {
        HIGH(1, "high"),
        NORMAL(0, "normal"), 
        LOW(-1, "low");

        private final int value;
        private final String name;

        Priority(int value, String name) {
            this.value = value;
            this.name = name;
        }

        public int getValue() { return value; }
        public String getName() { return name; }
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 255)
    @Column(unique = true)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    private boolean deleted = false;
    private boolean library = false; // For template projects

    @Version
    private Long version = 0L;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    // Relationships
    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<ProjectAssignment> assignments = new HashSet<>();

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<Case> cases = new HashSet<>();

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<Requirement> requirements = new HashSet<>();

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<TestSet> testSets = new HashSet<>();

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<Execution> executions = new HashSet<>();

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<TestObject> testObjects = new HashSet<>();

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<TestArea> testAreas = new HashSet<>();

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<Tag> tags = new HashSet<>();

    // Constructors
    public Project() {}

    public Project(String name, String description) {
        this.name = name;
        this.description = description;
    }

    // Business methods
    public Set<User> getUsers() {
        Set<User> users = new HashSet<>();
        for (ProjectAssignment assignment : assignments) {
            if (!"ADMIN".equals(assignment.getGroup().name())) {
                users.add(assignment.getUser());
            }
        }
        return users;
    }

    public List<ProjectAssignment> getManagers() {
        return assignments.stream()
            .filter(pa -> ProjectAssignment.Role.MANAGER.equals(pa.getGroup()))
            .collect(Collectors.toList());
    }

    public Set<Case> getActiveCases() {
        return cases.stream()
            .filter(c -> !c.isDeleted() && !c.isArchived())
            .collect(Collectors.toSet());
    }

    public Set<Execution> getActiveExecutions() {
        return executions.stream()
            .filter(e -> !e.isDeleted())
            .collect(Collectors.toSet());
    }

    public void setTestAreas(String testAreasStr) {
        if (testAreasStr == null || testAreasStr.trim().isEmpty()) {
            return;
        }

        String[] areaNames = testAreasStr.split(",");
        Set<String> newAreaNames = new HashSet<>();
        for (String name : areaNames) {
            String trimmed = name.trim();
            if (!trimmed.isEmpty()) {
                newAreaNames.add(trimmed);
            }
        }

        // Remove areas not in new list
        testAreas.removeIf(ta -> !newAreaNames.contains(ta.getName()));

        // Add new areas
        Set<String> existingNames = testAreas.stream()
            .map(TestArea::getName)
            .collect(Collectors.toSet());

        for (String areaName : newAreaNames) {
            if (!existingNames.contains(areaName)) {
                TestArea newArea = new TestArea(areaName, this);
                testAreas.add(newArea);
            }
        }
    }

    public void purgeDeletedEntities() {
        cases.removeIf(Case::isDeleted);
        executions.removeIf(Execution::isDeleted);
        requirements.removeIf(Requirement::isDeleted);
        testSets.removeIf(TestSet::isDeleted);
        testObjects.removeIf(TestObject::isDeleted);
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

    public boolean isLibrary() { return library; }
    public void setLibrary(boolean library) { this.library = library; }

    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public Set<ProjectAssignment> getAssignments() { return assignments; }
    public void setAssignments(Set<ProjectAssignment> assignments) { this.assignments = assignments; }

    public Set<Case> getCases() { return cases; }
    public void setCases(Set<Case> cases) { this.cases = cases; }

    public Set<Requirement> getRequirements() { return requirements; }
    public void setRequirements(Set<Requirement> requirements) { this.requirements = requirements; }

    public Set<TestSet> getTestSets() { return testSets; }
    public void setTestSets(Set<TestSet> testSets) { this.testSets = testSets; }

    public Set<Execution> getExecutions() { return executions; }
    public void setExecutions(Set<Execution> executions) { this.executions = executions; }

    public Set<TestObject> getTestObjects() { return testObjects; }
    public void setTestObjects(Set<TestObject> testObjects) { this.testObjects = testObjects; }

    public Set<TestArea> getTestAreas() { return testAreas; }
    public void setTestAreas(Set<TestArea> testAreas) { this.testAreas = testAreas; }

    public Set<Tag> getTags() { return tags; }
    public void setTags(Set<Tag> tags) { this.tags = tags; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Project)) return false;
        Project project = (Project) o;
        return Objects.equals(name, project.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

    @Override
    public String toString() {
        return "Project{id=" + id + ", name='" + name + "', deleted=" + deleted + "}";
    }
}