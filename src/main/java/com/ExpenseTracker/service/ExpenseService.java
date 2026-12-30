package com.ExpenseTracker.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.ExpenseTracker.dto.CategoryExpenseSummary;
import com.ExpenseTracker.dto.ExpenseUserResponse;
import com.ExpenseTracker.dto.UserDetailsResponse;
import com.ExpenseTracker.dto.ExpenseRequest;
import com.ExpenseTracker.dto.ExpenseResponse;
import com.ExpenseTracker.entity.ExpenseEntity;
import com.ExpenseTracker.entity.UserEntity;
import com.ExpenseTracker.exceptions.AccessDeniedException;
import com.ExpenseTracker.exceptions.ExpenseNotFoundException;
import com.ExpenseTracker.exceptions.InvalidRequestException;
import com.ExpenseTracker.exceptions.UserNotFoundException;
import com.ExpenseTracker.repository.ExpenseRepository;
import com.ExpenseTracker.repository.UserRepository;

@Service
public class ExpenseService {

	private final ExpenseRepository repository;
	
	private final UserRepository userRepository;
	
	public ExpenseService(ExpenseRepository repository, UserRepository userRepository) {
		this.repository = repository;
		this.userRepository = userRepository;
	}
	
	private static final Logger logger = LoggerFactory.getLogger(ExpenseService.class);
	
	private static final List<String> ALLOWED_SORT_FIELDS = List.of("id", "title", "amount", "category", "description");
	private static final int MAX_PAGE_SIZE = 100;

	private Sort buildSort(String sortBy) {
	    if (sortBy == null || !ALLOWED_SORT_FIELDS.contains(sortBy)) {
	        throw new InvalidRequestException("Invalid sortBy. Allowed values: " + ALLOWED_SORT_FIELDS);
	    }
	    return Sort.by(sortBy);
	}

	private Pageable buildPageable(int page, int size, Sort sort) {
	    if (page < 0) throw new InvalidRequestException("page must be 0 or greater");
	    if (size < 1 || size > MAX_PAGE_SIZE) throw new InvalidRequestException("size must be between 1 and " + MAX_PAGE_SIZE);
	    return PageRequest.of(page, size, sort);
	}
	
	//helper method for handling null-pointer exception due to no relationship between user and expense early on(legacy DB records)
	private ExpenseResponse mapToResponse(ExpenseEntity expense) {
		
		String userName = null;
		
		if(expense.getUser() != null) {
			userName = expense.getUser().getName();
		}
		
		return new ExpenseResponse(expense.getId(), expense.getTitle(), expense.getAmount(), expense.getCategory(), expense.getDescription(), userName);
	}
	
	//helper method to get current user
	private UserEntity getCurrentUser() {
		
		String email = SecurityContextHolder.getContext().getAuthentication().getName();
		
		UserEntity user = userRepository.findByEmail(email).orElseThrow(
				() -> new UserNotFoundException("User not found"));
		
		return user;
	}
	
	//helper method to validate ownership
	private void validateOwnership(ExpenseEntity expense, UserEntity currentUser) {
		
		if(expense.getUser() == null || expense.getUser().getId() != currentUser.getId()) {
			
			logger.warn(
					"User {} was denied access to expense {}",
					currentUser.getId(),
					expense.getId()
					);
			
			throw new AccessDeniedException("You are not allowed to access this expense!!");
		}
	}
	
	//SERVICE METHODS
	public ExpenseResponse addExpense(ExpenseRequest request) {
		
		ExpenseEntity expense = new ExpenseEntity(request.getTitle(), request.getAmount(), request.getCategory(), request.getDescription());
		
		//using helper method to assign user from SecurityContextHolder which stores the logged in user details
		UserEntity user = getCurrentUser();
		expense.setUser(user);
		
		repository.save(expense);

		logger.info(
		    "Expense created successfully for user {}",
		    user.getId()
		);

		return mapToResponse(expense);
	}
	
