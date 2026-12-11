package com.learning;

import java.io.IOException;

import jakarta.servlet.Servlet;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebInitParam;
import jakarta.servlet.annotation.WebServlet;

@WebServlet(urlPatterns = "/servlet", initParams = { @WebInitParam(name = "pageSize", value = "100"),
		@WebInitParam(name = "currPage", value = "50") })

public class ServletExample implements Servlet {

	private ServletConfig servletConfig;

	@Override
	public void init(ServletConfig config) throws ServletException {
		System.out.println("ServletExample Initialized");
		this.servletConfig = config;
		this.servletConfig.getServletContext().setAttribute("message", "I was set from servlet context");
	}

	@Override
	public ServletConfig getServletConfig() {
		return this.servletConfig;
	}

	@Override
	public void service(ServletRequest req, ServletResponse res) throws ServletException, IOException {
		System.out.println("ServletExample");
	}

	@Override
	public String getServletInfo() {
		return "ServelExample";
	}

	@Override
	public void destroy() {
		System.out.println("Servlet Destroyed");
	}

}
