package com.ExpenseTracker.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.ExpenseTracker.dto.PasswordUpdateRequest;
import com.ExpenseTracker.dto.UserRequest;
import com.ExpenseTracker.dto.UserResponse;
import com.ExpenseTracker.entity.UserEntity;
import com.ExpenseTracker.exceptions.AccessDeniedException;
import com.ExpenseTracker.exceptions.DuplicateEmailException;
import com.ExpenseTracker.exceptions.InvalidPasswordException;
import com.ExpenseTracker.exceptions.UserNotFoundException;
import com.ExpenseTracker.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

	@Mock
	private UserRepository userRepo;
	
	@Mock
	private PasswordEncoder passwordEncoder;
	
	@Mock
	private EmailService emailService;
	
	@InjectMocks
	private UserService userService;
	
	private void mockAuthenticatedUser() {
		
		//create a fake authenticated user
		Authentication authentication = mock(Authentication.class);
				
		when(authentication.getName()).thenReturn("test@gmail.com");
				
		SecurityContext context = SecurityContextHolder.createEmptyContext();
		context.setAuthentication(authentication);
		SecurityContextHolder.setContext(context);
				
	}
	
	@Test
	void addUser_WhenValidRequest_ShouldSaveUserAndReturnResponse() {
	
		UserRequest userRequest = new UserRequest("Test user","test@gmail.com","password123");
		
		when(passwordEncoder.encode("password123")).thenReturn("encodedPassword123");
		
		UserResponse response = userService.addUser(userRequest);
		
		assertNotNull(response);
		assertEquals("Test user", response.getName());
		assertEquals("test@gmail.com", response.getEmail());
		
		verify(passwordEncoder).encode("password123");
		
		ArgumentCaptor<UserEntity> captor = ArgumentCaptor.forClass(UserEntity.class);
		
		verify(userRepo).saveAndFlush(captor.capture());
		
		UserEntity savedUser = captor.getValue();
		
		assertNotNull(savedUser);
		assertEquals("encodedPassword123", savedUser.getPassword());
		assertEquals("USER", savedUser.getRole());
	}
	
	@Test
	void addUser_shouldThrowException_whenEmailAlreadyExists() {
		
		UserRequest request = new UserRequest();
		request.setEmail("existing@example.com");
		
		when(userRepo.findByEmail("existing@example.com")).thenReturn(Optional.of(new UserEntity()));
		
		assertThrows(DuplicateEmailException.class, 
				() -> userService.addUser(request)
				);
		
		verify(userRepo, never()).save(any(UserEntity.class));
	}
	
	@Test
	void getAllUsers_WhenValidRequest_ShouldReturnResponse() {
		
		UserEntity userA = new UserEntity("User A","userA@gmail.com");
		userA.setId(10);
		userA.setRole("USER");
		
		UserEntity userB = new UserEntity("User B", "userB@gmai.com");
		userB.setId(20);
		userB.setRole("USER");
		
		when(userRepo.findAll()).thenReturn(List.of(userA, userB));
		
		List<UserResponse> response = userService.getAllUsers();
		
		assertNotNull(response);
		assertEquals(2, response.size());
		assertEquals("User A", response.get(0).getName());
		assertEquals("userA@gmail.com", response.get(0).getEmail());
		assertEquals("User B", response.get(1).getName());
		assertEquals("USER", response.get(1).getRole());
		
		verify(userRepo).findAll();	
	}
	
	@Test
	void getUserById_WhenUserExists() {
		
		UserEntity user = new UserEntity("Test user", "test@gmail.com");
		user.setId(10);
		user.setRole("USER");

		when(userRepo.findById(10)).thenReturn(Optional.of(user));
		
		UserResponse response = userService.getUserById(10);
		
		assertNotNull(response);
		assertEquals("Test user", response.getName());
		assertEquals(10, response.getUserId());
		assertEquals("test@gmail.com", response.getEmail());
		assertEquals("USER", response.getRole());
		
		verify(userRepo).findById(10);
	}
	
	@Test
	void getUserById_WhenUserDoesNotExist() {
		
		when(userRepo.findById(20)).thenReturn(Optional.empty());
		
		UserNotFoundException exception = assertThrows(UserNotFoundException.class, 
				() -> userService.getUserById(20)
				);
		
		assertEquals("User not found", exception.getMessage());
		
		verify(userRepo).findById(20);
	}
	
	@Test
	void updatePassword_WhenUserExists_WithCorrectOldPassword() {
		
		mockAuthenticatedUser();
		
		UserEntity user = new UserEntity("Test user", "test@gmail.com");
		user.setId(10);
		user.setRole("USER");
		
		user.setPassword("oldEncodedPassword");
		
		PasswordUpdateRequest request = new PasswordUpdateRequest("password123", "newPassword");
		
		when(passwordEncoder.matches("password123", "oldEncodedPassword")).thenReturn(true);
		when(userRepo.findByEmail("test@gmail.com")).thenReturn(Optional.of(user));
		when(passwordEncoder.encode("newPassword")).thenReturn("newEncodedPassword");
		
		String response = userService.updatePassword(request);
		
		assertNotNull(response);
		assertEquals("Password updated successfully", response);
		
		ArgumentCaptor<UserEntity> captor = ArgumentCaptor.forClass(UserEntity.class);
		
		verify(userRepo).save(captor.capture());
		
		UserEntity savedUser = captor.getValue();
		
		assertNotNull(savedUser);
		assertEquals("newEncodedPassword", savedUser.getPassword());
		
		verify(passwordEncoder).matches("password123", "oldEncodedPassword");
		verify(userRepo).findByEmail("test@gmail.com");
		verify(passwordEncoder).encode("newPassword");
	}
	
	@Test
	void updatePassword_WhenUserExists_WithIncorrectOldPassword() {
		
		mockAuthenticatedUser();
		
		UserEntity user = new UserEntity("Test user", "test@gmail.com");
		user.setId(10);
		user.setRole("USER");
		
		user.setPassword("oldEncodedPassword");
		
		PasswordUpdateRequest request = new PasswordUpdateRequest("password123", "newPassword");
		
		when(passwordEncoder.matches("password123", "oldEncodedPassword")).thenReturn(false);
		when(userRepo.findByEmail("test@gmail.com")).thenReturn(Optional.of(user));
		
		InvalidPasswordException exception = assertThrows(InvalidPasswordException.class, 
				() -> userService.updatePassword(request)
				);

		assertEquals("Please enter your old password correctly", exception.getMessage());
		
		verify(userRepo).findByEmail("test@gmail.com");
		verify(passwordEncoder).matches("password123", "oldEncodedPassword");
		
		verify(passwordEncoder, never()).encode(anyString());
		verify(userRepo, never()).save(any(UserEntity.class));
	}
	
	@Test
	void forgotPassword_WhenUserExists_ShouldGenerateTokenAndSendEmail() {
		
		UserEntity user = new UserEntity("Test user","test@gmail.com");
		
		when(userRepo.findByEmail("test@gmail.com")).thenReturn(Optional.of(user));
		
		LocalDateTime before = LocalDateTime.now();
		
		String response = userService.forgotPassword("test@gmail.com");
		
		assertNotNull(response);
		assertEquals("If the email is registered, a password reset email will be sent.", response);
		
		ArgumentCaptor<UserEntity> captor = ArgumentCaptor.forClass(UserEntity.class);
		
		verify(userRepo).save(captor.capture());
		
		UserEntity savedUser = captor.getValue();
		
		assertNotNull(savedUser);
		assertNotNull(savedUser.getResetToken());
		assertNotNull(savedUser.getResetTokenExpiry());
		assertTrue(savedUser.getResetTokenExpiry().isAfter(before.plusMinutes(14)));
		assertTrue(savedUser.getResetTokenExpiry().isBefore(before.plusMinutes(16)));
		
		verify(userRepo).findByEmail("test@gmail.com");
		verify(emailService).sendResetEmail("test@gmail.com", savedUser.getResetToken());
	}
	
	@Test
	void forgotPassword_WhenUserDoesNotExist_ShouldNotSendEmail() {
	
		when(userRepo.findByEmail("test@gmail.com")).thenReturn(Optional.empty());
		
		String response = userService.forgotPassword("test@gmail.com");
		
		assertNotNull(response);
		assertEquals("If the email is registered, a password reset email will be sent.", response);

		verify(userRepo).findByEmail("test@gmail.com");
		verify(userRepo, never()).save(any(UserEntity.class));
		verify(emailService, never()).sendResetEmail(anyString(), anyString());		
	}
	
	@Test
	void resetPassword_WhenUserExists_TokenIsValid() {
		
		UserEntity user = new UserEntity("Test user","test@gmail.com");
		user.setResetToken("valid-token");
		user.setResetTokenExpiry(LocalDateTime.now().plusMinutes(10));
		
		when(userRepo.findByResetToken("valid-token")).thenReturn(Optional.of(user));
		when(passwordEncoder.encode("newPassword")).thenReturn("newEncodedPassword");
		
		String response = userService.resetPassword("valid-token", "newPassword");
		
		assertNotNull(response);
		assertEquals("Password reset successfully", response);
		
		ArgumentCaptor<UserEntity> captor = ArgumentCaptor.forClass(UserEntity.class);
		
		verify(userRepo).save(captor.capture());
		
		UserEntity savedUser = captor.getValue();
		
		assertNotNull(savedUser);
		assertEquals("newEncodedPassword", savedUser.getPassword());
		assertNull(savedUser.getResetToken());
		assertNull(savedUser.getResetTokenExpiry());
	
		verify(userRepo).findByResetToken("valid-token");
		verify(passwordEncoder).encode("newPassword");
	}
	
	@Test
	void resetPassword_WhenTokenDoesNotExist_ShouldThrowException() {
	
		when(userRepo.findByResetToken("invalid-token")).thenReturn(Optional.empty());
		
		InvalidPasswordException exception = assertThrows(InvalidPasswordException.class, 
				() -> userService.resetPassword("invalid-token", "newPassword")
				);
		
		assertEquals("Invalid reset token", exception.getMessage());
		
		verify(userRepo).findByResetToken("invalid-token");
		
		verify(passwordEncoder, never()).encode(anyString());
		verify(userRepo, never()).save(any(UserEntity.class));
	}
	
	@Test
	void resetPassword_WhenTokenHasExpired_ShouldThrowException() {
		
		UserEntity user = new UserEntity("Test user","test@gmail.com");
		user.setResetTokenExpiry(LocalDateTime.now().minusMinutes(5));
		
		when(userRepo.findByResetToken("expired-token")).thenReturn(Optional.of(user));
		
		InvalidPasswordException exception = assertThrows(InvalidPasswordException.class, 
				() -> userService.resetPassword("expired-token", "newPassword")
				);
		
		assertEquals("Reset token has expired", exception.getMessage());
		
		verify(userRepo).findByResetToken("expired-token");
		
		verify(passwordEncoder, never()).encode(anyString());
		verify(userRepo, never()).save(any(UserEntity.class));
	}
	
	@Test
	void deleteUserById_WhenUserDeletesOwnAccount_ShouldDeleteAndReturnResponse() {
		
		mockAuthenticatedUser();
		
		UserEntity user = new UserEntity("Test user", "test@gmail.com");
		user.setId(10);
		user.setRole("USER");
		
		when(userRepo.findById(10)).thenReturn(Optional.of(user));
		when(userRepo.findByEmail("test@gmail.com")).thenReturn(Optional.of(user));
		
		UserResponse response = userService.deleteUserById(10);
		
		assertNotNull(response);
		assertEquals(10, response.getUserId());
		assertEquals("Test user", response.getName());
		assertEquals("USER", response.getRole());
		assertEquals("test@gmail.com", response.getEmail());
		
		verify(userRepo).findById(10);
		verify(userRepo).findByEmail("test@gmail.com");
		
		verify(userRepo).deleteById(10);
		verify(userRepo, never()).deleteById(20);
	}
	
	@Test
	void deleteUserById_WhenUserDeletesOthersAccount_ShouldThrowAnException() {
		
		mockAuthenticatedUser();
		
		UserEntity userA = new UserEntity("user A", "test@gmail.com");
		userA.setId(10);
		userA.setRole("USER");
		
		UserEntity userB = new UserEntity("user B", "userB@gmail.com");
		userB.setId(20);
		userB.setRole("USER");
		
		when(userRepo.findById(20)).thenReturn(Optional.of(userB));
		when(userRepo.findByEmail("test@gmail.com")).thenReturn(Optional.of(userA));
		
		AccessDeniedException exception = assertThrows(AccessDeniedException.class, 
				() -> userService.deleteUserById(20)
				);
		
		assertEquals("Users can only delete their own account", exception.getMessage());
		
		verify(userRepo).findById(20);
		verify(userRepo).findByEmail("test@gmail.com");
		verify(userRepo, never()).deleteById(20);
	}
	
	@Test
	void deleteUserById_WhenAdminDeletesOwnAccount_ShouldDeleteAndReturnResponse() {
		
		mockAuthenticatedUser();
		
		UserEntity user = new UserEntity("Admin user", "test@gmail.com");
		user.setId(10);
		user.setRole("ADMIN");
		
		UserEntity userB = new UserEntity("user B", "userB@gmail.com");
		userB.setId(20);
		userB.setRole("USER");
		
		when(userRepo.findById(20)).thenReturn(Optional.of(userB));
		when(userRepo.findByEmail("test@gmail.com")).thenReturn(Optional.of(user));
		
		UserResponse response = userService.deleteUserById(20);
		
		assertNotNull(response);
		assertEquals(20, response.getUserId());
		assertEquals("user B", response.getName());
		assertEquals("USER", response.getRole());
		assertEquals("userB@gmail.com", response.getEmail());
		
		verify(userRepo).findById(20);
		verify(userRepo).findByEmail("test@gmail.com");
		verify(userRepo).deleteById(20);
		
		verify(userRepo, never()).deleteById(10);
	}
	
	@Test
	void deleteUserById_WhenAdminDeletesOthersAccount_ShouldThrowAnException() {
		
		mockAuthenticatedUser();
		
		UserEntity user = new UserEntity("Admin user", "test@gmail.com");
		user.setId(10);
		user.setRole("ADMIN");
		
		
		when(userRepo.findById(10)).thenReturn(Optional.of(user));
		when(userRepo.findByEmail("test@gmail.com")).thenReturn(Optional.of(user));
		
		AccessDeniedException exception = assertThrows(AccessDeniedException.class, 
				() -> userService.deleteUserById(10)
				);
		
		assertEquals("Admin cannot delete their own account", exception.getMessage());
		
		verify(userRepo).findById(10);
		verify(userRepo).findByEmail("test@gmail.com");
		verify(userRepo, never()).deleteById(10);
	}
	
}