	public List<ExpenseResponse> getAllExpenses(int page, int size) {
		
		UserEntity currentUser = getCurrentUser();

		Pageable pageable = buildPageable(page, size, Sort.unsorted());

	    Page<ExpenseEntity> pageResult;

	    if (currentUser.getRole().equalsIgnoreCase("ADMIN")) {
	        pageResult = repository.findAll(pageable);
	    } else {
	        pageResult = repository.findByUserId(currentUser.getId(), pageable);
	    }

	    logger.info("Expenses fetched successfully for user {}", currentUser.getId());

	    return pageResult.getContent().stream()
	            .map(expense -> mapToResponse(expense)).toList();
	}
	
	public UserDetailsResponse getExpensesByUser() {
		
		UserEntity user = getCurrentUser();

	    List<ExpenseResponse> expenses =
	        repository.findByUserId(user.getId(), Sort.by("id"))
	            .stream()
	            .map(expense -> mapToResponse(expense))
	            .toList();
	    
	    return new UserDetailsResponse(
	    		user.getId(),
	    		user.getName(),
	    		user.getEmail(),
	    		expenses
	    		);
		}
	
	public ExpenseResponse getExpenseById(int id) {
		
		ExpenseEntity expense = repository.findById(id).orElseThrow(() -> {
			return new ExpenseNotFoundException("Expense not found");
		});
		
		UserEntity currentUser = getCurrentUser();

		if (!currentUser.getRole().equalsIgnoreCase("ADMIN")) {
		    validateOwnership(expense, currentUser);
		}

		return mapToResponse(expense);
	}

	public ExpenseResponse updateExpenseById(int id, ExpenseRequest request) {
		
		ExpenseEntity expense = repository.findById(id).orElseThrow(() -> {
			return new ExpenseNotFoundException("Expense not found");
		});
		

		UserEntity currentUser =  getCurrentUser();
		
		validateOwnership(expense, currentUser);
		
		expense.setTitle(request.getTitle());
		expense.setAmount(request.getAmount());
		expense.setCategory(request.getCategory());
		expense.setDescription(request.getDescription());
		expense.setUser(currentUser);
		
		repository.save(expense);

		logger.info(
		    "Expense {} updated successfully by user {}",
		    expense.getId(),
		    currentUser.getId()
		);

		return mapToResponse(expense);
	}

	public ExpenseResponse deleteExpenseById(int id) {
		
		ExpenseEntity expense = repository.findById(id).orElseThrow(() -> {
			return new ExpenseNotFoundException("Expense not found");
		});
		
		UserEntity currentUser =  getCurrentUser();
		
		validateOwnership(expense, currentUser);
				
		repository.delete(expense);

		logger.info(
		        "Expense {} deleted successfully by user {}",
		        expense.getId(),
		        currentUser.getId()
		);

		return mapToResponse(expense);
	}

	public List<ExpenseResponse> getExpensesByCategory(String category) {
		
		UserEntity currentUser = getCurrentUser();
		
		if(currentUser.getRole().equalsIgnoreCase("ADMIN")){
			return repository.findByCategory(category)
					.stream().map(expense -> mapToResponse(expense)).toList();
		}
		else {
			return repository.findByCategoryAndUserId(category, currentUser.getId())
					.stream().map(expense -> mapToResponse(expense)).toList();
		}
	}
	
	public List<ExpenseResponse> getExpenseByTitle(String title) {
		
		UserEntity currentUser = getCurrentUser();
		
		if(currentUser.getRole().equalsIgnoreCase("ADMIN")) {
			return repository.findByTitle(title)
					.stream().map(expense -> mapToResponse(expense)).toList();
		}
		else {
			return repository.findByTitleAndUserId(title, currentUser.getId())
					.stream().map(expense -> mapToResponse(expense)).toList();
		}
	}

