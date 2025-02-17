package com.elice.ai_zy.user.repository;

import com.elice.ai_zy.user.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface UserRoleRepository extends JpaRepository<UserRole, String> {
    List<UserRole> findByAuth0Id(String auth0Id);
}
