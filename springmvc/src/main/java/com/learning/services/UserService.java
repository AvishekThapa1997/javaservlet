package com.learning.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {

public String getUser() {
		return "Avishek Thapa";
	}

}