	public List<ExpenseResponse> getExpenseByCategoryAndTitle(String category, String title) {
		
		UserEntity currentUser = getCurrentUser();
		
		if(currentUser.getRole().equalsIgnoreCase("ADMIN")) {
			return repository.findByCategoryAndTitle(category, title)
					.stream().map(expense -> mapToResponse(expense)).toList();
		}
		else {
			return repository.findByCategoryAndTitleAndUserId(category, title, currentUser.getId())
					.stream().map(expense -> mapToResponse(expense)).toList();
		}
	}

	public List<ExpenseResponse> getSortedExpenses(String sortBy) {
		
		UserEntity currentUser = getCurrentUser();
		
		Sort sort = buildSort(sortBy);
		
		if(currentUser.getRole().equalsIgnoreCase("ADMIN")) {
			return repository.findAll(sort).stream()
					.map(expense -> mapToResponse(expense)).toList();
		}
		else {
			return repository.findByUserId(currentUser.getId(),sort)
					.stream().map(expense -> mapToResponse(expense)).toList();
		}
	}

	public List<ExpenseResponse> getSortedExpensesDescending(String sortBy) {
		
		UserEntity currentUser = getCurrentUser();
		
		Sort sort = buildSort(sortBy).descending();
		
		if(currentUser.getRole().equalsIgnoreCase("ADMIN")) {
			return repository.findAll(sort).stream()
					.map(expense -> mapToResponse(expense)).toList();
		}
		else {
			return repository.findByUserId(currentUser.getId(),sort)
					.stream().map(expense -> mapToResponse(expense)).toList();
		}
	}

	public List<ExpenseResponse> getPaginatedAndSortedExpenses(int page, int size, String sortBy) {
		
		UserEntity currentUser = getCurrentUser();
		
		Pageable pageable  = buildPageable(page, size, buildSort(sortBy));
		
		if(currentUser.getRole().equalsIgnoreCase("ADMIN")) {
			return repository.findAll(pageable).stream()
					.map(expense -> mapToResponse(expense)).toList();
		}
		else {
			return repository.findByUserId(currentUser.getId() ,pageable)
					.stream().map(expense -> mapToResponse(expense)).toList();
		}	
	}

	public List<ExpenseResponse> getPaginatedAndSortedExpensesDesc(int page, int size, String sortBy) {
		
		UserEntity currentUser = getCurrentUser();
		
		Pageable pageable = buildPageable(page, size, buildSort(sortBy).descending());
		
		Page<ExpenseEntity> pageResult = null;
		
		if(currentUser.getRole().equalsIgnoreCase("ADMIN")) {
			pageResult = repository.findAll(pageable);
		}
		else {
			pageResult = repository.findByUserId(currentUser.getId(), pageable);
		}
		
		return pageResult.getContent().stream().map(expense -> mapToResponse(expense)).toList();
	}

	public List<ExpenseResponse> getExpensesByCategory(String category, int page, int size, String sortBy) {
		
		UserEntity currentUser = getCurrentUser();
		
		Pageable pageable = buildPageable(page, size, buildSort(sortBy));
		
		Page<ExpenseEntity> pageResult = null;
		
		if(currentUser.getRole().equalsIgnoreCase("ADMIN")) {
			pageResult = repository.findByCategory(category, pageable);
		}
		else {
			pageResult = repository.findByCategoryAndUserId(category, currentUser.getId() ,pageable);
		}
		
		return pageResult.getContent().stream().map(expense -> mapToResponse(expense)).toList();
	}

	public List<ExpenseResponse> getExpensesContainingKeyword(int page, int size, String sortBy, String keyword) {
		
		UserEntity currentUser = getCurrentUser();

		Pageable pageable = buildPageable(page, size, buildSort(sortBy));
		
		
		Page<ExpenseEntity> pageResult = null;
		
		if(currentUser.getRole().equalsIgnoreCase("ADMIN")) {
			pageResult = repository.findByTitleContainingIgnoreCase(keyword, pageable);
		}
		else {
			pageResult = repository.findByTitleContainingIgnoreCaseAndUserId(keyword, currentUser.getId(), pageable);
		}
		
		return pageResult.getContent().stream().map(expense -> mapToResponse(expense)).toList();
	}

