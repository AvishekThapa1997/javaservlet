package com.learning.filter;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;

// Mapping done in web.xml
public class ProductFilter implements Filter {

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {
		System.out.println("Product Filter Started");
		String productId = request.getParameter("productId");
		System.out.println(String.format("Product details for %s", productId));
		chain.doFilter(request, response);
		System.out.println("Product Filter Finished");

	}

}
