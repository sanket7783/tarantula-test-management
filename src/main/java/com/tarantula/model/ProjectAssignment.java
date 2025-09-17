package com.tarantula.model;

import javax.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * ProjectAssignment entity representing user assignments to projects
 * Based on Rails ProjectAssignment model from original Tarantula
 * Java 11 Compatible Version
 */
@Entity
@Table(name = "project_assignments")
@EntityListeners(AuditingEntityListener.class)
public class ProjectAssignment {

    public enum Role {
        ADMIN, MANAGER, TESTER, VIEWER
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @Enumerated(EnumType.STRING)
    @Column(name = "assignment_group")
    private Role group = Role.TESTER;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_area_id")
    private TestArea testArea;

    private boolean testAreaForced = false;

    @CreatedDate
    private LocalDateTime createdAt;

    // Constructors
    public ProjectAssignment() {}

    public ProjectAssignment(User user, Project project, Role group) {
        this.user = user;
        this.project = project;
        this.group = group;
    }

    // Business methods
    public boolean hasRole(Role role) {
        return this.group == role;
    }

    public boolean isManagerOrAdmin() {
        return group == Role.MANAGER || group == Role.ADMIN;
    }

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Project getProject() { return project; }
    public void setProject(Project project) { this.project = project; }

    public Role getGroup() { return group; }
    public void setGroup(Role group) { this.group = group; }

    public TestArea getTestArea() { return testArea; }
    public void setTestArea(TestArea testArea) { this.testArea = testArea; }

    public boolean isTestAreaForced() { return testAreaForced; }
    public void setTestAreaForced(boolean testAreaForced) { this.testAreaForced = testAreaForced; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ProjectAssignment)) return false;
        ProjectAssignment that = (ProjectAssignment) o;
        return Objects.equals(user, that.user) && Objects.equals(project, that.project);
    }

    @Override
    public int hashCode() {
        return Objects.hash(user, project);
    }
}