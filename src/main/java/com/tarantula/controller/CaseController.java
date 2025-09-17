package com.tarantula.controller;

import com.tarantula.model.Case;
import com.tarantula.service.CaseService;
import com.tarantula.service.ProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Controller for Case management
 * Java 11 Compatible Version
 */
@Controller
@RequestMapping("/cases")
public class CaseController {

    @Autowired
    private CaseService caseService;

    @Autowired
    private ProjectService projectService;

    @GetMapping
    public String listCases(@RequestParam(required = false) Long projectId,
                           @RequestParam(required = false) String search,
                           Model model, Authentication authentication) {

        List<Case> cases;
        if (projectId != null) {
            if (search != null && !search.trim().isEmpty()) {
                cases = caseService.searchCases(projectId, search);
            } else {
                cases = caseService.findActiveCasesByProject(projectId);
            }
            model.addAttribute("project", projectService.findById(projectId).orElse(null));
        } else {
            cases = Collections.emptyList();
        }

        model.addAttribute("cases", cases);
        model.addAttribute("projects", projectService.findAllActiveProjects());
        model.addAttribute("selectedProjectId", projectId);
        model.addAttribute("searchTerm", search);
        model.addAttribute("username", authentication.getName());

        return "cases";
    }

    @GetMapping("/{id}")
    public String viewCase(@PathVariable Long id, Model model, Authentication authentication) {
        Optional<Case> caseOpt = caseService.findById(id);
        if (!caseOpt.isPresent()) {
            return "redirect:/cases";
        }

        Case testCase = caseOpt.get();
        model.addAttribute("case", testCase);
        model.addAttribute("project", testCase.getProject());
        model.addAttribute("username", authentication.getName());

        return "case-detail";
    }

    @GetMapping("/new")
    public String newCaseForm(@RequestParam(required = false) Long projectId, 
                             Model model, Authentication authentication) {
        model.addAttribute("case", new Case());
        model.addAttribute("projects", projectService.findAllActiveProjects());
        model.addAttribute("selectedProjectId", projectId);
        model.addAttribute("username", authentication.getName());
        return "case-form";
    }

    @PostMapping("/create")
    public String createCase(@RequestParam String title,
                            @RequestParam(required = false) String objective,
                            @RequestParam(required = false) String testData,
                            @RequestParam(required = false) String preconditions,
                            @RequestParam(required = false) Integer timeEstimate,
                            @RequestParam Long projectId,
                            Authentication authentication) {
        try {
            Case newCase = caseService.createCase(title, objective, testData, preconditions, 
                                                timeEstimate, projectId, authentication.getName());
            return "redirect:/cases/" + newCase.getId();
        } catch (Exception e) {
            return "redirect:/cases/new?projectId=" + projectId + "&error=" + e.getMessage();
        }
    }

    @GetMapping("/{id}/edit")
    public String editCaseForm(@PathVariable Long id, Model model, Authentication authentication) {
        Optional<Case> caseOpt = caseService.findById(id);
        if (!caseOpt.isPresent()) {
            return "redirect:/cases";
        }

        Case testCase = caseOpt.get();
        model.addAttribute("case", testCase);
        model.addAttribute("project", testCase.getProject());
        model.addAttribute("username", authentication.getName());

        return "case-form";
    }

    @PostMapping("/{id}/update")
    public String updateCase(@PathVariable Long id,
                            @RequestParam String title,
                            @RequestParam(required = false) String objective,
                            @RequestParam(required = false) String testData,
                            @RequestParam(required = false) String preconditions,
                            @RequestParam(required = false) Integer timeEstimate,
                            @RequestParam(required = false) String tagList,
                            Authentication authentication) {
        try {
            caseService.updateCase(id, title, objective, testData, preconditions, 
                                 timeEstimate, tagList, authentication.getName());
            return "redirect:/cases/" + id;
        } catch (Exception e) {
            return "redirect:/cases/" + id + "/edit?error=" + e.getMessage();
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteCase(@PathVariable Long id, Authentication authentication) {
        try {
            Optional<Case> caseOpt = caseService.findById(id);
            if (!caseOpt.isPresent()) {
                return "redirect:/cases";
            }

            Long projectId = caseOpt.get().getProject().getId();
            return "redirect:/cases?projectId=" + projectId;
        } catch (Exception e) {
            return "redirect:/cases/" + id + "?error=" + e.getMessage();
        }
    }

    @GetMapping("/api")
    @ResponseBody
    public ResponseEntity<List<Case>> getCasesApi(@RequestParam Long projectId) {
        List<Case> cases = caseService.findActiveCasesByProject(projectId);
        return ResponseEntity.ok(cases);
    }

    @GetMapping("/{id}/api")
    @ResponseBody
    public ResponseEntity<Case> getCaseApi(@PathVariable Long id) {
        Optional<Case> caseOpt = caseService.findById(id);
        if (!caseOpt.isPresent()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(caseOpt.get());
    }
}