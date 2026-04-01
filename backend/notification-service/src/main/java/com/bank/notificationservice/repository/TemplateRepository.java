package com.bank.notificationservice.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bank.notificationservice.entity.NotificationTemplate;

public interface TemplateRepository extends JpaRepository<NotificationTemplate, String> {

	Optional<NotificationTemplate> findById(String templateId);
}