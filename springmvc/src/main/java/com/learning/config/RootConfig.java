package com.learning.config;

import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.ContextClosedEvent;

@Configuration
@ComponentScan(basePackages = "com.learning.services")
public class RootConfig {

	@Bean
	public ApplicationListener<ContextClosedEvent> onRootContextClose() {
		return event -> {
			System.out.println("Context Closing: " + event.getApplicationContext().getDisplayName());
		};
	}

}
