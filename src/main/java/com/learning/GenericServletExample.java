package com.learning;

import java.io.IOException;

import jakarta.servlet.GenericServlet;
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
	}

	@Override
	public void destroy() {
		System.out.println("Generic Servlet Destroyed");
	}

}
