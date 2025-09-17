package com.tarantula.repository;

import com.tarantula.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Project entities
 * Java 11 Compatible Version
 */
@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    Optional<Project> findByName(String name);

    List<Project> findByDeletedFalse();

    List<Project> findByLibraryTrue();

    @Query("SELECT p FROM Project p JOIN p.assignments pa WHERE pa.user.id = :userId AND p.deleted = false")
    List<Project> findByUserId(@Param("userId") Long userId);

    @Query("SELECT p FROM Project p JOIN p.assignments pa WHERE pa.user.login = :login AND p.deleted = false")
    List<Project> findByUserLogin(@Param("login") String login);

    boolean existsByName(String name);

    @Query("SELECT COUNT(p) FROM Project p WHERE p.deleted = false")
    long countActiveProjects();
}