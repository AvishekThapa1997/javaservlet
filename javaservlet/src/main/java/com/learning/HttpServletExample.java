package com.learning;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.annotation.WebInitParam;
import java.io.IOException;

@WebServlet(urlPatterns = "/httpservlet", initParams = { @WebInitParam(name = "pageSize", value = "100"),
		@WebInitParam(name = "currPage", value = "50") })
public class HttpServletExample extends HttpServlet {

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
		ServletContext servletContext = getServletContext();
		ServletConfig servletConfig = getServletConfig();
		String pageSize = servletConfig.getInitParameter("pageSize");
		String currPage = servletConfig.getInitParameter("currPage");
		String message = (String) servletContext.getAttribute("message") + " "
				+ String.format("Page Size is %s and Current page is %s", pageSize, currPage);
		response.setContentType("text/plain");
		response.getWriter()
			.write("I am Updated. I am HttpServlet " + message + " " + "Context Path is : "
					+ servletContext.getContextPath() + "Context Set From XML "
					+ servletContext.getInitParameter("application"));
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