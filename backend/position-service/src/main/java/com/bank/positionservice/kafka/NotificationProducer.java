package com.bank.positionservice.kafka;

import com.bank.positionservice.dto.NotificationRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationProducer {

    private final KafkaTemplate<String, NotificationRequest> kafkaTemplate;
    private static final String TOPIC = "notification-topic";

    public void sendNotification(NotificationRequest request) {
        log.info("Publishing NotificationRequest for User ID: {}", request.getUserId());
        kafkaTemplate.send(TOPIC, request.getUserId(), request);
    }
}
