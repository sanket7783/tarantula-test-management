package com.tarantula.model;

import javax.persistence.*;
import javax.validation.constraints.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Case entity representing a test case
 * Based on Rails Case model from original Tarantula
 * Java 11 Compatible Version
 */
@Entity
@Table(name = "cases")
@EntityListeners(AuditingEntityListener.class)
public class Case {

    public enum Priority {
        HIGH(1), NORMAL(0), LOW(-1);
        private final int value;
        Priority(int value) { this.value = value; }
        public int getValue() { return value; }
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 255)
    private String title;

    @NotNull
    private LocalDate date;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id")
    private Project project;

    @Enumerated(EnumType.ORDINAL)
    private Priority priority = Priority.NORMAL;

    private boolean deleted = false;
    private boolean archived = false;

    @Column(columnDefinition = "TEXT")
    private String objective;

    @Column(columnDefinition = "TEXT")
    private String testData;

    @Column(columnDefinition = "TEXT")
    private String preconditionsAndAssumptions;

    private Integer timeEstimate; // in minutes

    @Column(unique = true)
    private String externalId;

    private Long originalId; // For copied test cases

    @Version
    private Long version = 0L;

    @Column(columnDefinition = "TEXT")
    private String changeComment;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    // Relationships
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User creator;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by")
    private User updater;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "cases_test_areas",
        joinColumns = @JoinColumn(name = "case_id"),
        inverseJoinColumns = @JoinColumn(name = "test_area_id"))
    private Set<TestArea> testAreas = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "cases_test_sets",
        joinColumns = @JoinColumn(name = "case_id"),
        inverseJoinColumns = @JoinColumn(name = "test_set_id"))
    private Set<TestSet> testSets = new HashSet<>();

    @OneToMany(mappedBy = "testCase", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position ASC")
    private List<Step> steps = new ArrayList<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "cases_requirements",
        joinColumns = @JoinColumn(name = "case_id"),
        inverseJoinColumns = @JoinColumn(name = "requirement_id"))
    private Set<Requirement> requirements = new HashSet<>();

    @OneToMany(mappedBy = "testCase", cascade = CascadeType.ALL)
    private Set<CaseExecution> caseExecutions = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "case_tags",
        joinColumns = @JoinColumn(name = "case_id"),
        inverseJoinColumns = @JoinColumn(name = "tag_id"))
    private Set<Tag> tags = new HashSet<>();

    // Constructors
    public Case() {}

    public Case(String title, LocalDate date, Project project) {
        this.title = title;
        this.date = date;
        this.project = project;
    }

    // Business methods
    public String getPriorityName() {
        return priority.name().toLowerCase();
    }

    public boolean isActive() {
        return !deleted && !archived;
    }

    public void addStep(Step step) {
        steps.add(step);
        step.setTestCase(this);
        step.setPosition(steps.size());
    }

    public void removeStep(Step step) {
        steps.remove(step);
        step.setTestCase(null);
        // Reorder remaining steps
        for (int i = 0; i < steps.size(); i++) {
            steps.get(i).setPosition(i + 1);
        }
    }

    public long getStepCount() {
        return steps.size();
    }

    public void toggleDeleted() {
        this.deleted = !this.deleted;
        this.archived = false;
    }

    public String getLinkedToString() {
        StringBuilder sb = new StringBuilder();
        for (Requirement req : requirements) {
            if (sb.length() > 0) sb.append(", ");
            sb.append("Requirement \"").append(req.getName()).append("\"");
        }
        for (TestSet ts : testSets) {
            if (sb.length() > 0) sb.append(", ");
            sb.append("Test Set \"").append(ts.getName()).append("\"");
        }
        return sb.toString();
    }

    public String getTagsAsString() {
        return tags.stream()
            .map(Tag::getName)
            .sorted()
            .collect(Collectors.joining(", "));
    }

    public void setTagsFromString(String tagString) {
        if (tagString == null || tagString.trim().isEmpty()) {
            tags.clear();
            return;
        }

        String[] tagNames = tagString.split(",");
        tags.clear();

        for (String tagName : tagNames) {
            String trimmed = tagName.trim();
            if (!trimmed.isEmpty()) {
                Tag tag = new Tag(trimmed, project);
                tags.add(tag);
            }
        }
    }

    public Case copyTo(Project targetProject, User user, Set<TestArea> targetTestAreas) {
        Case copy = new Case();
        copy.setTitle(this.title + (this.project.equals(targetProject) ? " (Copy)" : ""));
        copy.setDate(LocalDate.now());
        copy.setProject(targetProject);
        copy.setObjective(this.objective);
        copy.setTestData(this.testData);
        copy.setPreconditionsAndAssumptions(this.preconditionsAndAssumptions);
        copy.setTimeEstimate(this.timeEstimate);
        copy.setPriority(this.priority);
        copy.setCreator(user);
        copy.setUpdater(user);
        copy.setOriginalId(this.id);
        copy.setChangeComment("Copied from project " + this.project.getName() + " case " + this.title);

        // Copy test areas if provided
        if (targetTestAreas != null && !targetTestAreas.isEmpty()) {
            copy.setTestAreas(new HashSet<>(targetTestAreas));
        }

        // Copy steps
        for (Step step : this.steps) {
            Step stepCopy = new Step(step.getAction(), step.getResult(), copy);
            copy.addStep(stepCopy);
        }

        return copy;
    }

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public Project getProject() { return project; }
    public void setProject(Project project) { this.project = project; }

    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }

    public boolean isDeleted() { return deleted; }
    public void setDeleted(boolean deleted) { this.deleted = deleted; }

    public boolean isArchived() { return archived; }
    public void setArchived(boolean archived) { this.archived = archived; }

    public String getObjective() { return objective; }
    public void setObjective(String objective) { this.objective = objective; }

    public String getTestData() { return testData; }
    public void setTestData(String testData) { this.testData = testData; }

    public String getPreconditionsAndAssumptions() { return preconditionsAndAssumptions; }
    public void setPreconditionsAndAssumptions(String preconditionsAndAssumptions) { 
        this.preconditionsAndAssumptions = preconditionsAndAssumptions; 
    }

    public Integer getTimeEstimate() { return timeEstimate; }
    public void setTimeEstimate(Integer timeEstimate) { this.timeEstimate = timeEstimate; }

    public String getExternalId() { return externalId; }
    public void setExternalId(String externalId) { this.externalId = externalId; }

    public Long getOriginalId() { return originalId; }
    public void setOriginalId(Long originalId) { this.originalId = originalId; }

    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }

    public String getChangeComment() { return changeComment; }
    public void setChangeComment(String changeComment) { this.changeComment = changeComment; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public User getCreator() { return creator; }
    public void setCreator(User creator) { this.creator = creator; }

    public User getUpdater() { return updater; }
    public void setUpdater(User updater) { this.updater = updater; }

    public Set<TestArea> getTestAreas() { return testAreas; }
    public void setTestAreas(Set<TestArea> testAreas) { this.testAreas = testAreas; }

    public Set<TestSet> getTestSets() { return testSets; }
    public void setTestSets(Set<TestSet> testSets) { this.testSets = testSets; }

    public List<Step> getSteps() { return steps; }
    public void setSteps(List<Step> steps) { this.steps = steps; }

    public Set<Requirement> getRequirements() { return requirements; }
    public void setRequirements(Set<Requirement> requirements) { this.requirements = requirements; }

    public Set<CaseExecution> getCaseExecutions() { return caseExecutions; }
    public void setCaseExecutions(Set<CaseExecution> caseExecutions) { this.caseExecutions = caseExecutions; }

    public Set<Tag> getTags() { return tags; }
    public void setTags(Set<Tag> tags) { this.tags = tags; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Case)) return false;
        Case aCase = (Case) o;
        return Objects.equals(id, aCase.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Case{id=" + id + ", title='" + title + "', project=" + 
               (project != null ? project.getName() : "null") + "}";
    }
}