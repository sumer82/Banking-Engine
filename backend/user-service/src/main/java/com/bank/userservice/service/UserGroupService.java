package com.bank.userservice.service;

import com.bank.userservice.dto.UserGroupDto;
import com.bank.userservice.entity.User;
import com.bank.userservice.entity.UserGroup;
import com.bank.userservice.repository.UserRepository;
import com.bank.userservice.repository.UserGroupRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UserGroupService {
    private final UserGroupRepository groupRepository;
    private final UserRepository userRepository;

    public UserGroupService(UserGroupRepository groupRepository, UserRepository userRepository) {
        this.groupRepository = groupRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public UserGroup createGroup(UserGroupDto dto) {
        if (groupRepository.existsByName(dto.getName())) {
            throw new RuntimeException("Group name already exists");
        }

        UserGroup group = new UserGroup();
        updateGroupFromDto(group, dto);

        if (dto.getUserIds() != null && !dto.getUserIds().isEmpty()) {
            Set<User> users = dto.getUserIds().stream()
                .map(userId -> userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found: " + userId)))
                .collect(Collectors.toSet());
            group.setUsers(users);
        }

        return groupRepository.save(group);
    }

    @Transactional
    public UserGroup updateGroup(Long id, UserGroupDto dto) {
        UserGroup group = groupRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Group not found"));

        if (!group.getName().equals(dto.getName()) && 
            groupRepository.existsByName(dto.getName())) {
            throw new RuntimeException("Group name already exists");
        }

        updateGroupFromDto(group, dto);

        if (dto.getUserIds() != null) {
            Set<User> users = dto.getUserIds().stream()
                .map(userId -> userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found: " + userId)))
                .collect(Collectors.toSet());
            group.setUsers(users);
        }

        return groupRepository.save(group);
    }

    private void updateGroupFromDto(UserGroup group, UserGroupDto dto) {
        group.setName(dto.getName());
        group.setDescription(dto.getDescription());
        group.setApprovalLevel(dto.getApprovalLevel());
    }

    @Transactional(readOnly = true)
    public Optional<UserGroup> findById(Long id) {
        return groupRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<UserGroup> findAll() {
        return groupRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<UserGroup> findByApprovalLevel(Integer level) {
        return groupRepository.findByApprovalLevel(level);
    }

    @Transactional
    public void deleteGroup(Long id) {
        groupRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<UserGroup> findByUserId(Long userId) {
        return groupRepository.findByUserId(userId);
    }
} 