package com.learning;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/httpservlet")
public class HttpServletExample extends HttpServlet {

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
		ServletContext servletContext = getServletContext();
		String message = (String) servletContext.getAttribute("message");
		response.setContentType("text/plain");
		response.getWriter()
			.write("I am HttpServlet " + message + " " + "Context Path is : " + servletContext.getContextPath()
					+ "Context Set From XML " + servletContext.getInitParameter("application"));
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		System.out.println("Serving post request");
	}

	@Override
	public void init() throws ServletException {
		System.out.println("HelloServlet initialized");
	}

	@Override
	public void destroy() {
		System.out.println("HttpServlet destroyed");
	}

}