package com.ExpenseTracker.service;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordEncoderTest {

	 @Test
	    void generatePasswordHash() {

	        BCryptPasswordEncoder encoder =
	                new BCryptPasswordEncoder();

	        String hashedPassword = encoder.encode("admin123");

	        System.out.println(hashedPassword);
	    }
}
