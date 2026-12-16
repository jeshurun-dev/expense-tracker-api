package com.ExpenseTracker.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ExpenseTracker.dto.ApiResponse;
import com.ExpenseTracker.dto.ForgotPasswordRequest;
import com.ExpenseTracker.dto.LoginRequest;
import com.ExpenseTracker.dto.ResetPasswordRequest;
import com.ExpenseTracker.security.jwt.JwtService;
import com.ExpenseTracker.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@Tag(
		name = "Authentication",
		description = "Login and authentication APIs")
@RequestMapping("/auth")
public class AuthController {

	private final AuthenticationManager authenticationManager;
	
	private final JwtService jwtService;
	
	private final UserService userService;
	
	public AuthController(AuthenticationManager authenticationManager, JwtService jwtService, UserService userService) {
		this.authenticationManager = authenticationManager;
		this.jwtService = jwtService;
		this.userService = userService;
	}
	
	@Operation(
			summary = "Login user")
	@PostMapping("/login")
	public ResponseEntity<ApiResponse<String>> login(@Valid @RequestBody LoginRequest request){
		
	Authentication authentication = authenticationManager.authenticate(
			new UsernamePasswordAuthenticationToken(
					request.getEmail(), 
					request.getPassword()
			)
		);
			
			UserDetails userDetails = (UserDetails) authentication.getPrincipal();
			
			String token = jwtService.generateToken(userDetails);
			
			ApiResponse<String> apiResponse = new ApiResponse<String>(true, "Login Successfull", token);
			
			return ResponseEntity.ok(apiResponse);

	}
	
	@Operation(summary = "Request password reset")
	@PostMapping("/forgot-password")
	public ResponseEntity<ApiResponse<String>> forgotPassword(
	        @Valid @RequestBody ForgotPasswordRequest request) {

	    String response = userService.forgotPassword(request.getEmail());

	    return ResponseEntity.ok(
	            new ApiResponse<String>(true, response, null)
	    );
	}
	
	@Operation(summary = "Reset password using email token")
	@PostMapping("/reset-password")
	public ResponseEntity<ApiResponse<String>> resetPassword(
	        @Valid @RequestBody ResetPasswordRequest request) {

	    String response = userService.resetPassword(
	            request.getToken(), request.getNewPassword()
	    );

	    return ResponseEntity.ok(
	            new ApiResponse<String>(true, response, null)
	    );
	}

}
