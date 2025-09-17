package com.tarantula.controller;

import com.tarantula.model.Project;
import com.tarantula.model.User;
import com.tarantula.service.CaseService;
import com.tarantula.service.ProjectService;
import com.tarantula.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * Controller for Project management
 * Java 11 Compatible Version
 */
@Controller
@RequestMapping("/projects")
public class ProjectController {

    @Autowired
    private ProjectService projectService;

    @Autowired
    private CaseService caseService;

    @Autowired
    private UserService userService;

    @GetMapping
    public String listProjects(Model model, Authentication authentication) {
        String username = authentication.getName();
        model.addAttribute("projects", projectService.findProjectsByUser(username));
        model.addAttribute("allProjects", projectService.findAllActiveProjects());
        model.addAttribute("username", username);
        return "projects";
    }

    @GetMapping("/{id}")
    public String viewProject(@PathVariable Long id, Model model, Authentication authentication) {
        Optional<Project> projectOpt = projectService.findById(id);
        if (!projectOpt.isPresent()) {
            return "redirect:/projects";
        }

        Project project = projectOpt.get();
        model.addAttribute("project", project);
        model.addAttribute("cases", caseService.findActiveCasesByProject(id));
        model.addAttribute("caseCount", caseService.getCaseCountByProject(id));
        model.addAttribute("username", authentication.getName());

        return "project-detail";
    }

    @GetMapping("/new")
    public String newProjectForm(Model model, Authentication authentication) {
        model.addAttribute("project", new Project());
        model.addAttribute("users", userService.findAllActiveUsers());
        model.addAttribute("username", authentication.getName());
        return "project-form";
    }

    @PostMapping("/create")
    public String createProject(@RequestParam String name,
                               @RequestParam String description,
                               @RequestParam(required = false) String testAreas,
                               @RequestParam(required = false) List<String> userLogins,
                               Authentication authentication) {
        try {
            Project project = projectService.createProject(name, description, testAreas, userLogins);
            return "redirect:/projects/" + project.getId();
        } catch (Exception e) {
            return "redirect:/projects/new?error=" + e.getMessage();
        }
    }

    @GetMapping("/{id}/edit")
    public String editProjectForm(@PathVariable Long id, Model model, Authentication authentication) {
        Optional<Project> projectOpt = projectService.findById(id);
        if (!projectOpt.isPresent()) {
            return "redirect:/projects";
        }

        Project project = projectOpt.get();
        Optional<User> userOpt = userService.findByLogin(authentication.getName());

        if (!userOpt.isPresent() || (!userOpt.get().isAdmin() && 
            !userOpt.get().isAllowedInProject(id, "MANAGER", "ADMIN"))) {
            return "redirect:/projects/" + id + "?error=insufficient_permissions";
        }

        model.addAttribute("project", project);
        model.addAttribute("users", userService.findAllActiveUsers());
        model.addAttribute("username", authentication.getName());
        return "project-form";
    }

    @PostMapping("/{id}/update")
    public String updateProject(@PathVariable Long id,
                               @RequestParam String name,
                               @RequestParam String description,
                               @RequestParam(required = false) String testAreas,
                               @RequestParam(required = false) List<String> userLogins,
                               Authentication authentication) {
        try {
            Optional<User> userOpt = userService.findByLogin(authentication.getName());
            if (!userOpt.isPresent()) {
                return "redirect:/login";
            }

            projectService.updateProject(id, name, description, testAreas, userLogins, userOpt.get());
            return "redirect:/projects/" + id;
        } catch (Exception e) {
            return "redirect:/projects/" + id + "/edit?error=" + e.getMessage();
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteProject(@PathVariable Long id, Authentication authentication) {
        try {
            Optional<User> userOpt = userService.findByLogin(authentication.getName());
            if (!userOpt.isPresent()) {
                return "redirect:/login";
            }

            projectService.deleteProject(id, userOpt.get());
            return "redirect:/projects";
        } catch (Exception e) {
            return "redirect:/projects/" + id + "?error=" + e.getMessage();
        }
    }

    @GetMapping("/api")
    @ResponseBody
    public ResponseEntity<List<Project>> getProjectsApi(Authentication authentication) {
        String username = authentication.getName();
        List<Project> projects = projectService.findProjectsByUser(username);
        return ResponseEntity.ok(projects);
    }

    @GetMapping("/{id}/api")
    @ResponseBody
    public ResponseEntity<Project> getProjectApi(@PathVariable Long id) {
        Optional<Project> projectOpt = projectService.findById(id);
        if (!projectOpt.isPresent()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(projectOpt.get());
    }
}