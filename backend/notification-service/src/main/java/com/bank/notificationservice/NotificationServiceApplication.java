package com.bank.notificationservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.stereotype.Component;

@SpringBootApplication
@EnableDiscoveryClient
public class NotificationServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(NotificationServiceApplication.class, args);
	}
	
	// Retry Wrapper
	@Component
	public class RetryTemplateWrapper {
	    private final RetryTemplate retryTemplate = RetryTemplate.builder()
	        .maxAttempts(3)
	        .fixedBackoff(2000)
	        .build();

	    public void execute(Runnable task) {
	        retryTemplate.execute(context -> {
	            task.run();
	            return null;
	        });
	    }
	}


}