	public List<ExpenseResponse> getExpensesByAmountGreaterThan(int page, int size, String sortBy, double amount) {
		
		UserEntity currentUser = getCurrentUser();

		Pageable pageable = buildPageable(page, size, buildSort(sortBy));
		
		Page<ExpenseEntity> pageResult = null;
		
		if(currentUser.getRole().equalsIgnoreCase("ADMIN")) {
			pageResult = repository.findByAmountGreaterThan(amount, pageable);
		}
		else {
			pageResult = repository.findByAmountGreaterThanAndUserId(amount, currentUser.getId(), pageable);			
		}
		
		return pageResult.getContent().stream().map(expense -> mapToResponse(expense)).toList();
	}

	public List<ExpenseResponse> getExpensesByAmountBetween(int page, int size, String sortBy, double minAmount,
			double maxAmount) {
		
		UserEntity currentUser = getCurrentUser();
		
		Pageable pageable = buildPageable(page, size, buildSort(sortBy));
		
		Page<ExpenseEntity> pageResult = null;
		
		if(currentUser.getRole().equalsIgnoreCase("ADMIN")) {
			pageResult = repository.findByAmountBetween(minAmount, maxAmount, pageable);
		}
		else {
			pageResult = repository.findByAmountBetweenAndUserId(minAmount, maxAmount,currentUser.getId(), pageable);
		}
		
		return pageResult.getContent().stream().map(expense -> mapToResponse(expense)).toList();
	}

	public List<ExpenseResponse> getExpensesByCategoryAndKeyword(int page, int size, String category, String keyword) {
		
		UserEntity currentUser = getCurrentUser();

		Pageable pageable = buildPageable(page, size, Sort.unsorted());
		
		Page<ExpenseEntity> pageResult = null;
		
		if(currentUser.getRole().equalsIgnoreCase("ADMIN")) {
			pageResult = repository.findExpensesByCategoryAndKeyword(category, keyword, pageable);
		}
		else {
			pageResult = repository.findExpensesByCategoryAndKeyword(currentUser.getId(), category, keyword, pageable);
		}
		
		return pageResult.getContent().stream().map(expense -> mapToResponse(expense)).toList();
	}

	public List<ExpenseResponse> getExpensesByAmountAndKeyword(int page, int size, double amount, String keyword) {

		UserEntity currentUser = getCurrentUser();

		Pageable pageable = buildPageable(page, size, Sort.unsorted());
		
		Page<ExpenseEntity> pageResult = null;
		
		if(currentUser.getRole().equalsIgnoreCase("ADMIN")) {
			pageResult = repository.findByAmountAndKeyword(amount, keyword, pageable);
		}
		else {
			pageResult = repository.findByAmountAndKeywordAndUserId(currentUser.getId(), amount, keyword, pageable);
		}
		
		return pageResult.getContent().stream().map(expense -> mapToResponse(expense)).toList();
	}
	
	//Aggregate Queries
	
	public Double getTotalExpensesByCategory(String category) {

	    UserEntity currentUser = getCurrentUser();

	    Double total;

	    if (currentUser.getRole().equalsIgnoreCase("ADMIN")) {
	        total = repository.getTotalAmountByCategory(category);
	    } else {
	        total = repository.getTotalAmountByCategoryAndUserId(
	                currentUser.getId(), category);
	    }

	    return total == null ? 0.0 : total;
	}

