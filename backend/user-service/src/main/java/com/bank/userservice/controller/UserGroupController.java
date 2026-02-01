package com.bank.userservice.controller;

import com.bank.userservice.dto.UserGroupDto;
import com.bank.userservice.entity.UserGroup;
import com.bank.userservice.service.UserGroupService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users/groups")
public class UserGroupController {
    private final UserGroupService groupService;

    public UserGroupController(UserGroupService groupService) {
        this.groupService = groupService;
    }

    @PostMapping
    public ResponseEntity<UserGroup> createGroup(@RequestBody UserGroupDto dto) {
        UserGroup group = groupService.createGroup(dto);
        return ResponseEntity.ok(group);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserGroup> updateGroup(@PathVariable Long id, @RequestBody UserGroupDto dto) {
        UserGroup group = groupService.updateGroup(id, dto);
        return ResponseEntity.ok(group);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserGroup> getGroup(@PathVariable Long id) {
        return groupService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<UserGroup>> getAllGroups() {
        List<UserGroup> groups = groupService.findAll();
        return ResponseEntity.ok(groups);
    }

    @GetMapping("/approval-level/{level}")
    public ResponseEntity<List<UserGroup>> getGroupsByApprovalLevel(@PathVariable Integer level) {
        List<UserGroup> groups = groupService.findByApprovalLevel(level);
        return ResponseEntity.ok(groups);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<UserGroup>> getGroupsByUserId(@PathVariable Long userId) {
        List<UserGroup> groups = groupService.findByUserId(userId);
        return ResponseEntity.ok(groups);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGroup(@PathVariable Long id) {
        groupService.deleteGroup(id);
        return ResponseEntity.ok().build();
    }
} 