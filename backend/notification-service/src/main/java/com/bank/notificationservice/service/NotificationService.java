package com.bank.notificationservice.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.bank.notificationservice.dto.NotificationRequest;
import com.bank.notificationservice.entity.Notification;
import com.bank.notificationservice.repository.NotificationRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

//Service
@Service
public class NotificationService {
	private final KafkaTemplate<String, NotificationRequest> kafkaTemplate;
	private final UserPreferenceService userPreferenceService;
	private final TemplateService templateService;
	private final NotificationRepository notificationRepository;
	private final ObjectMapper objectMapper;

	public NotificationService(KafkaTemplate<String, NotificationRequest> kafkaTemplate,
			UserPreferenceService userPreferenceService, TemplateService templateService,
			NotificationRepository notificationRepository, ObjectMapper objectMapper) {
		this.kafkaTemplate = kafkaTemplate;
		this.userPreferenceService = userPreferenceService;
		this.templateService = templateService;
		this.notificationRepository = notificationRepository;
		this.objectMapper = objectMapper;
	}

	public void processNotification(NotificationRequest request) {
		if (!userPreferenceService.isChannelEnabled(request.userId, request.channel)) {
			System.out.println("Channel disabled by user preference.");
			return;
		}

		String formattedMessage = templateService.formatTemplate(request.templateId, request.data);
		System.out.println("Formatted Message: " + formattedMessage);

		Notification notification = new Notification();
		notification.userId = request.userId;
		notification.channel = request.channel;
		notification.templateId = request.templateId;
		notification.status = "QUEUED";
		notification.priority = request.priority;
		notification.scheduleTime = request.scheduleTime;
		try {
			notification.data = objectMapper.writeValueAsString(request.data);
		} catch (JsonProcessingException e) {
			notification.data = request.data.toString();
		}
		notificationRepository.save(notification);

		kafkaTemplate.send("notification-topic", request);
	}

	public void updateStatus(String userId, String channel, String newStatus) {
		List<Notification> records = notificationRepository.findAll().stream().filter(
				n -> n.userId.equals(userId) && n.channel.equalsIgnoreCase(channel) && n.status.equals("QUEUED"))
				.collect(Collectors.toList());
		for (Notification n : records) {
			n.status = newStatus;
			n.updatedAt = LocalDateTime.now();
			notificationRepository.save(n);
		}
	}
}