	public Map<String, Object> getExpensesOverview() {
	
		UserEntity currentUser = getCurrentUser();
		
		Double totalExpense;
	    Double avgExpenses;
	    Double maxExpense;
	    Double minExpense;
	    Long expenseCount;
		
	    if(currentUser.getRole().equalsIgnoreCase("ADMIN")) {
	    	
	    	totalExpense = repository.getTotalExpenses();
		    avgExpenses = repository.getAvgExpenses();
		    maxExpense = repository.getHighestExpense();
		    minExpense = repository.getLowestExpense();
		    expenseCount = repository.getExpensesCount();
	    }
	    else {
	    	
			Integer userId = currentUser.getId();

			totalExpense = repository.getTotalExpensesByUserId(userId);
		    avgExpenses = repository.getAvgExpensesByUserId(userId);
		    maxExpense = repository.getHighestExpenseByUserId(userId);
		    minExpense = repository.getLowestExpenseByUserId(userId);
		    expenseCount = repository.getExpensesCountByUserId(userId);
	    }
	    
	    totalExpense = totalExpense == null ? 0.0 : totalExpense;
	    avgExpenses = avgExpenses == null ? 0.0 : avgExpenses;
	    maxExpense = maxExpense == null ? 0.0 : maxExpense;
	    minExpense = minExpense == null ? 0.0 : minExpense;
	    
	    totalExpense = Math.round(totalExpense * 100.0) / 100.0;
	    avgExpenses = Math.round(avgExpenses * 100.0) / 100.0;
	    maxExpense = Math.round(maxExpense * 100.0) / 100.0;
	    minExpense = Math.round(minExpense * 100.0) / 100.0;
		
		Map<String, Object> expensesOverview = new HashMap<>();
		
		expensesOverview.put("Total Expenses", totalExpense);
		expensesOverview.put("Average Expenses", avgExpenses);
		expensesOverview.put("Highest Expense", maxExpense);
		expensesOverview.put("Lowest Expense", minExpense);
		expensesOverview.put("Expenses Count", expenseCount);
		
		return expensesOverview;
	}

	public List<ExpenseUserResponse> getExpensesAndUser(int page, int size, String sortBy) {
		
		UserEntity currentUser = getCurrentUser();
		
		Pageable pageable = buildPageable(page, size, buildSort(sortBy));
		
		Page<ExpenseUserResponse> pageResult = null;
		
		if(currentUser.getRole().equalsIgnoreCase("ADMIN")) {
			pageResult = repository.getAllExpensesAndUsers(pageable);
		}
		else {
			pageResult = repository.getExpensesAndUsersByUserId(currentUser.getId(), pageable);
		}

		return pageResult.getContent();
	}

	public List<CategoryExpenseSummary> getCategorySummaryAboveAmount(Double amount) {
		
		UserEntity currentUser = getCurrentUser();
		
		if(currentUser.getRole().equalsIgnoreCase("ADMIN")) {
			return repository.getCategorySummaryAboveAmount(amount);
		}
		else {
			return repository.getCategorySummaryAboveAmount(currentUser.getId(), amount);
		}
	}

	public List<ExpenseResponse> getDynamicSortedExpenses(int page, int size, String sortBy, String direction) {

		UserEntity currentUser = getCurrentUser();
		
		if (direction == null ||
		        (!direction.equalsIgnoreCase("asc") &&
		         !direction.equalsIgnoreCase("desc"))) {
		    throw new InvalidRequestException("Direction must be asc or desc");
		}

		Sort sort = direction.equalsIgnoreCase("desc")
		        ? buildSort(sortBy).descending()
		        : buildSort(sortBy).ascending();
		
		Pageable pageable = buildPageable(page, size, sort);
		
		Page<ExpenseResponse> pageResult = null;
		
		if(currentUser.getRole().equalsIgnoreCase("ADMIN")) {
			pageResult = repository.getDynamicSortedExpenses(pageable);
		}
		else {
			pageResult = repository.getDynamicSortedExpenses(currentUser.getId(), pageable);
		}
		
		return pageResult.getContent();
	}

}
