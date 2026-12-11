package com.learning;

import java.io.IOException;

import jakarta.servlet.GenericServlet;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;

public class GenericServletExample extends GenericServlet {

	@Override
	public void init() throws ServletException {
		System.out.println("GenericServlet Initialized");
	}

	public void service(ServletRequest req, ServletResponse res) throws ServletException, IOException {
		System.out.println("GenericServlet Example");
		ServletConfig servletConfig = getServletConfig();
		String pageSize = servletConfig.getInitParameter("pageSize");
		String currPage = servletConfig.getInitParameter("currPage");
		String message = String.format("Page Size is %s and Current page is %s", pageSize, currPage);
		System.out.println(message);
	}

	@Override
	public void destroy() {
		System.out.println("Generic Servlet Destroyed");
	}

}
