package com.learning.filter;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;

// @WebFilter(urlPatterns = "/*") Configured in web.xml as from @WebFilter we cannot control the order ,in web.xml from filter we can control the order
public class LoggingFilter implements Filter {

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {
		System.out.println("Logging Filter Started");
		chain.doFilter(request, response);
		System.out.println("Logging Filter Finished");
	}

}
