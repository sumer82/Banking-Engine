package com.bank.userservice.service;

import com.bank.userservice.dto.UserDto;
import com.bank.userservice.dto.UserEvent;
import com.bank.userservice.entity.User;
import com.bank.userservice.entity.UserGroup;
import com.bank.userservice.kafka.UserProducer;
import com.bank.userservice.repository.UserRepository;
import com.bank.userservice.repository.UserGroupRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final UserGroupRepository groupRepository;
    private final UserProducer userProducer;

    public UserService(UserRepository userRepository, UserGroupRepository groupRepository, UserProducer userProducer) {
        this.userRepository = userRepository;
        this.groupRepository = groupRepository;
        this.userProducer = userProducer;
    }

    @Transactional
    public User createUser(UserDto dto) {
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        User user = new User();
        updateUserFromDto(user, dto);
        
        if (dto.getUserGroupIds() != null && !dto.getUserGroupIds().isEmpty()) {
            Set<UserGroup> groups = dto.getUserGroupIds().stream()
                .map(groupId -> groupRepository.findById(groupId)
                    .orElseThrow(() -> new RuntimeException("User Group not found: " + groupId)))
                .collect(Collectors.toSet());
            user.setUserGroups(groups);
        }
        // 2. Prepare Event
        UserEvent event = new UserEvent(user.getId(), user.getEmail(), user.getUsername(), "CREATED");

        // 3. Publish to Kafka
        userProducer.publishUserCreated(event);

        return userRepository.save(user);
    }

    @Transactional
    public User updateUser(Long id, UserDto dto) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("User not found"));

        if (!user.getUsername().equals(dto.getUsername()) && 
            userRepository.existsByUsername(dto.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        if (!user.getEmail().equals(dto.getEmail()) && 
            userRepository.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        updateUserFromDto(user, dto);
        
        if (dto.getUserGroupIds() != null) {
            Set<UserGroup> newGroups = dto.getUserGroupIds().stream()
                .map(groupId -> groupRepository.findById(groupId)
                    .orElseThrow(() -> new RuntimeException("User Group not found: " + groupId)))
                .collect(Collectors.toSet());
            user.setUserGroups(newGroups);
        }

        return userRepository.save(user);
    }

    private void updateUserFromDto(User user, UserDto dto) {
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        if (dto.getPassword() != null && !dto.getPassword().isEmpty()) {
            // In a real application, you would hash the password here
            user.setPassword(dto.getPassword());
        }
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setMobileNumber(dto.getMobileNumber());
        user.setActive(dto.isActive());
        user.setMaker(dto.isMaker());
        user.setChecker(dto.isChecker());
    }

    @Transactional(readOnly = true)
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<User> findAllActiveCheckers() {
        return userRepository.findAllActiveCheckers();
    }

    @Transactional(readOnly = true)
    public List<User> findAllActiveMakers() {
        return userRepository.findAllActiveMakers();
    }

    @Transactional(readOnly = true)
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @Transactional
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    @Transactional
    public void addUserToGroup(Long userId, Long groupId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        UserGroup group = groupRepository.findById(groupId)
            .orElseThrow(() -> new RuntimeException("User Group not found"));
        
        user.addUserGroup(group);
        userRepository.save(user);
    }

    @Transactional
    public void removeUserFromGroup(Long userId, Long groupId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        UserGroup group = groupRepository.findById(groupId)
            .orElseThrow(() -> new RuntimeException("User Group not found"));
        
        user.removeUserGroup(group);
        userRepository.save(user);
    }
} 