package com.bank.notificationservice.service;

import com.bank.notificationservice.NotificationServiceApplication;
import com.bank.notificationservice.dto.NotificationRequest;
import com.bank.notificationservice.entity.Notification;
import com.bank.notificationservice.repository.NotificationRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class EmailNotificationConsumerService {
	private final EmailService emailService;
	private final TemplateService templateService;
	private final NotificationService notificationService;
	private final NotificationRepository notificationRepository;
	private final SimpMessagingTemplate messagingTemplate;
	private final NotificationServiceApplication.RetryTemplateWrapper retryWrapper;

	public EmailNotificationConsumerService(EmailService emailService, TemplateService templateService,
			NotificationService notificationService, NotificationRepository notificationRepository,
			SimpMessagingTemplate messagingTemplate, NotificationServiceApplication.RetryTemplateWrapper retryWrapper) {
		this.emailService = emailService;
		this.templateService = templateService;
		this.notificationService = notificationService;
		this.notificationRepository = notificationRepository;
		this.messagingTemplate = messagingTemplate;
		this.retryWrapper = retryWrapper;
	}

	@KafkaListener(topics = "notification-topic", groupId = "notification-group")
	public void listen(NotificationRequest request) {
		String channel = request.channel != null ? request.channel.trim() : "";
		log.info("[KAFKA] Received NotificationRequest for user: |{}| channel: |{}|", request.getUserId(), channel);
		
		if ("EMAIL".equalsIgnoreCase(channel)) {
			retryWrapper.execute(() -> {
				String emailContent = templateService.formatTemplate(request.templateId, request.data);
				emailService.sendEmail(request.userId, "Bank Notification", emailContent);
				log.info("[EMAIL] Sent to user: {}", request.userId);
				notificationService.updateStatus(request.userId, channel, "SENT");
			});
		} else if ("IN_APP".equalsIgnoreCase(channel)) {
			try {
				log.debug("[LOG] Processing IN_APP notification for: {}", request.userId);
				// Save notification for persistence
				String message = templateService.formatTemplate(request.templateId, request.data);
				Notification notification = new Notification(request.userId, message, "SYSTEM");
				notification.setChannel("IN_APP");
				notification.setStatus("DELIVERED");
				notificationRepository.save(notification);
				log.info("[DB] Successfully saved notification for user: {} [ID: {}]", request.userId, notification.getId());

				// Broadcast to specific user via WebSocket
				messagingTemplate.convertAndSendToUser(
					request.userId, 
					"/queue/notifications", 
					notification
				);
				log.info("[STOMP] Successfully broadcasted to user: {}", request.userId);
			} catch (Exception e) {
				log.error("[ERROR] Failed to process IN_APP notification: {}", e.getMessage(), e);
			}
		} else {
			log.warn("[WARN] Unknown notification channel: |{}|", channel);
		}
	}
}
