package com.bank.notificationservice.service;

import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

import com.bank.notificationservice.entity.NotificationTemplate;
import com.bank.notificationservice.repository.TemplateRepository;

//Template Service
@Service
public class TemplateService {
	private final TemplateRepository templateRepository;

	public TemplateService(TemplateRepository templateRepository) {
		this.templateRepository = templateRepository;
	}

	public String formatTemplate(String templateId, Map<String, String> data) {
	    NotificationTemplate template = templateRepository.findById(templateId)
	            .orElseThrow(() -> new RuntimeException("Template not found"));

	    String message = Optional.ofNullable(template.content).orElse("");

	    Pattern pattern = Pattern.compile("\\{\\{\\s*(\\w+)\\s*}}");
	    Matcher matcher = pattern.matcher(message);

	    StringBuffer sb = new StringBuffer();
	    while (matcher.find()) {
	        String key = matcher.group(1);
	        String value = data.getOrDefault(key, "[[" + key + "]]");
	        matcher.appendReplacement(sb, Matcher.quoteReplacement(value));
	    }
	    matcher.appendTail(sb);
	    return sb.toString();
	}

}
