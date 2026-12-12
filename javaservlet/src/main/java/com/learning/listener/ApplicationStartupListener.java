package com.learning.listener;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class ApplicationStartupListener implements ServletContextListener {

	@Override
	public void contextDestroyed(ServletContextEvent sce) {
		String contextParamValue = (String) sce.getServletContext().getInitParameter("application");
		System.out.println("Application Startup");
		System.out.println("Context Message :" + contextParamValue);
	}

	@Override
	public void contextInitialized(ServletContextEvent sce) {
		System.out.println("Destroyed");
	}

}
