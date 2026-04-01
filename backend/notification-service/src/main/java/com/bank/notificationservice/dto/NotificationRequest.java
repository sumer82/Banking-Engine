package com.bank.notificationservice.dto;

import java.time.LocalDateTime;
import java.util.Map;

//DTO
public class NotificationRequest {
	public String userId;
	public String channel; // EMAIL, SMS, PUSH
	public String templateId;
	public Map<String, String> data;
	public String priority;
	public LocalDateTime scheduleTime;
	
	public NotificationRequest() {} 

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getChannel() {
		return channel;
	}

	public void setChannel(String channel) {
		this.channel = channel;
	}

	public String getTemplateId() {
		return templateId;
	}

	public void setTemplateId(String templateId) {
		this.templateId = templateId;
	}

	public Map<String, String> getData() {
		return data;
	}

	public void setData(Map<String, String> data) {
		this.data = data;
	}

	public String getPriority() {
		return priority;
	}

	public void setPriority(String priority) {
		this.priority = priority;
	}

	public LocalDateTime getScheduleTime() {
		return scheduleTime;
	}

	public void setScheduleTime(LocalDateTime scheduleTime) {
		this.scheduleTime = scheduleTime;
	}

}
