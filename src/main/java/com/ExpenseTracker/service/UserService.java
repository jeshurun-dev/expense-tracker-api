package com.ExpenseTracker.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.ExpenseTracker.dto.PasswordUpdateRequest;
import com.ExpenseTracker.dto.UserRequest;
import com.ExpenseTracker.dto.UserResponse;
import com.ExpenseTracker.entity.UserEntity;
import com.ExpenseTracker.exceptions.AccessDeniedException;
import com.ExpenseTracker.exceptions.DuplicateEmailException;
import com.ExpenseTracker.exceptions.InvalidPasswordException;
import com.ExpenseTracker.exceptions.UserNotFoundException;
import com.ExpenseTracker.repository.UserRepository;

@Service
public class UserService {
	
	private final UserRepository repository;
	
	private final PasswordEncoder passwordEncoder;
	
	private final EmailService emailService;
	
	public UserService(UserRepository repository, PasswordEncoder passwordEncoder, EmailService emailService) {
		this.repository = repository;
		this.passwordEncoder = passwordEncoder;
		this.emailService = emailService;
	}
	
	private static final Logger logger = org.slf4j.LoggerFactory.getLogger(UserService.class);
	
	private static UserResponse mapToResponse(UserEntity user) {
		
		return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole());
	}
	
	//helper method to get current user details
	private UserEntity getCurrentUser() {
		
		String email = SecurityContextHolder.getContext().getAuthentication().getName();
		
		UserEntity user = repository.findByEmail(email).orElseThrow(
				() -> new UserNotFoundException("User not found"));
		return user;
		
	}
	
	public UserResponse addUser(UserRequest request) {
		
		if (repository.findByEmail(request.getEmail()).isPresent()) {
			throw new DuplicateEmailException("Email is already registered");
			}
		UserEntity user = new UserEntity(
				request.getName(),
				request.getEmail(),
				passwordEncoder.encode(request.getPassword())
				);
		
		// Only users can create new accounts.
		// The initial admin is provisioned separately.
		user.setRole("USER");

		logger.info("Adding new user: {}", request.getName());
		
		try {
			repository.saveAndFlush(user);
			}
		catch (DataIntegrityViolationException e) {
			throw new DuplicateEmailException("Email is already registered");
			}

		logger.info("User added successfully");

		return mapToResponse(user);
	}

	
	public List<UserResponse> getAllUsers() {
		
		return repository.findAll().stream().map(user -> mapToResponse(user))
				.toList();
	}
	
	public UserResponse getUserById(int id) {
		
		UserEntity user = repository.findById(id).orElseThrow(() -> {
			return new UserNotFoundException("User not found");
			});
		
		return mapToResponse(user);		
	}

	public String updatePassword(PasswordUpdateRequest password) {
		
		UserEntity user = getCurrentUser();
				
		if(passwordEncoder.matches(password.getOldPassword(), user.getPassword())) {
			user.setPassword(passwordEncoder.encode(password.getNewPassword()));
		}
		else {
			throw new InvalidPasswordException("Please enter your old password correctly");
		}
		
		repository.save(user);
		
		return "Password updated successfully";
	}
	
	public String forgotPassword(String email) {

	    UserEntity user = repository.findByEmail(email).orElse(null);

	    if (user == null) {
	        return "If the email is registered, a password reset email will be sent.";
	    }

	    String token = UUID.randomUUID().toString();

	    user.setResetToken(token);
	    user.setResetTokenExpiry(LocalDateTime.now().plusMinutes(15));

	    repository.save(user);

	    emailService.sendResetEmail(user.getEmail(), token);

	    return "If the email is registered, a password reset email will be sent.";
	}
	
	public String resetPassword(String token, String newPassword) {

	    UserEntity user = repository.findByResetToken(token)
	            .orElseThrow(() -> new InvalidPasswordException("Invalid reset token"));

	    if (user.getResetTokenExpiry() == null ||
	            user.getResetTokenExpiry().isBefore(LocalDateTime.now())) {

	        throw new InvalidPasswordException("Reset token has expired");
	    }
	    
	    user.setPassword(passwordEncoder.encode(newPassword));

	    user.setResetToken(null);
	    user.setResetTokenExpiry(null);

	    repository.save(user);

	    return "Password reset successfully";
	}

	public UserResponse deleteUserById(int id) {
		
		UserEntity user = repository.findById(id).orElseThrow(() -> {
			return new UserNotFoundException("User not found");
			});
		
		UserEntity currentUser = getCurrentUser();
		
		if(currentUser.getRole().equalsIgnoreCase("ADMIN")) {
			if(currentUser.getId() == id) {
				throw new AccessDeniedException("Admin cannot delete their own account");
			}
		}
		else if(currentUser.getId() != id) {
			throw new AccessDeniedException("Users can only delete their own account");
		}
		
		repository.deleteById(id);
		
		return mapToResponse(user);
	}

}
