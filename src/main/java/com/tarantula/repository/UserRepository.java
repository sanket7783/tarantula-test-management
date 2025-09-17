package com.tarantula.repository;

import com.tarantula.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for User entities
 * Java 11 Compatible Version
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByLogin(String login);

    Optional<User> findByEmail(String email);

    List<User> findByDeletedFalse();

    List<User> findByAdminTrue();

    @Query("SELECT u FROM User u JOIN u.projectAssignments pa WHERE pa.project.id = :projectId AND u.deleted = false")
    List<User> findByProjectId(@Param("projectId") Long projectId);

    @Query("SELECT u FROM User u JOIN u.projectAssignments pa WHERE pa.project.id = :projectId AND pa.group IN ('MANAGER', 'ADMIN')")
    List<User> findManagersByProjectId(@Param("projectId") Long projectId);

    boolean existsByLogin(String login);

    boolean existsByEmail(String email);
}