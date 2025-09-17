package com.tarantula.repository;

import com.tarantula.model.Case;
import com.tarantula.model.Project;
import com.tarantula.model.TestArea;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for Case entities
 * Java 11 Compatible Version
 */
@Repository
public interface CaseRepository extends JpaRepository<Case, Long> {

    List<Case> findByProjectAndDeletedFalseAndArchivedFalse(Project project);

    List<Case> findByProjectIdAndDeletedFalseAndArchivedFalse(Long projectId);

    @Query("SELECT c FROM Case c JOIN c.testAreas ta WHERE ta = :testArea AND c.deleted = false AND c.archived = false")
    List<Case> findByTestAreaAndActive(@Param("testArea") TestArea testArea);

    @Query("SELECT c FROM Case c JOIN c.tags t WHERE t.name = :tagName AND c.project.id = :projectId AND c.deleted = false")
    List<Case> findByTagNameAndProjectId(@Param("tagName") String tagName, @Param("projectId") Long projectId);

    @Query("SELECT c FROM Case c WHERE c.title LIKE %:search% AND c.project.id = :projectId AND c.deleted = false")
    List<Case> findByTitleContainingAndProjectId(@Param("search") String search, @Param("projectId") Long projectId);

    List<Case> findByExternalId(String externalId);

    @Query("SELECT COUNT(c) FROM Case c WHERE c.project.id = :projectId AND c.deleted = false AND c.archived = false")
    long countActiveCasesByProjectId(@Param("projectId") Long projectId);

    @Query("SELECT c FROM Case c WHERE c.creator.id = :userId AND c.deleted = false")
    List<Case> findByCreatorId(@Param("userId") Long userId);
}