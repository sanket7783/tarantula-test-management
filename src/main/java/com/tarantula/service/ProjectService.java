package com.tarantula.service;

import com.tarantula.model.*;
import com.tarantula.repository.ProjectRepository;
import com.tarantula.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service class for Project management
 * Java 11 Compatible Version
 */
@Service
@Transactional
public class ProjectService {

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private UserRepository userRepository;

    public List<Project> findAllActiveProjects() {
        return projectRepository.findByDeletedFalse();
    }

    public List<Project> findProjectsByUser(String userLogin) {
        return projectRepository.findByUserLogin(userLogin);
    }

    public Optional<Project> findById(Long id) {
        return projectRepository.findById(id);
    }

    public Optional<Project> findByName(String name) {
        return projectRepository.findByName(name);
    }

    public Project createProject(String name, String description, String testAreas, List<String> userLogins) {
        if (projectRepository.existsByName(name)) {
            throw new IllegalArgumentException("Project with name '" + name + "' already exists");
        }

        Project project = new Project(name, description);
        project = projectRepository.save(project);

        if (testAreas != null && !testAreas.trim().isEmpty()) {
            project.setTestAreas(testAreas);
        }

        if (userLogins != null && !userLogins.isEmpty()) {
            assignUsersToProject(project, userLogins);
        }

        return projectRepository.save(project);
    }

    public Project updateProject(Long projectId, String name, String description, String testAreas, 
                               List<String> userLogins, User updater) {
        Project project = projectRepository.findById(projectId)
            .orElseThrow(() -> new IllegalArgumentException("Project not found"));

        if (!updater.isAdmin() && !updater.isAllowedInProject(projectId, "MANAGER", "ADMIN")) {
            throw new SecurityException("Insufficient permissions to update project");
        }

        project.setName(name);
        project.setDescription(description);

        if (testAreas != null) {
            project.setTestAreas(testAreas);
        }

        if (userLogins != null) {
            project.getAssignments().clear();
            assignUsersToProject(project, userLogins);
        }

        return projectRepository.save(project);
    }

    public void deleteProject(Long projectId, User user) {
        Project project = projectRepository.findById(projectId)
            .orElseThrow(() -> new IllegalArgumentException("Project not found"));

        if (!user.isAdmin() && !user.isAllowedInProject(projectId, "ADMIN")) {
            throw new SecurityException("Only admins can delete projects");
        }

        project.setDeleted(true);
        projectRepository.save(project);
    }

    public void purgeDeletedEntities(Long projectId, User user) {
        Project project = projectRepository.findById(projectId)
            .orElseThrow(() -> new IllegalArgumentException("Project not found"));

        if (!user.isAdmin() && !user.isAllowedInProject(projectId, "ADMIN")) {
            throw new SecurityException("Insufficient permissions");
        }

        project.purgeDeletedEntities();
        projectRepository.save(project);
    }

    private void assignUsersToProject(Project project, List<String> userLogins) {
        for (String login : userLogins) {
            Optional<User> userOpt = userRepository.findByLogin(login);
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                ProjectAssignment assignment = new ProjectAssignment(user, project, ProjectAssignment.Role.TESTER);
                project.getAssignments().add(assignment);
                user.getProjectAssignments().add(assignment);
            }
        }
    }

    public long getProjectCount() {
        return projectRepository.countActiveProjects();
    }

    public List<Project> getLibraryProjects() {
        return projectRepository.findByLibraryTrue();
    }
}