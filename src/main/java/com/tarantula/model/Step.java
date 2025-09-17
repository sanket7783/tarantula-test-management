package com.tarantula.model;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import java.util.Objects;

/**
 * Step entity representing individual test steps within a test case
 * Based on Rails Step model from original Tarantula
 * Java 11 Compatible Version
 */
@Entity
@Table(name = "steps")
public class Step {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(columnDefinition = "TEXT")
    private String action;

    @NotBlank
    @Column(columnDefinition = "TEXT") 
    private String result;

    @NotNull
    private Integer position;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "case_id")
    private Case testCase;

    // Constructors
    public Step() {}

    public Step(String action, String result, Case testCase) {
        this.action = action;
        this.result = result;
        this.testCase = testCase;
    }

    // Business methods
    public void updateIfNeeded(String newAction, String newResult) {
        if (!Objects.equals(this.action, newAction) || !Objects.equals(this.result, newResult)) {
            this.action = newAction;
            this.result = newResult;
        }
    }

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }

    public Integer getPosition() { return position; }
    public void setPosition(Integer position) { this.position = position; }

    public Case getTestCase() { return testCase; }
    public void setTestCase(Case testCase) { this.testCase = testCase; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Step)) return false;
        Step step = (Step) o;
        return Objects.equals(id, step.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Step{id=" + id + ", position=" + position + ", action='" + 
               (action != null ? action.substring(0, Math.min(action.length(), 50)) : "null") + "...'}";
    }
}