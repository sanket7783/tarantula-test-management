package com.tarantula.model;

import javax.persistence.*;
import javax.validation.constraints.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.*;

/**
 * User entity representing system users with project assignments
 * Based on Rails User model from original Tarantula
 * Java 11 Compatible Version
 */
@Entity
@Table(name = "users")
@EntityListeners(AuditingEntityListener.class)
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(min = 3, max = 50)
    @Column(unique = true)
    private String login;

    @NotBlank
    @Email
    private String email;

    @NotBlank
    @Size(min = 60) // For bcrypt encoded passwords
    private String password;

    @NotBlank
    @Size(max = 100)
    private String realname;

    private boolean admin = false;
    private boolean deleted = false;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<ProjectAssignment> projectAssignments = new HashSet<>();

    @OneToMany(mappedBy = "creator", fetch = FetchType.LAZY)
    private Set<Case> createdCases = new HashSet<>();

    @OneToMany(mappedBy = "updater", fetch = FetchType.LAZY)
    private Set<Case> updatedCases = new HashSet<>();

    // Constructors
    public User() {}

    public User(String login, String email, String password, String realname) {
        this.login = login;
        this.email = email;
        this.password = password;
        this.realname = realname;
    }

    // UserDetails implementation
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<GrantedAuthority> authorities = new ArrayList<>();
        if (admin) {
            authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
        }
        authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
        return authorities;
    }

    @Override
    public String getUsername() {
        return login;
    }

    @Override
    public boolean isAccountNonExpired() {
        return !deleted;
    }

    @Override
    public boolean isAccountNonLocked() {
        return !deleted;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return !deleted;
    }

    // Business methods
    public boolean isAllowedInProject(Long projectId, String... roles) {
        return projectAssignments.stream()
            .anyMatch(pa -> pa.getProject().getId().equals(projectId) && 
                           Arrays.asList(roles).contains(pa.getGroup().name()));
    }

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRealname() { return realname; }
    public void setRealname(String realname) { this.realname = realname; }

    public boolean isAdmin() { return admin; }
    public void setAdmin(boolean admin) { this.admin = admin; }

    public boolean isDeleted() { return deleted; }
    public void setDeleted(boolean deleted) { this.deleted = deleted; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public Set<ProjectAssignment> getProjectAssignments() { return projectAssignments; }
    public void setProjectAssignments(Set<ProjectAssignment> projectAssignments) { 
        this.projectAssignments = projectAssignments; 
    }

    public Set<Case> getCreatedCases() { return createdCases; }
    public void setCreatedCases(Set<Case> createdCases) { this.createdCases = createdCases; }

    public Set<Case> getUpdatedCases() { return updatedCases; }
    public void setUpdatedCases(Set<Case> updatedCases) { this.updatedCases = updatedCases; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User)) return false;
        User user = (User) o;
        return Objects.equals(login, user.login);
    }

    @Override
    public int hashCode() {
        return Objects.hash(login);
    }

    @Override
    public String toString() {
        return "User{id=" + id + ", login='" + login + "', realname='" + realname + "'}";
    }
}