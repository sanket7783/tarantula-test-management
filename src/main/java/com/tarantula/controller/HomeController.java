package com.tarantula.controller;

import com.tarantula.service.ProjectService;
import com.tarantula.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Home controller for main application pages
 * Java 11 Compatible Version
 */
@Controller
public class HomeController {

    @Autowired
    private ProjectService projectService;

    @Autowired
    private UserService userService;

    @GetMapping("/")
    public String index(Model model, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        String username = authentication.getName();
        model.addAttribute("username", username);
        model.addAttribute("projects", projectService.findProjectsByUser(username));
        model.addAttribute("totalProjects", projectService.getProjectCount());

        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication authentication) {
        if (authentication == null) {
            return "redirect:/login";
        }

        String username = authentication.getName();
        model.addAttribute("username", username);
        model.addAttribute("projects", projectService.findProjectsByUser(username));
        model.addAttribute("recentProjects", projectService.findAllActiveProjects());

        return "dashboard";
    }
}