package com.bank.userservice.repository;

import com.bank.userservice.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    
    @Query("SELECT u FROM User u JOIN u.userGroups g WHERE g.id = :groupId")
    List<User> findByUserGroupId(@Param("groupId") Long groupId);
    
    @Query("SELECT u FROM User u WHERE u.isChecker = true AND u.isActive = true")
    List<User> findAllActiveCheckers();
    
    @Query("SELECT u FROM User u WHERE u.isMaker = true AND u.isActive = true")
    List<User> findAllActiveMakers();
} 