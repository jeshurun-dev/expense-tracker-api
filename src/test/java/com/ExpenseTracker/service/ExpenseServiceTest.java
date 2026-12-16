package com.ExpenseTracker.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import com.ExpenseTracker.dto.ExpenseRequest;
import com.ExpenseTracker.dto.ExpenseResponse;
import com.ExpenseTracker.entity.ExpenseEntity;
import com.ExpenseTracker.entity.UserEntity;
import com.ExpenseTracker.exceptions.AccessDeniedException;
import com.ExpenseTracker.exceptions.ExpenseNotFoundException;
import com.ExpenseTracker.exceptions.UserNotFoundException;
import com.ExpenseTracker.repository.ExpenseRepository;
import com.ExpenseTracker.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class ExpenseServiceTest {
	
	//create a fake object of this class/interface that can be used during the tests
	@Mock
	private ExpenseRepository expenseRepo;
	
	@Mock
	private UserRepository userRepo;
	
	//creates an ExpeneseService instance and injects our mocked repositories into it
	//Real service with mocked dependencies injected
	@InjectMocks
	private ExpenseService expenseService;
	
	private void mockAuthenticatedUser() {
		
		//create a fake authenticated user
		Authentication authentication = mock(Authentication.class);
				
		when(authentication.getName()).thenReturn("test@gmail.com");
				
		SecurityContext context = SecurityContextHolder.createEmptyContext();
		context.setAuthentication(authentication);
		SecurityContextHolder.setContext(context);
				
	}
	
	@Test
	void getExpenseById_WhenExpenseExists_ReturnExpenseResponse() {
		
		//ARRANGE
		//1. call the helper method to get the authenticated user
		mockAuthenticatedUser();
		
		//2. create a user
		UserEntity user = new UserEntity("Test User", "test@gmail.com");
		user.setId(10);
		user.setRole("USER");
		
		//3. create an expense belonging to that user
		ExpenseEntity expense = new ExpenseEntity("Groceries",500,"FOOD","Monthly Groceries");
		
		expense.setId(1);
		expense.setUser(user);
		
		//4. configure our mocked dependencies
		when(expenseRepo.findById(1)).thenReturn(Optional.of(expense));
		when(userRepo.findByEmail("test@gmail.com")).thenReturn(Optional.of(user));
		
		//ACT
		//5. call the service method  
		ExpenseResponse response = expenseService.getExpenseById(1);
		
		//ASSERT
		//6. verify the result with the actual result
		assertNotNull(response);
		assertEquals(1, response.getId());
		assertEquals("Groceries", response.getTitle());
		assertEquals(500.0, response.getAmount());
		assertEquals("FOOD", response.getCategory());
		assertEquals("Test User", response.getUserName());
		
		//VERIFY
		verify(expenseRepo).findById(1);
		verify(userRepo).findByEmail("test@gmail.com");
	}
	
	@Test
	void getExpenseId_WhenExpenseDoesNotExist_ThrowsException() {
		
		//ARRANGE
		when(expenseRepo.findById(99)).thenReturn(Optional.empty());
		
		//ACT
		ExpenseNotFoundException exception = assertThrows(ExpenseNotFoundException.class, 
				() -> expenseService.getExpenseById(99));
		
		//ASSERT
		assertEquals("Expense not found", exception.getMessage());
		
		verify(expenseRepo).findById(99);
	}
	
	@Test
	void validateOwnership_WhenUserDoesNotMatch() {
		
		//ARRANGE
		mockAuthenticatedUser();
		
		UserEntity userA = new UserEntity("User A", "usera@gmail.com");
		userA.setId(10);
		
		UserEntity userB = new UserEntity("User B","test@gmail.com");
		userB.setId(20);
		userB.setRole("USER");
		
		ExpenseEntity expense = new ExpenseEntity("Groceries",500.00,"FOOD","Bought Groceries");
		expense.setId(1);
		expense.setUser(userA);
		
		when(expenseRepo.findById(1)).thenReturn(Optional.of(expense));
		when(userRepo.findByEmail("test@gmail.com")).thenReturn(Optional.of(userB));		
		
		//Act
		AccessDeniedException exception = assertThrows(AccessDeniedException.class, 
				() -> expenseService.getExpenseById(1)
				);
		
		assertEquals("You are not allowed to access this expense!!", exception.getMessage());
		
		verify(expenseRepo).findById(1);
		verify(userRepo).findByEmail("test@gmail.com");
	}
	
	@Test
	void updateExpenseById_WhenExpenseExistsAndBelongToUser_ReturnsUpdatedExpense() {
		
		//Arrange
		mockAuthenticatedUser();
		
		UserEntity userB = new UserEntity("User B", "test@gmail.com");
		userB.setId(20);
		
		ExpenseEntity expense = new ExpenseEntity("Groceries",500.0,"FOOD","Bought Groceries");
		expense.setId(1);
		expense.setUser(userB);
		
		ExpenseRequest request = new ExpenseRequest("Monthly Shopping", 800.00, "HOUSEHOLD","Provisions");
		
		when(expenseRepo.findById(1)).thenReturn(Optional.of(expense));
		when(userRepo.findByEmail("test@gmail.com")).thenReturn(Optional.of(userB));
		
		//Act
		ExpenseResponse response = expenseService.updateExpenseById(1, request);
		
		//Assert
		assertNotNull(response);
		assertEquals("Monthly Shopping", response.getTitle());
		assertEquals(800.00, response.getAmount());
		assertEquals("HOUSEHOLD", response.getCategory());
		assertEquals("Provisions", response.getDescription());
		
		verify(userRepo).findByEmail("test@gmail.com");
		verify(expenseRepo).findById(1);
		
		//captures the actual object passed to save()
		ArgumentCaptor<ExpenseEntity> captor = ArgumentCaptor.forClass(ExpenseEntity.class);
		
		//used to check if save() was called
		verify(expenseRepo).save(captor.capture());
		//capture() -> grabs the actual argument passed
		
		//gives us the actual captured object
		ExpenseEntity savedExpense = captor.getValue();
		
		assertEquals("Monthly Shopping", savedExpense.getTitle());
		assertEquals(800.00, savedExpense.getAmount());
		assertEquals("HOUSEHOLD", savedExpense.getCategory());
		assertEquals("Provisions", savedExpense.getDescription());
		assertEquals(20, savedExpense.getUser().getId());
	}
	
	@Test
	void deleteExpenseById_WhenExpenseExistsAndBelongsToUser_ReturnsDeletedExpense() {
		
		mockAuthenticatedUser();
		UserEntity user = new UserEntity("Test User", "test@gmail.com");
		user.setId(20);
		
		ExpenseEntity expense = new ExpenseEntity("Groceries",550.50,"FOOD","Monthly Provisions");
		expense.setId(1);
		expense.setUser(user);
		
		when(expenseRepo.findById(1)).thenReturn(Optional.of(expense));
		when(userRepo.findByEmail("test@gmail.com")).thenReturn(Optional.of(user));
		
		ExpenseResponse response = expenseService.deleteExpenseById(1);
		
		assertNotNull(response);
		assertEquals("Groceries", response.getTitle());
		assertEquals(550.50, response.getAmount());
		assertEquals("FOOD", response.getCategory());
		assertEquals("Monthly Provisions", response.getDescription());
		assertEquals("Test User", response.getUserName());
		
		verify(expenseRepo).delete(expense);
		verify(expenseRepo).findById(1);
		verify(userRepo).findByEmail("test@gmail.com");
	}
	
	@Test
	void deleteExpenseById_WhenExpenseExistsButDoesNotBelongToUser_ThrowsAccessDeniedException() {
		
		mockAuthenticatedUser();
		UserEntity userA = new UserEntity("User A","user@gmail.com");
		userA.setId(10);
		
		UserEntity userB = new UserEntity("User B", "test@gmail.com");
		userB.setId(20);
		
		ExpenseEntity expense = new ExpenseEntity("Groceries",450.00,"FOOD","Proviosions");
		expense.setId(1);
		expense.setUser(userA);
		
		when(userRepo.findByEmail("test@gmail.com")).thenReturn(Optional.of(userB));
		when(expenseRepo.findById(1)).thenReturn(Optional.of(expense));
		
		AccessDeniedException exception = assertThrows(AccessDeniedException.class, 
				() -> expenseService.deleteExpenseById(1)
				);
		
		assertEquals("You are not allowed to access this expense!!", exception.getMessage());
		
		verify(userRepo).findByEmail("test@gmail.com");
		verify(expenseRepo).findById(1);
		
		verify(expenseRepo, never()).delete(any(ExpenseEntity.class));
	}
	
	@Test
	void updateExpenseById_WhenExpenseExistsDoesNotBelongToUser_ThrowsAccessDeniedException() {
		
		mockAuthenticatedUser();
		UserEntity userA = new UserEntity("User A", "userA@gmail.com");
		userA.setId(10);
		
		UserEntity userB = new UserEntity("User B", "test@gmail.com");
		userB.setId(20);
		
		ExpenseEntity expense = new ExpenseEntity("Groceries",649.99,"FOOD","Monthly Groceries");
		expense.setId(1);
		expense.setUser(userA);
		
		when(userRepo.findByEmail("test@gmail.com")).thenReturn(Optional.of(userB));
		when(expenseRepo.findById(1)).thenReturn(Optional.of(expense));
		
		ExpenseRequest request = new ExpenseRequest("Grocery", 5000.00, "HOUSEHOLD", "Provisions");
		
		AccessDeniedException exception = assertThrows(AccessDeniedException.class, 
				() -> expenseService.updateExpenseById(1, request)
				);
		
		assertEquals("You are not allowed to access this expense!!", exception.getMessage());
		
		verify(expenseRepo).findById(1);
		verify(userRepo).findByEmail("test@gmail.com");
		
		verify(expenseRepo, never()).save(any(ExpenseEntity.class));	
	}
	
	@Test
	void addExpense_WhileValidRequest_ReturnsCreatedExpense() {
		
		mockAuthenticatedUser();
		
		UserEntity user = new UserEntity("Test user", "test@gmail.com");
		user.setId(10);
		
		ExpenseRequest request = new ExpenseRequest("Groceries",550.99,"HOUSEHOLD","Monthly Provisions");
		
		when(userRepo.findByEmail("test@gmail.com")).thenReturn(Optional.of(user));
		
		ExpenseResponse response = expenseService.addExpense(request);
		
		assertNotNull(response);
		assertEquals("Groceries", response.getTitle());
		assertEquals(550.99, response.getAmount());
		assertEquals("HOUSEHOLD", response.getCategory());
		assertEquals("Monthly Provisions", response.getDescription());
		assertEquals("Test user", response.getUserName());
		
		verify(userRepo).findByEmail("test@gmail.com");
		
		ArgumentCaptor<ExpenseEntity> captor = ArgumentCaptor.forClass(ExpenseEntity.class);
		
		verify(expenseRepo).save(captor.capture());
		
		ExpenseEntity savedExpense = captor.getValue();
		
		assertNotNull(savedExpense);
		assertEquals("Groceries", savedExpense.getTitle());
		assertEquals(550.99, savedExpense.getAmount());
		assertEquals("HOUSEHOLD", savedExpense.getCategory());
		assertEquals("Monthly Provisions", savedExpense.getDescription());
		assertEquals("test@gmail.com", savedExpense.getUser().getEmail());
		
	}
	
	@Test
	void addExpense_WhileValidRequestButUserNotFound_ThrowsUserNotFoundExpception() {
		
		mockAuthenticatedUser();
		
		ExpenseRequest request = new ExpenseRequest("Groceries",550.99,"HOUSEHOLD","Monthly Provisions");
		
		when(userRepo.findByEmail("test@gmail.com")).thenReturn(Optional.empty());
		
		UserNotFoundException exception = assertThrows(UserNotFoundException.class, 
				() -> expenseService.addExpense(request)
				);
		
		assertEquals("User not found", exception.getMessage());
		
		verify(userRepo).findByEmail("test@gmail.com");
		
		verify(expenseRepo, never()).save(any(ExpenseEntity.class));
	}
	
	@Test
	void updateExpenseById_WhenExpenseDoesNotExist_ThrowsExpenseNotFoundException() {
		
		ExpenseRequest request = new ExpenseRequest("Monthly Shopping", 800.00, "HOUSEHOLD","Provisions");
		
		when(expenseRepo.findById(99)).thenReturn(Optional.empty());
		
		ExpenseNotFoundException exception = assertThrows(ExpenseNotFoundException.class, 
				() -> expenseService.updateExpenseById(99, request)
				);
		
		assertEquals("Expense not found", exception.getMessage());
	
		verify(expenseRepo).findById(99);
		verify(expenseRepo, never()).save(any(ExpenseEntity.class));
	}
	
	@Test
	void deleteExpenseById_WhenExpenseDoesNotExist_ThrowsExpenseNotFoundException() {
		
		when(expenseRepo.findById(99)).thenReturn(Optional.empty());
		
		ExpenseNotFoundException exception = assertThrows(ExpenseNotFoundException.class, 
				() -> expenseService.deleteExpenseById(99)
				);
		
		assertEquals("Expense not found", exception.getMessage());
		
		verify(expenseRepo).findById(99);
		verify(expenseRepo, never()).delete(any(ExpenseEntity.class));
	}
	
	@AfterEach
	void tearDown() {
		SecurityContextHolder.clearContext();
	}
	
}
