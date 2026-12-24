package com.ExpenseTracker.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

	private final JavaMailSender mailSender;
	
	public EmailService(JavaMailSender mailSender) {
		this.mailSender = mailSender;
	}
	    public void sendResetEmail(String toEmail, String token) {

	        SimpleMailMessage message = new SimpleMailMessage();

	        message.setTo(toEmail);
	        message.setSubject("Expense Tracker - Password Reset");
	        message.setText(
	            "You requested a password reset.\n\n" +
	            "Your reset token is: " + token + "\n\n" +
	            "This token will expire in 15 minutes.\n" +
	            "If you did not request this, ignore this email."
	        );

	        mailSender.send(message);
	    }
}
