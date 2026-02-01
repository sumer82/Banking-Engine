package com.bank.userservice.repository;

import com.bank.userservice.entity.UserGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserGroupRepository extends JpaRepository<UserGroup, Long> {
    Optional<UserGroup> findByName(String name);
    boolean existsByName(String name);
    
    @Query("SELECT g FROM UserGroup g WHERE g.approvalLevel = :level")
    List<UserGroup> findByApprovalLevel(@Param("level") Integer level);
    
    @Query("SELECT g FROM UserGroup g JOIN g.users u WHERE u.id = :userId")
    List<UserGroup> findByUserId(@Param("userId") Long userId);
} 