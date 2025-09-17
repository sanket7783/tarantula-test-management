package com.tarantula.model;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Tag entity for organizing and categorizing test cases
 * Java 11 Compatible Version
 */
@Entity
@Table(name = "tags")
public class Tag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String name;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id")
    private Project project;

    @ManyToMany(mappedBy = "tags", fetch = FetchType.LAZY)
    private Set<Case> cases = new HashSet<>();

    public Tag() {}

    public Tag(String name, Project project) {
        this.name = name;
        this.project = project;
    }

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Project getProject() { return project; }
    public void setProject(Project project) { this.project = project; }

    public Set<Case> getCases() { return cases; }
    public void setCases(Set<Case> cases) { this.cases = cases; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Tag)) return false;
        Tag tag = (Tag) o;
        return Objects.equals(name, tag.name) && Objects.equals(project, tag.project);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, project);
    }

    @Override
    public String toString() {
        return "Tag{id=" + id + ", name='" + name + "'}";
    }
}