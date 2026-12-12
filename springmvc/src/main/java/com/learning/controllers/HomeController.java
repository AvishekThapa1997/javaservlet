package com.learning.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class HomeController {

	@GetMapping("/welcome")
	@ResponseBody
	public String hello() {
		return "Welcome!!!!!!!Welcome";
	}

	@GetMapping("/about")
	@ResponseBody
	public String about() {
		return "About";
	}

	@GetMapping("/greeting")
	@ResponseBody
	public String greeting() {
		return "Hello from greeting";
	}

}
