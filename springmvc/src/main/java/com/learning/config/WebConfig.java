package com.learning.config;

import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

@Configuration
@EnableWebMvc
@ComponentScan(basePackages = { "com.learning.controllers" })
public class WebConfig {

	@Bean
	public ApplicationListener<ContextRefreshedEvent> contextListener() {

		return event -> {
			event.getApplicationContext()
				.getBeansOfType(RequestMappingHandlerMapping.class)
				.forEach((name, mapping) -> {
					mapping.getHandlerMethods().forEach((requestMapping, handlerMethod) -> {
						System.out.println("Mapping: " + requestMapping);
						System.out.println("Handler: " + handlerMethod);
						System.out.println("---------------------------");
					});
				});
		};
	}

	@Bean
	public ApplicationListener<ContextClosedEvent> onContextClose() {
		return event -> {
			System.out.println("Context Closing: " + event.getApplicationContext().getDisplayName());
		};
	}

}
