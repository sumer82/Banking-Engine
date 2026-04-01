package com.bank.notificationservice.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

//Template Entity
@Entity
@Table(name = "notification_templates")
public class NotificationTemplate {
	@Id
	public String id; // templateId
	public String content; // message with placeholders like {{name}}, {{appName}}
	public String description;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

}
