package com.ExpenseTracker.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import com.ExpenseTracker.dto.CategoryExpenseSummary;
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
	
	@Test
	void getAllExpenses_WhenTheUserExistsAndTheRoleIsUser() {
		
		mockAuthenticatedUser();
		UserEntity user = new UserEntity("Test user","test@gmail.com");
		user.setId(10);
		user.setRole("USER");
		
		ExpenseEntity expense = new ExpenseEntity("Groceries",850.00,"FOOD","Provisions");
		expense.setId(1);
		expense.setUser(user);
		
		Page<ExpenseEntity> page = new PageImpl<>(List.of(expense));
		
		Pageable pageable = PageRequest.of(0, 5);
		
		when(userRepo.findByEmail("test@gmail.com")).thenReturn(Optional.of(user));
		when(expenseRepo.findByUserId(10, pageable)).thenReturn(page);
		
		List<ExpenseResponse> response = expenseService.getAllExpenses(0, 5);
		
		assertNotNull(response);
		assertEquals("Groceries", response.get(0).getTitle());
		assertEquals(1, response.size());
		assertEquals("Test user", response.get(0).getUserName());
		
		verify(userRepo).findByEmail("test@gmail.com");
		verify(expenseRepo).findByUserId(10, pageable);
		verify(expenseRepo, never()).findAll(any(Pageable.class));
	}
	
	@Test
	void getAllExpenses_WhenUserExistsAndTheRoleIsAdmin() {
		
		mockAuthenticatedUser();
		UserEntity user = new UserEntity("Admin User","test@gmail.com");
		user.setId(10);
		user.setRole("ADMIN");
		
		ExpenseEntity expense = new ExpenseEntity("Groceries",565.00,"HOUSEHOLD","Provisions");
		expense.setId(1);
		expense.setUser(user);
		
		Page<ExpenseEntity> page = new PageImpl<>(List.of(expense));
		
		Pageable pageable = PageRequest.of(0, 5);
		
		when(userRepo.findByEmail("test@gmail.com")).thenReturn(Optional.of(user));
		when(expenseRepo.findAll(pageable)).thenReturn(page);
		
		List<ExpenseResponse> response = expenseService.getAllExpenses(0, 5);
		
		assertNotNull(response);
		assertEquals(1, response.size());
		assertEquals("Groceries", response.get(0).getTitle());
		assertEquals(1, response.get(0).getId());
		assertEquals("Admin User", response.get(0).getUserName());
		
		verify(userRepo).findByEmail("test@gmail.com");
		verify(expenseRepo).findAll(pageable);
		
		verify(expenseRepo, never()).findByUserId(anyInt(),any(Pageable.class));
	}
	
	@Test
	void getExpensesByCategory_WhenUserExistsAndRoleisUser() {
		
		mockAuthenticatedUser();
		UserEntity user = new UserEntity("Test user","test@gmail.com");
		user.setId(10);
		user.setRole("USER");
		
		ExpenseEntity expense = new ExpenseEntity("Groceries",455.0,"FOOD","Monthly Provisions");
		expense.setId(1);
		expense.setUser(user);
		

		when(expenseRepo.findByCategoryAndUserId("FOOD", 10)).thenReturn(List.of(expense));
		when(userRepo.findByEmail("test@gmail.com")).thenReturn(Optional.of(user));
		
		List<ExpenseResponse> response = expenseService.getExpensesByCategory("FOOD");
		
		assertNotNull(response);
		assertEquals(1, response.size());
		assertEquals("FOOD", response.get(0).getCategory());
		assertEquals("Test user", response.get(0).getUserName());
		
		verify(userRepo).findByEmail("test@gmail.com");
		verify(expenseRepo).findByCategoryAndUserId("FOOD", 10);
		
		verify(expenseRepo, never()).findByCategory("FOOD");
	}
	
	@Test
	void getExpensesByCategory_WhenUserExistsAndRoleisAdmin() {
		
		mockAuthenticatedUser();
		UserEntity user = new UserEntity("Admin user","test@gmail.com");
		user.setId(10);
		user.setRole("ADMIN");
		
		ExpenseEntity expense = new ExpenseEntity("Groceries",455.0,"FOOD","Monthly Provisions");
		expense.setId(1);
		expense.setUser(user);
	
		when(expenseRepo.findByCategory("FOOD")).thenReturn(List.of(expense));
		when(userRepo.findByEmail("test@gmail.com")).thenReturn(Optional.of(user));
		
		List<ExpenseResponse> response = expenseService.getExpensesByCategory("FOOD");
		
		assertNotNull(response);
		assertEquals(1, response.size());
		assertEquals("Groceries", response.get(0).getTitle());
		assertEquals("FOOD", response.get(0).getCategory());
		assertEquals("Admin user", response.get(0).getUserName());
		
		verify(userRepo).findByEmail("test@gmail.com");
		verify(expenseRepo).findByCategory("FOOD");
		
		verify(expenseRepo, never()).findByCategoryAndUserId(anyString(), anyInt());
	}

	@Test
	void getExpenseByTitle_WhenUserExistsAndRoleisUser() {
		
		mockAuthenticatedUser();
		UserEntity user = new UserEntity("Test user","test@gmail.com");
		user.setId(10);
		user.setRole("USER");
		
		ExpenseEntity expense = new ExpenseEntity("Groceries",455.0,"FOOD","Monthly Provisions");
		expense.setId(1);
		expense.setUser(user);
		
		when(expenseRepo.findByTitleAndUserId("Groceries", 10)).thenReturn(List.of(expense));
		when(userRepo.findByEmail("test@gmail.com")).thenReturn(Optional.of(user));
		
		List<ExpenseResponse> response = expenseService.getExpenseByTitle("Groceries");
		
		assertNotNull(response);
		assertEquals(1, response.size());
		assertEquals("Groceries", response.get(0).getTitle());
		assertEquals("Test user", response.get(0).getUserName());
		
		verify(userRepo).findByEmail("test@gmail.com");
		verify(expenseRepo).findByTitleAndUserId("Groceries", 10);
		
		verify(expenseRepo, never()).findByTitle(anyString());
	}
	
	@Test
	void getExpenseByTitle_WhenUserExistsAndRoleisAdmin() {
		
		mockAuthenticatedUser();
		UserEntity user = new UserEntity("Admin user","test@gmail.com");
		user.setId(10);
		user.setRole("ADMIN");
		
		ExpenseEntity expense = new ExpenseEntity("Groceries",455.0,"FOOD","Monthly Provisions");
		expense.setId(1);
		expense.setUser(user);
		
		when(expenseRepo.findByTitle("Groceries")).thenReturn(List.of(expense));
		when(userRepo.findByEmail("test@gmail.com")).thenReturn(Optional.of(user));
		
		List<ExpenseResponse> response = expenseService.getExpenseByTitle("Groceries");
		
		assertNotNull(response);
		assertEquals(1, response.size());
		assertEquals("Groceries", response.get(0).getTitle());
		assertEquals("Admin user", response.get(0).getUserName());
		
		verify(userRepo).findByEmail("test@gmail.com");
		verify(expenseRepo).findByTitle("Groceries");
		
		verify(expenseRepo, never()).findByTitleAndUserId(anyString(), anyInt());
	}
	
	@Test
	void getExpenseByCategoryAndTitle_WhenUserExistsAndRoleisUser() {
		
		mockAuthenticatedUser();
		UserEntity user = new UserEntity("Test user","test@gmail.com");
		user.setId(10);
		user.setRole("USER");
		
		ExpenseEntity expense = new ExpenseEntity("Groceries",455.0,"FOOD","Monthly Provisions");
		expense.setId(1);
		expense.setUser(user);
		
		when(expenseRepo.findByCategoryAndTitleAndUserId("FOOD", "Groceries", 10)).thenReturn(List.of(expense));
		when(userRepo.findByEmail("test@gmail.com")).thenReturn(Optional.of(user));
		
		List<ExpenseResponse> response = expenseService.getExpenseByCategoryAndTitle("FOOD", "Groceries");
		
		assertNotNull(response);
		assertEquals(1, response.size());
		assertEquals("FOOD", response.get(0).getCategory());
		assertEquals("Groceries", response.get(0).getTitle());
		assertEquals("Test user", response.get(0).getUserName());
		
		verify(userRepo).findByEmail("test@gmail.com");
		verify(expenseRepo).findByCategoryAndTitleAndUserId("FOOD", "Groceries", 10);
		
		verify(expenseRepo, never()).findByCategoryAndTitle(anyString(), anyString());
	}
	
	@Test
	void getExpenseByCategoryAndTitle_WhenUserExistsAndRoleisAdmin() {
		
		mockAuthenticatedUser();
		UserEntity user = new UserEntity("Admin user","test@gmail.com");
		user.setId(10);
		user.setRole("ADMIN");
		
		ExpenseEntity expense = new ExpenseEntity("Groceries",455.0,"FOOD","Monthly Provisions");
		expense.setId(1);
		expense.setUser(user);
		
		when(expenseRepo.findByCategoryAndTitle("FOOD", "Groceries")).thenReturn(List.of(expense));
		when(userRepo.findByEmail("test@gmail.com")).thenReturn(Optional.of(user));
		
		List<ExpenseResponse> response = expenseService.getExpenseByCategoryAndTitle("FOOD", "Groceries");
		
		assertNotNull(response);
		assertEquals(1, response.size());
		assertEquals("FOOD", response.get(0).getCategory());
		assertEquals("Groceries", response.get(0).getTitle());
		assertEquals("Admin user", response.get(0).getUserName());
		
		verify(userRepo).findByEmail("test@gmail.com");
		verify(expenseRepo).findByCategoryAndTitle("FOOD", "Groceries");
		
		verify(expenseRepo, never()).findByCategoryAndTitleAndUserId(anyString(), anyString(), anyInt());
	}
	
	@Test
	void getSortedExpenses_WhenUserExistsAndRoleIsUser() {
		
		mockAuthenticatedUser();
		
		UserEntity user = new UserEntity("Test user", "test@gmail.com");
		user.setId(10);
		user.setRole("USER");
		
		ExpenseEntity expense = new ExpenseEntity("Groceries",550.00,"FOOD","Provisions");
		expense.setId(1);
		expense.setUser(user);
		
		Sort sort = Sort.by("amount");
		
		when(userRepo.findByEmail("test@gmail.com")).thenReturn(Optional.of(user));
		when(expenseRepo.findByUserId(10, sort)).thenReturn(List.of(expense));
		
		List<ExpenseResponse> response = expenseService.getSortedExpenses("amount");
		
		assertNotNull(response);
		assertEquals(1, response.size());
		assertEquals("Groceries", response.get(0).getTitle());
		assertEquals("Test user", response.get(0).getUserName());
		
		verify(userRepo).findByEmail("test@gmail.com");
		verify(expenseRepo).findByUserId(10, sort);
		
		verify(expenseRepo, never()).findAll(any(Sort.class));
	}
	
	@Test
	void getSortedExpenses_WhenUserExistsAndRoleIsAdmin() {
		
		mockAuthenticatedUser();
		UserEntity user = new UserEntity("Admin user","test@gmail.com");
		user.setId(10);
		user.setRole("ADMIN");
		
		ExpenseEntity expense = new ExpenseEntity("Groceries", 562.00, "FOOD", "Provisions");
		expense.setId(1);
		expense.setUser(user);
		
		Sort sort = Sort.by("amount");
		
		when(userRepo.findByEmail("test@gmail.com")).thenReturn(Optional.of(user));
		when(expenseRepo.findAll(sort)).thenReturn(List.of(expense));
		
		List<ExpenseResponse> response = expenseService.getSortedExpenses("amount");
		
		assertNotNull(response);
		assertEquals(1, response.size());
		assertEquals("Groceries", response.get(0).getTitle());
		assertEquals("Admin user", response.get(0).getUserName());
		
		verify(userRepo).findByEmail("test@gmail.com");
		verify(expenseRepo).findAll(sort);
		
		verify(expenseRepo, never()).findByUserId(anyInt(), any(Sort.class));
	}
	
	@Test
	void getSortedExpensesDescending_WhenUserExistsAndRoleIsUser() {
		
		mockAuthenticatedUser();
		
		UserEntity user = new UserEntity("Test user", "test@gmail.com");
		user.setId(10);
		user.setRole("USER");
		
		ExpenseEntity expense = new ExpenseEntity("Groceries",550.00,"FOOD","Provisions");
		expense.setId(1);
		expense.setUser(user);
		
		Sort sort = Sort.by("amount").descending();
		
		when(userRepo.findByEmail("test@gmail.com")).thenReturn(Optional.of(user));
		when(expenseRepo.findByUserId(10, sort)).thenReturn(List.of(expense));
		
		List<ExpenseResponse> response = expenseService.getSortedExpensesDescending("amount");
		
		assertNotNull(response);
		assertEquals(1, response.size());
		assertEquals("Groceries", response.get(0).getTitle());
		assertEquals("Test user", response.get(0).getUserName());
		
		verify(userRepo).findByEmail("test@gmail.com");
		verify(expenseRepo).findByUserId(10, sort);
		
		verify(expenseRepo, never()).findAll(any(Sort.class));
	}
	
	@Test
	void getSortedExpensesDescending_WhenUserExistsAndRoleIsAdmin() {
		
		mockAuthenticatedUser();
		UserEntity user = new UserEntity("Admin user","test@gmail.com");
		user.setId(10);
		user.setRole("ADMIN");
		
		ExpenseEntity expense = new ExpenseEntity("Groceries", 562.00, "FOOD", "Provisions");
		expense.setId(1);
		expense.setUser(user);
		
		Sort sort = Sort.by("amount").descending();
		
		when(userRepo.findByEmail("test@gmail.com")).thenReturn(Optional.of(user));
		when(expenseRepo.findAll(sort)).thenReturn(List.of(expense));
		
		List<ExpenseResponse> response = expenseService.getSortedExpensesDescending("amount");
		
		assertNotNull(response);
		assertEquals(1, response.size());
		assertEquals("Groceries", response.get(0).getTitle());
		assertEquals("Admin user", response.get(0).getUserName());
		
		verify(userRepo).findByEmail("test@gmail.com");
		verify(expenseRepo).findAll(sort);
		
		verify(expenseRepo, never()).findByUserId(anyInt(), any(Sort.class));
	}
	
	@Test
	void getPaginatedAndSortedExpenses_WhenUserExistsAndRoleIsUser() {
		
		mockAuthenticatedUser();
		UserEntity user = new UserEntity("Test user", "test@gmail.com");
		user.setId(10);
		user.setRole("USER");
		
		ExpenseEntity expense = new ExpenseEntity("Groceries", 455.55,"FOOD","Provisions");
		expense.setId(1);
		expense.setUser(user);
		
		Sort sort = Sort.by("amount");
		
		Pageable pageable = PageRequest.of(0, 10, sort);
		
		Page<ExpenseEntity> page = new PageImpl<>(List.of(expense));
		
		when(userRepo.findByEmail("test@gmail.com")).thenReturn(Optional.of(user));
		when(expenseRepo.findByUserId(10, pageable)).thenReturn(page);
		
		List<ExpenseResponse> response = expenseService.getPaginatedAndSortedExpenses(0, 10, "amount");
		
		assertNotNull(response);
		assertEquals(1, response.size());
		assertEquals("Groceries", response.get(0).getTitle());
		assertEquals("Test user", response.get(0).getUserName());
		
		verify(userRepo).findByEmail("test@gmail.com");
		verify(expenseRepo).findByUserId(10, pageable);
		verify(expenseRepo, never()).findAll(any(Pageable.class));
	}
	
	@Test
	void getPaginatedAndSortedExpenses_WhenUserExistsAndRoleIsAdmin() {
		
		mockAuthenticatedUser();
		UserEntity user = new UserEntity("Admin user", "test@gmail.com");
		user.setId(10);
		user.setRole("ADMIN");
		
		ExpenseEntity expense = new ExpenseEntity("Groceries", 455.55,"FOOD","Provisions");
		expense.setId(1);
		expense.setUser(user);
		
		Sort sort = Sort.by("amount");
		
		Pageable pageable = PageRequest.of(0, 10, sort);
		
		Page<ExpenseEntity> page = new PageImpl<>(List.of(expense));
		
		when(userRepo.findByEmail("test@gmail.com")).thenReturn(Optional.of(user));
		when(expenseRepo.findAll(pageable)).thenReturn(page);
		
		List<ExpenseResponse> response = expenseService.getPaginatedAndSortedExpenses(0, 10, "amount");
		
		assertNotNull(response);
		assertEquals(1, response.size());
		assertEquals("Groceries", response.get(0).getTitle());
		assertEquals("Admin user", response.get(0).getUserName());
		
		
		verify(userRepo).findByEmail("test@gmail.com");
		verify(expenseRepo).findAll(pageable);
		verify(expenseRepo, never()).findByUserId(anyInt(), any(Pageable.class));
	}
	
	@Test
	void getExpensesByAmountGreaterThan_WhenUserExistsAndRoleIsUser(){
		
		mockAuthenticatedUser();
		UserEntity user = new UserEntity("Test user", "test@gmail.com");
		user.setId(10);
		user.setRole("USER");
		
		ExpenseEntity expense = new ExpenseEntity("Groceries",500.50,"FOOD","Provisions");
		expense.setId(1);
		expense.setUser(user);
		
		Page<ExpenseEntity> page = new PageImpl<>(List.of(expense));
		
		Sort sort = Sort.by("amount");
		
		Pageable pageable = PageRequest.of(0, 10, sort);
		
		when(userRepo.findByEmail("test@gmail.com")).thenReturn(Optional.of(user));
		when(expenseRepo.findByAmountGreaterThanAndUserId(500, 10, pageable)).thenReturn(page);
		
		List<ExpenseResponse> response = expenseService.getExpensesByAmountGreaterThan(0, 10, "amount", 500);

		assertNotNull(response);
		assertEquals(1, response.size());
		assertEquals("Groceries", response.get(0).getTitle());
		assertEquals("Test user", response.get(0).getUserName());
		
		verify(userRepo).findByEmail("test@gmail.com");
		verify(expenseRepo).findByAmountGreaterThanAndUserId(500, 10, pageable);
		
		verify(expenseRepo, never()).findByAmountGreaterThan(anyDouble(), any(Pageable.class));
		
	}
	
	@Test
	void getExpensesByAmountGreaterThan_WhenUserExistsAndRoleIsAdmin(){
		
		mockAuthenticatedUser();
		UserEntity user = new UserEntity("Admin user", "test@gmail.com");
		user.setId(10);
		user.setRole("ADMIN");
		
		ExpenseEntity expense = new ExpenseEntity("Groceries",500.50,"FOOD","Provisions");
		expense.setId(1);
		expense.setUser(user);
		
		Page<ExpenseEntity> page = new PageImpl<>(List.of(expense));
		
		Sort sort = Sort.by("amount");
		
		Pageable pageable = PageRequest.of(0, 10, sort);
		
		when(userRepo.findByEmail("test@gmail.com")).thenReturn(Optional.of(user));
		when(expenseRepo.findByAmountGreaterThan(500, pageable)).thenReturn(page);
		
		List<ExpenseResponse> response = expenseService.getExpensesByAmountGreaterThan(0, 10, "amount", 500);

		assertNotNull(response);
		assertEquals(1, response.size());
		assertEquals("Groceries", response.get(0).getTitle());
		assertEquals("Admin user", response.get(0).getUserName());
		
		verify(userRepo).findByEmail("test@gmail.com");
		verify(expenseRepo).findByAmountGreaterThan(500, pageable);
		
		verify(expenseRepo, never()).findByAmountGreaterThanAndUserId(anyDouble(), anyInt(), any(Pageable.class));
	}
	
	@Test
	void getExpensesByCategoryAndKeyword_WhenUserExistsAndRoleIsUser() {
		
		mockAuthenticatedUser();
		UserEntity user = new UserEntity("Test user","test@gmail.com");
		user.setId(10);
		user.setRole("USER");
		
		ExpenseEntity expense = new ExpenseEntity("Groceries",550,"FOOD","Provisions");
		expense.setId(1);
		expense.setUser(user);
		
		Page<ExpenseEntity> page = new PageImpl<>(List.of(expense));
		
		Pageable pageable = PageRequest.of(0, 10);
		
		when(userRepo.findByEmail("test@gmail.com")).thenReturn(Optional.of(user));
		when(expenseRepo.findExpensesByCategoryAndKeyword(10, "FOOD", "Groceries", pageable)).thenReturn(page);
		
		List<ExpenseResponse> response = expenseService.getExpensesByCategoryAndKeyword(0, 10, "FOOD", "Groceries");
		
		assertNotNull(response);
		assertEquals(1, response.size());
		assertEquals("Groceries", response.get(0).getTitle());
		assertEquals("Test user", response.get(0).getUserName());
		
		verify(userRepo).findByEmail("test@gmail.com");
		verify(expenseRepo).findExpensesByCategoryAndKeyword(10, "FOOD", "Groceries", pageable);
		verify(expenseRepo, never()).findExpensesByCategoryAndKeyword("FOOD", "Groceries", pageable);
	}
	
	@Test
	void getExpensesOverview_WhenUserExistsAndRoleIsAdmin() {
		
		mockAuthenticatedUser();
		UserEntity user = new UserEntity("Admin User","test@gmail.com");
		user.setId(10);
		user.setRole("ADMIN");
		
		when(userRepo.findByEmail("test@gmail.com")).thenReturn(Optional.of(user));
		when(expenseRepo.getTotalExpenses()).thenReturn(125550.99);
		when(expenseRepo.getAvgExpenses()).thenReturn(62775.495);
		when(expenseRepo.getHighestExpense()).thenReturn(125000.99);
		when(expenseRepo.getLowestExpense()).thenReturn(550.0);
		when(expenseRepo.getExpensesCount()).thenReturn(2L);
		
		Map<String, Object> response = expenseService.getExpensesOverview();
		
		assertNotNull(response);
		
		assertEquals(125550.99, (Double)response.get("Total Expenses"), 0.001);
		assertEquals(62775.50, (Double)response.get("Average Expenses"), 0.001);
		assertEquals(125000.99, (Double)response.get("Highest Expense"), 0.001);
		assertEquals(550.00, (Double)response.get("Lowest Expense"), 0.001);
		assertEquals(2L, response.get("Expenses Count"));
		
		verify(userRepo).findByEmail("test@gmail.com");
		verify(expenseRepo).getTotalExpenses();
		verify(expenseRepo).getAvgExpenses();
		verify(expenseRepo).getHighestExpense();
		verify(expenseRepo).getLowestExpense();
		verify(expenseRepo).getExpensesCount();
		
		verify(expenseRepo, never()).getTotalExpensesByUserId(anyInt());
		verify(expenseRepo, never()).getAvgExpensesByUserId(anyInt());
		verify(expenseRepo, never()).getHighestExpenseByUserId(anyInt());
		verify(expenseRepo, never()).getLowestExpenseByUserId(anyInt());
		verify(expenseRepo, never()).getExpensesCountByUserId(anyInt());
	}
	
	@Test
	void getExpensesOverview_WhenUserExistsAndRoleIsUser() {
		
		mockAuthenticatedUser();
		UserEntity user = new UserEntity("Test User","test@gmail.com");
		user.setId(10);
		user.setRole("USER");
		
		when(userRepo.findByEmail("test@gmail.com")).thenReturn(Optional.of(user));
		when(expenseRepo.getTotalExpensesByUserId(10)).thenReturn(10005.95);
		when(expenseRepo.getAvgExpensesByUserId(10)).thenReturn(5002.975);
		when(expenseRepo.getHighestExpenseByUserId(10)).thenReturn(9995.95);
		when(expenseRepo.getLowestExpenseByUserId(10)).thenReturn(10.0);
		when(expenseRepo.getExpensesCountByUserId(10)).thenReturn(2L);
		
		Map<String, Object> response = expenseService.getExpensesOverview();
		
		assertNotNull(response);
		
		assertEquals(10005.95, (Double)response.get("Total Expenses"), 0.001);
		assertEquals(5002.98, (Double)response.get("Average Expenses"), 0.001);
		assertEquals(9995.95, (Double)response.get("Highest Expense"), 0.001);
		assertEquals(10.00, (Double)response.get("Lowest Expense"), 0.001);
		assertEquals(2L, response.get("Expenses Count"));
		
		verify(userRepo).findByEmail("test@gmail.com");
		verify(expenseRepo).getTotalExpensesByUserId(10);
		verify(expenseRepo).getAvgExpensesByUserId(10);
		verify(expenseRepo).getHighestExpenseByUserId(10);
		verify(expenseRepo).getLowestExpenseByUserId(10);
		verify(expenseRepo).getExpensesCountByUserId(10);
		
		verify(expenseRepo, never()).getTotalExpenses();
		verify(expenseRepo, never()).getAvgExpenses();
		verify(expenseRepo, never()).getHighestExpense();
		verify(expenseRepo, never()).getLowestExpense();
		verify(expenseRepo, never()).getExpensesCount();
	}
	
	@Test
	void getExpensesOverview_WhenUserHasNoExpenses() {

	    mockAuthenticatedUser();

	    UserEntity user = new UserEntity("Test User", "test@gmail.com");
	    user.setId(10);
	    user.setRole("USER");

	    when(userRepo.findByEmail("test@gmail.com"))
	            .thenReturn(Optional.of(user));

	    when(expenseRepo.getTotalExpensesByUserId(10)).thenReturn(null);
	    when(expenseRepo.getAvgExpensesByUserId(10)).thenReturn(null);
	    when(expenseRepo.getHighestExpenseByUserId(10)).thenReturn(null);
	    when(expenseRepo.getLowestExpenseByUserId(10)).thenReturn(null);
	    when(expenseRepo.getExpensesCountByUserId(10)).thenReturn(0L);

	    Map<String, Object> response = expenseService.getExpensesOverview();

	    assertNotNull(response);
	    assertEquals(0.0, (Double) response.get("Total Expenses"), 0.001);
	    assertEquals(0.0, (Double) response.get("Average Expenses"), 0.001);
	    assertEquals(0.0, (Double) response.get("Highest Expense"), 0.001);
	    assertEquals(0.0, (Double) response.get("Lowest Expense"), 0.001);
	    assertEquals(0L, response.get("Expenses Count"));

	    verify(expenseRepo).getTotalExpensesByUserId(10);
	    verify(expenseRepo).getAvgExpensesByUserId(10);
	    verify(expenseRepo).getHighestExpenseByUserId(10);
	    verify(expenseRepo).getLowestExpenseByUserId(10);
	    verify(expenseRepo).getExpensesCountByUserId(10);
	}
	
	@Test
	void getCategorySummaryAboveAmount_WhenUserExistsAndRoleIsUser() {
		
		mockAuthenticatedUser();
		UserEntity user = new UserEntity("Test User","test@gmail.com");
		user.setId(10);
		user.setRole("USER");
		
		ExpenseEntity expense = new ExpenseEntity("Groceries",550,"FOOD","Provisions");
		expense.setId(1);
		expense.setUser(user);
		
		CategoryExpenseSummary summary = new CategoryExpenseSummary("FOOD", 550.0);
		
		when(userRepo.findByEmail("test@gmail.com")).thenReturn(Optional.of(user));
		when(expenseRepo.getCategorySummaryAboveAmount(10, 550.0)).thenReturn(List.of(summary));
		
		List<CategoryExpenseSummary> response = expenseService.getCategorySummaryAboveAmount(550.0);
		
		assertNotNull(response);
		assertEquals(1, response.size());
		assertEquals("FOOD", response.get(0).getCategory());
		assertEquals(550.0, response.get(0).getAmount());
		
		verify(userRepo).findByEmail("test@gmail.com");
		verify(expenseRepo).getCategorySummaryAboveAmount(10, 550.0);
		
		verify(expenseRepo, never()).getCategorySummaryAboveAmount(anyDouble());
	}
	
	@Test
	void getDynamicSortedExpenses_WhenUserExistsAndRoleIsAdmin() {
	
		mockAuthenticatedUser();
		UserEntity user = new UserEntity("Admin user","test@gmail.com");
		user.setId(10);
		user.setRole("ADMIN");
		
		ExpenseResponse expenseResponse = new ExpenseResponse(1, "Groceries", 655.5, "FOOD", "Provisions", "Admin user");
		
		Sort sort = Sort.by("amount").descending();
		
		Pageable pageable = PageRequest.of(0, 10, sort);
		
		Page<ExpenseResponse> page = new PageImpl<>(List.of(expenseResponse));
		
		when(userRepo.findByEmail("test@gmail.com")).thenReturn(Optional.of(user));
		when(expenseRepo.getDynamicSortedExpenses(pageable)).thenReturn(page);
		
		List<ExpenseResponse> response = expenseService.getDynamicSortedExpenses(0, 10, "amount", "desc");
		
		assertNotNull(response);
		assertEquals(1, response.size());
		assertEquals("Groceries", response.get(0).getTitle());
		assertEquals("Admin user", response.get(0).getUserName());
		
		verify(userRepo).findByEmail("test@gmail.com");
		verify(expenseRepo).getDynamicSortedExpenses(pageable);
		
		verify(expenseRepo, never()).getDynamicSortedExpenses(anyInt(), any(Pageable.class));
	}
	
	@AfterEach
	void tearDown() {
		SecurityContextHolder.clearContext();
	}
	
}
