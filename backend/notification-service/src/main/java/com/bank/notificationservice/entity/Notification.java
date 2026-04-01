package com.bank.notificationservice.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public String userId;

    public String channel; // "EMAIL", "IN_APP", "SMS"
    
    public String templateId;

    @Column(length = 1000)
    public String message; // For IN_APP, this is the notification text

    public String status; // "QUEUED", "SENT", "DELIVERED", "FAILED"

    public String priority;

    public String type; // e.g., "TRANSACTION", "LOAN", "SYSTEM"

    public LocalDateTime scheduleTime;

    @Column(length = 2000)
    public String data; // JSON or formatted data

    public boolean isRead = false;

    public LocalDateTime createdAt = LocalDateTime.now();

    public LocalDateTime updatedAt = LocalDateTime.now();

    public Notification(String userId, String message, String type) {
        this.userId = userId;
        this.message = message;
        this.type = type;
        this.channel = "IN_APP";
        this.status = "DELIVERED";
        this.isRead = false;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
}
