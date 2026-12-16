package com.ExpenseTracker.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ExpenseTracker.dto.ApiResponse;
import com.ExpenseTracker.dto.PasswordUpdateRequest;
import com.ExpenseTracker.dto.UserRequest;
import com.ExpenseTracker.dto.UserResponse;
import com.ExpenseTracker.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(
		name ="Users",
		description = "User manangement APIs")
@RestController
@RequestMapping("/users")
public class UserController {

	private final UserService service;
	
	public UserController(UserService service) {
		this.service = service;
	}
	
	@Operation(
			summary = "Register a new user",
			description = "Creates a new user account. All accounts registered through this endpoint are assigned the USER role by default.")
	@PostMapping("/add-user")
	public ResponseEntity<ApiResponse<UserResponse>> addUser(@Valid @RequestBody UserRequest request){
	
		UserResponse response = service.addUser(request);
		
		ApiResponse<UserResponse> apiResponse = new ApiResponse<UserResponse>(true, "User added successfully", response);
		
		return ResponseEntity.status(HttpStatus.CREATED).body(apiResponse);
	}
	
	@Operation(
			summary = "Get all users (Admin only)",
			description = "Retrieves a list of all registered users. Accessible only to ADMIN accounts.")
	@GetMapping("/all-users")
	public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers(){
		
		List<UserResponse> response = service.getAllUsers();
		
		ApiResponse<List<UserResponse>> apiResponse = new ApiResponse<List<UserResponse>>(true, "Users fetched successfully", response);
		
		return ResponseEntity.ok(apiResponse);
	}
	@Operation(
			summary = "Get user details by User ID (Admin only)",
			description = "Retrieves user details for the specified user ID. Accessible only to ADMIN accounts.")
	@GetMapping("/user-details/{id}")
	public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable int id) {

		UserResponse user = service.getUserById(id);
		
	    ApiResponse<UserResponse> apiResponse = new ApiResponse<UserResponse>(true, "User fetched successfully", user);
	    
	    return ResponseEntity.status(HttpStatus.OK).body(apiResponse);
	}
	
	@Operation(
			summary = "Change/Update password",
			description = "Allows the authenticated user to change their own password by providing their current password and a new password. Both USER and ADMIN can use this endpoint.")
	@PatchMapping("/change-password")
	public ResponseEntity<ApiResponse<String>> udpateUserPassword(@Valid @RequestBody PasswordUpdateRequest request){
		
		String response =  service.updatePassword(request);
		
		ApiResponse<String> apiResponse = new ApiResponse<String>(true, "Update Successful", response);
		
		return ResponseEntity.ok(apiResponse);
	}
	
	@Operation(
			summary = "Delete own account or another user (Admin only for others)",
			description = "USER can delete only their own account. ADMIN can delete other users' accounts but cannot delete their own account.")
	@DeleteMapping("/delete-user/{id}")
	public ResponseEntity<ApiResponse<UserResponse>> deleteUserById(@PathVariable int id){
		
		UserResponse user = service.deleteUserById(id);
		
		ApiResponse<UserResponse> apiResponse = new ApiResponse<UserResponse>(true, "User deleted successfully", user);
		
		return ResponseEntity.ok(apiResponse);
	}
}
