package com.tarantula.service;

import com.tarantula.model.*;
import com.tarantula.repository.CaseRepository;
import com.tarantula.repository.ProjectRepository;
import com.tarantula.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Service class for Case management
 * Java 11 Compatible Version
 */
@Service
@Transactional
public class CaseService {

    @Autowired
    private CaseRepository caseRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private UserRepository userRepository;

    public List<Case> findActiveCasesByProject(Long projectId) {
        return caseRepository.findByProjectIdAndDeletedFalseAndArchivedFalse(projectId);
    }

    public List<Case> findCasesByTestArea(TestArea testArea) {
        return caseRepository.findByTestAreaAndActive(testArea);
    }

    public Optional<Case> findById(Long id) {
        return caseRepository.findById(id);
    }

    public List<Case> searchCases(Long projectId, String searchTerm) {
        return caseRepository.findByTitleContainingAndProjectId(searchTerm, projectId);
    }

    public List<Case> findCasesByTag(String tagName, Long projectId) {
        return caseRepository.findByTagNameAndProjectId(tagName, projectId);
    }

    public Case createCase(String title, String objective, String testData, 
                          String preconditions, Integer timeEstimate, 
                          Long projectId, String userLogin) {

        Project project = projectRepository.findById(projectId)
            .orElseThrow(() -> new IllegalArgumentException("Project not found"));

        User creator = userRepository.findByLogin(userLogin)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Case testCase = new Case(title, LocalDate.now(), project);
        testCase.setObjective(objective);
        testCase.setTestData(testData);
        testCase.setPreconditionsAndAssumptions(preconditions);
        testCase.setTimeEstimate(timeEstimate);
        testCase.setCreator(creator);
        testCase.setUpdater(creator);

        if (testCase.getSteps().isEmpty()) {
            Step defaultStep = new Step("-", "-", testCase);
            testCase.addStep(defaultStep);
        }

        return caseRepository.save(testCase);
    }

    public Case updateCase(Long caseId, String title, String objective, 
                          String testData, String preconditions, Integer timeEstimate,
                          String tagList, String userLogin) {

        Case testCase = caseRepository.findById(caseId)
            .orElseThrow(() -> new IllegalArgumentException("Case not found"));

        User updater = userRepository.findByLogin(userLogin)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));

        testCase.setTitle(title);
        testCase.setObjective(objective);
        testCase.setTestData(testData);
        testCase.setPreconditionsAndAssumptions(preconditions);
        testCase.setTimeEstimate(timeEstimate);
        testCase.setUpdater(updater);

        if (tagList != null) {
            testCase.setTagsFromString(tagList);
        }

        return caseRepository.save(testCase);
    }

    public void deleteCase(Long caseId, User user) {
        Case testCase = caseRepository.findById(caseId)
            .orElseThrow(() -> new IllegalArgumentException("Case not found"));

        Long projectId = testCase.getProject().getId();
        if (!user.isAdmin() && !user.isAllowedInProject(projectId, "MANAGER", "TESTER")) {
            throw new SecurityException("Insufficient permissions to delete case");
        }

        testCase.toggleDeleted();
        caseRepository.save(testCase);
    }

    public Case copyCase(Long caseId, Long targetProjectId, String userLogin) {
        Case originalCase = caseRepository.findById(caseId)
            .orElseThrow(() -> new IllegalArgumentException("Case not found"));

        Project targetProject = projectRepository.findById(targetProjectId)
            .orElseThrow(() -> new IllegalArgumentException("Target project not found"));

        User user = userRepository.findByLogin(userLogin)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Case copiedCase = originalCase.copyTo(targetProject, user, null);
        return caseRepository.save(copiedCase);
    }

    public void addStepToCase(Long caseId, String action, String result) {
        Case testCase = caseRepository.findById(caseId)
            .orElseThrow(() -> new IllegalArgumentException("Case not found"));

        Step step = new Step(action, result, testCase);
        testCase.addStep(step);
        caseRepository.save(testCase);
    }

    public void removeStepFromCase(Long caseId, Long stepId) {
        Case testCase = caseRepository.findById(caseId)
            .orElseThrow(() -> new IllegalArgumentException("Case not found"));

        Optional<Step> stepToRemove = testCase.getSteps().stream()
            .filter(s -> s.getId().equals(stepId))
            .findFirst();

        if (stepToRemove.isPresent()) {
            testCase.removeStep(stepToRemove.get());
            caseRepository.save(testCase);
        } else {
            throw new IllegalArgumentException("Step not found");
        }
    }

    public long getCaseCountByProject(Long projectId) {
        return caseRepository.countActiveCasesByProjectId(projectId);
    }

    public List<Case> findCasesByCreator(Long userId) {
        return caseRepository.findByCreatorId(userId);
    }
}