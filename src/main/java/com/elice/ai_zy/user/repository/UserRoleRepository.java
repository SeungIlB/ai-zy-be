package com.elice.ai_zy.user.repository;

import com.elice.ai_zy.user.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRoleRepository extends JpaRepository<UserRole, String> {
    List<UserRole> findByAuth0Id(@Param("auth0Id") String auth0Id);

    @Query("SELECT u FROM UserRole u WHERE u.project.id = :projectId")
    List<UserRole> findUserRoleByProjectId(@Param("projectId") String projectId);

    @Modifying
    @Query("DELETE FROM UserRole u WHERE u.auth0Id = :auth0Id AND u.project.id = :projectId")
    int deleteByAuth0IdAndProjectId(@Param("auth0Id") String auth0Id, @Param("projectId") String projectId);

    @Query("SELECT u FROM UserRole u WHERE u.auth0Id = :auth0Id AND u.project.id = :projectId")
    Optional<UserRole> findByAuth0IdAndProjectId(@Param("auth0Id") String auth0Id, @Param("projectId") String projectId);
}