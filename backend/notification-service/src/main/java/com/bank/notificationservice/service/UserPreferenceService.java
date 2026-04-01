package com.bank.notificationservice.service;

import org.springframework.stereotype.Service;

//User Preference Service
@Service
public class UserPreferenceService {
	public boolean isChannelEnabled(String userId, String channel) {
		// Mock implementation: assume all channels enabled
		return true;
	}
}
