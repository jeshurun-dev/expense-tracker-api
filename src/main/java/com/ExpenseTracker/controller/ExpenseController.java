package com.ExpenseTracker.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ExpenseTracker.dto.ApiResponse;
import com.ExpenseTracker.dto.CategoryExpenseSummary;
import com.ExpenseTracker.dto.ExpenseUserResponse;
import com.ExpenseTracker.dto.UserDetailsResponse;
import com.ExpenseTracker.dto.ExpenseRequest;
import com.ExpenseTracker.dto.ExpenseResponse;
import com.ExpenseTracker.service.ExpenseService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(
		name ="Expenses",
		description = "Expense Management APIs")
@RestController
@RequestMapping("/expense")
public class ExpenseController {

	private final ExpenseService service;
	
	public ExpenseController(ExpenseService service) {
		this.service = service;
	}
	
	@Operation(
		    summary = "Add a new expense",
		    description = "Creates an expense for the currently authenticated user. Both USER and ADMIN can add their own expenses."
		)
	@PostMapping("/add-expense")
	public ResponseEntity<ApiResponse<ExpenseResponse>> addExpense(@Valid @RequestBody ExpenseRequest request){
		
		ExpenseResponse response = service.addExpense(request);
		
		ApiResponse<ExpenseResponse> apiResponse = new ApiResponse<ExpenseResponse>(true, "Expense added successfully", response);
		
		return ResponseEntity.status(HttpStatus.CREATED).body(apiResponse);
	}
	
	@Operation(
		    summary = "Get all expenses",
		    description = "Retrieves paginated expenses. USER can view only their own expenses, while ADMIN can view expenses belonging to all users."
		)
	@GetMapping("/all-expenses")
	public ResponseEntity<ApiResponse<List<ExpenseResponse>>> getAllExpenses(@RequestParam int page, @RequestParam int size){
		
		List<ExpenseResponse> expenses = service.getAllExpenses(page, size);
		
		ApiResponse<List<ExpenseResponse>> apiResponse = new ApiResponse<List<ExpenseResponse>>(true, "Expenses fetched successfully", expenses);
		
		return ResponseEntity.ok(apiResponse);
	}
	
	@Operation(
		    summary = "Get an expense by ID",
		    description = "Retrieves an expense by its ID. USER can access only their own expenses, while ADMIN can access any expense."
		)
	@GetMapping("/{id}")
	public ResponseEntity<ApiResponse<ExpenseResponse>> getExpenseById(@PathVariable int id){
		
		ExpenseResponse response = service.getExpenseById(id);
		
		ApiResponse<ExpenseResponse> apiResponse = new ApiResponse<ExpenseResponse>(true, "Expense fetched successfully", response);
		
		return ResponseEntity.ok(apiResponse);
	}
	
	@Operation(
		    summary = "Update an expense",
		    description = "Updates an existing expense. Both USER and ADMIN can update only expenses they own."
		)
	@PutMapping("/{id}")
	public ResponseEntity<ApiResponse<ExpenseResponse>> updateExpenseById(@PathVariable int id, @Valid @RequestBody ExpenseRequest request){
		
		ExpenseResponse response = service.updateExpenseById(id, request);
		
		ApiResponse<ExpenseResponse> apiResponse = new ApiResponse<ExpenseResponse>(true, "Expense updated successfully", response);
		
		return ResponseEntity.ok(apiResponse);
	}
	
	@Operation(
		    summary = "Delete an expense",
		    description = "Deletes an existing expense. Both USER and ADMIN can delete only expenses they own."
		)
	@DeleteMapping("/{id}")
	public ResponseEntity<ApiResponse<ExpenseResponse>> deleteExpenseById(@PathVariable int id){
		
		ExpenseResponse response = service.deleteExpenseById(id);
		
		ApiResponse<ExpenseResponse> apiResponse = new ApiResponse<ExpenseResponse>(true, "Expense deleted successfully", response);
		
		return ResponseEntity.ok(apiResponse);
	}
	
	@Operation(
		    summary = "Get current user's expenses",
		    description = "Retrieves the authenticated user's details and their expenses. ADMIN also receives only their own expenses through this endpoint."
		)
	@GetMapping("/my-expenses")
	public ResponseEntity<ApiResponse<UserDetailsResponse>> getExpensesByUser() {

		UserDetailsResponse user = service.getExpensesByUser();
		
	    ApiResponse<UserDetailsResponse> apiResponse = new ApiResponse<UserDetailsResponse>(true, "User fetched successfully", user);
	    
	    return ResponseEntity.status(HttpStatus.OK).body(apiResponse);
	}
	
	@Operation(
		    summary = "Get expenses by category",
		    description = "USER can retrieve only their own expenses, while ADMIN can retrieve expenses belonging to all users.")
	@GetMapping("/category/{category}")
	public ResponseEntity<ApiResponse<List<ExpenseResponse>>> getExpensesByCategory(@PathVariable String category){
		
		List<ExpenseResponse> response = service.getExpensesByCategory(category);
		
		ApiResponse<List<ExpenseResponse>> apiResponse = new ApiResponse<List<ExpenseResponse>>(true, "Expenses by category", response);
		
		return ResponseEntity.ok(apiResponse);
	}
	
	@Operation(
		    summary = "Get expenses by title",
		    description = "USER can retrieve only their own expenses, while ADMIN can retrieve expenses belonging to all users.")
	@GetMapping("/title/{title}")
	public ResponseEntity<ApiResponse<List<ExpenseResponse>>> getExpenseByTitle(@PathVariable String title){
		
		List<ExpenseResponse> response = service.getExpenseByTitle(title);
		
		ApiResponse<List<ExpenseResponse>> apiResponse = new ApiResponse<List<ExpenseResponse>>(true, "Expenses by title", response);
		
		return ResponseEntity.ok(apiResponse);
 	}
	
	@Operation(
		    summary = "Get expenses by category and title",
		    description = "USER can retrieve only their own expenses, while ADMIN can retrieve expenses belonging to all users.")
	@GetMapping("/category/{category}/title/{title}")
	public ResponseEntity<ApiResponse<List<ExpenseResponse>>> getExpenseByCategoryAndTitle(@PathVariable String category, @PathVariable String title){
		
		List<ExpenseResponse> response = service.getExpenseByCategoryAndTitle(category, title);
		
		ApiResponse<List<ExpenseResponse>> apiResponse = new ApiResponse<List<ExpenseResponse>>(true, "Expenses fetched successfully", response);
		
		return ResponseEntity.ok(apiResponse);
	}
	
	@Operation(
		    summary = "Get expenses sorted in ascending order",
		    description = "USER can retrieve only their own expenses, while ADMIN can retrieve expenses belonging to all users.")
	@GetMapping("/sorted")
	public ResponseEntity<ApiResponse<List<ExpenseResponse>>> getSortedExpenses(@RequestParam String sortBy){
		
		List<ExpenseResponse> response = service.getSortedExpenses(sortBy);
		
		ApiResponse<List<ExpenseResponse>> apiResponse = new ApiResponse<List<ExpenseResponse>>(true, "Expenses sorted ascending and fetched successfully", response);

		return ResponseEntity.ok(apiResponse);
	}
	
	@Operation(
		    summary = "Get expenses sorted in descending order",
		    description = "USER can retrieve only their own expenses, while ADMIN can retrieve expenses belonging to all users.")
	@GetMapping("/sortedDesc")
	public ResponseEntity<ApiResponse<List<ExpenseResponse>>> getSortedExpensesDescending(@RequestParam String sortBy){
		
		List<ExpenseResponse> response = service.getSortedExpensesDescending(sortBy);
		
		ApiResponse<List<ExpenseResponse>> apiResponse = new ApiResponse<List<ExpenseResponse>>(true, "Expenses sorted descending and fetched successfully", response);
		
		return ResponseEntity.ok(apiResponse);
	}
	
	@Operation(
		    summary = "Get paginated expenses sorted in ascending order",
		    description = "USER can retrieve only their own expenses, while ADMIN can retrieve expenses belonging to all users.")
	@GetMapping("/paginated&sorted")
	public ResponseEntity<ApiResponse<List<ExpenseResponse>>> getPaginatedAndSortedExpenses(@RequestParam int page, @RequestParam int size, @RequestParam String sortBy){
		
		List<ExpenseResponse> response = service.getPaginatedAndSortedExpenses(page, size, sortBy);
		
		ApiResponse<List<ExpenseResponse>> apiResponse = new ApiResponse<List<ExpenseResponse>>(true, "Expenses sorted ascending and fetched successfully", response);

		return ResponseEntity.ok(apiResponse);
	}
	
	@Operation(
		    summary = "Get paginated expenses sorted in descending order",
		    description = "USER can retrieve only their own expenses, while ADMIN can retrieve expenses belonging to all users.")
	@GetMapping("/paginated&sortedDesc")
	public ResponseEntity<ApiResponse<List<ExpenseResponse>>> getPaginatedAndSortedExpensesDesc(@RequestParam int page, @RequestParam int size, @RequestParam String sortBy){
		
		List<ExpenseResponse> response = service.getPaginatedAndSortedExpensesDesc(page, size, sortBy);
		
		ApiResponse<List<ExpenseResponse>> apiResponse = new ApiResponse<List<ExpenseResponse>>(true, "Expenses sorted descending and fetched successfully", response);
		
		return ResponseEntity.ok(apiResponse);
	}
	
	@Operation(
		    summary = "Filter expenses by category with pagination and sorting",
		    description = "USER can retrieve only their own expenses, while ADMIN can retrieve expenses belonging to all users.")
	@GetMapping("/filter")
	public ResponseEntity<ApiResponse<List<ExpenseResponse>>> getExpensesByCategory(@RequestParam String category, @RequestParam int page, @RequestParam int size, @RequestParam String sortBy){
		
		List<ExpenseResponse> response = service.getExpensesByCategory(category, page, size, sortBy);
		
		ApiResponse<List<ExpenseResponse>> apiResponse = new ApiResponse<List<ExpenseResponse>>(true, "Expenses filtered by category", response);
		
		return ResponseEntity.ok(apiResponse);
	}
	
	@Operation(
		    summary = "Search expenses by keyword",
		    description = "USER can retrieve only their own expenses, while ADMIN can retrieve expenses belonging to all users.")
	@GetMapping("/search")
	public ResponseEntity<ApiResponse<List<ExpenseResponse>>> getExpensesContainingKeyword(@RequestParam int page, @RequestParam int size, @RequestParam String sortBy, @RequestParam String keyword){
		
		List<ExpenseResponse> response = service.getExpensesContainingKeyword(page, size, sortBy, keyword);
		
		ApiResponse<List<ExpenseResponse>> apiResponse = new ApiResponse<List<ExpenseResponse>>(true, "Expenses filtered by keyword", response);
		
		return ResponseEntity.ok(apiResponse);
	}
	
	@Operation(
		    summary = "Get expenses above a specified amount",
		    description = "USER can retrieve only their own expenses, while ADMIN can retrieve expenses belonging to all users.")
	@GetMapping("/amount")
	public ResponseEntity<ApiResponse<List<ExpenseResponse>>> getExpenseGreaterThan(@RequestParam int page, @RequestParam int size, @RequestParam String sortBy, @RequestParam double amount){
		
		List<ExpenseResponse> response = service.getExpensesByAmountGreaterThan(page, size, sortBy, amount);
		
        ApiResponse<List<ExpenseResponse>> apiResponse = new ApiResponse<List<ExpenseResponse>>(true, "Expenses filtered by expenses greater than the specified amount", response);
		
		return ResponseEntity.ok(apiResponse);
	}
	
	@Operation(
		    summary = "Get expenses within an amount range",
		    description = "USER can retrieve only their own expenses, while ADMIN can retrieve expenses belonging to all users.")
	@GetMapping("/amountRange")
	public ResponseEntity<ApiResponse<List<ExpenseResponse>>> getExpenseByAmountBetween(@RequestParam int page, @RequestParam int size, @RequestParam String sortBy, @RequestParam double minAmount, @RequestParam double maxAmount){
		
		List<ExpenseResponse> response = service.getExpensesByAmountBetween(page, size, sortBy, minAmount, maxAmount);
		
		ApiResponse<List<ExpenseResponse>> apiResponse = new ApiResponse<List<ExpenseResponse>>(true, "Expenses filtered by amount in a range", response);
		
		return ResponseEntity.ok(apiResponse);
	}
	
	@Operation(
		    summary = "Search expenses by category and keyword",
		    description = "USER can retrieve only their own expenses, while ADMIN can retrieve expenses belonging to all users.")
	@GetMapping("/category/keyword")
	public ResponseEntity<ApiResponse<List<ExpenseResponse>>> getExpensesByCategoryAndKeyword(@RequestParam int page, @RequestParam int size, @RequestParam String category, @RequestParam String keyword){
		
		List<ExpenseResponse> expenses = service.getExpensesByCategoryAndKeyword(page,size,category,keyword);
		
		ApiResponse<List<ExpenseResponse>> apiResponse = new ApiResponse<List<ExpenseResponse>>(true, "Expenses fetched by category: "+category+" and keyword: "+keyword, expenses);
		
		return ResponseEntity.ok(apiResponse);
	}
	
	@Operation(
		    summary = "Search expenses by amount and keyword",
		    description = "USER can retrieve only their own expenses, while ADMIN can retrieve expenses belonging to all users.")
	@GetMapping("/amount/keyword")
	public ResponseEntity<ApiResponse<List<ExpenseResponse>>> getExpenseByAmountAndKeyword(@RequestParam int page, @RequestParam int size, @RequestParam double amount, @RequestParam String keyword){
		
		List<ExpenseResponse> response = service.getExpensesByAmountAndKeyword(page, size, amount, keyword);
		
		ApiResponse<List<ExpenseResponse>> apiResponse = new ApiResponse<List<ExpenseResponse>>(true, "Expensse fetched by amount less than "+amount+" and keyword: "+keyword, response);
		
		return ResponseEntity.ok(apiResponse);
	}
	
	@Operation(
		    summary = "Get total expenses by category",
		    description = "USER receives aggregated results based only on their own expenses, while ADMIN receives results across all users' expenses.")
	@GetMapping("/totalAmount/category")
	public ResponseEntity<ApiResponse<Double>> getTotalExpensesByCategory(@RequestParam String category){
		
		double expenses = service.getTotalExpensesByCategory(category);
		
		ApiResponse<Double> apiResponse = new ApiResponse<Double>(true, "Total expenses by category: "+category, expenses);
		
		return ResponseEntity.ok(apiResponse);
	}
	
	@Operation(
		    summary = "Get expense overview",
		    description = "USER receives aggregated results based only on their own expenses, while ADMIN receives results across all users' expenses.")
	@GetMapping("/overview")
	public ResponseEntity<ApiResponse<Map<String, Object>>> getExpensesOverview(){
		
		Map<String, Object> expenseDetails = service.getExpensesOverview();
		
		ApiResponse<Map<String, Object>> apiResponse = new ApiResponse<Map<String,Object>>(true, "Expenses Overview", expenseDetails);
		
		return ResponseEntity.ok(apiResponse);
	}
	
	@Operation(
		    summary = "Get expenses with associated user details",
		    description = "USER receives aggregated results based only on their own expenses, while ADMIN receives results across all users' expenses.")
	@GetMapping("/expense-user")
	public ResponseEntity<ApiResponse<List<ExpenseUserResponse>>> getExpensesAndUser(@RequestParam int page, @RequestParam int size, @RequestParam String sortBy){
		
		List<ExpenseUserResponse> response = service.getExpensesAndUser(page, size, sortBy);
		
		ApiResponse<List<ExpenseUserResponse>> apiResponse = new ApiResponse<List<ExpenseUserResponse>>(true, "Expenses and users", response);
		
		return ResponseEntity.ok(apiResponse);
	}
	
	@Operation(
		    summary = "Get category-wise expense summary exceeding the specified minimum amount",
		    description = "USER receives aggregated results based only on their own expenses, while ADMIN receives results across all users' expenses.")
	@GetMapping("/category-summary")
	public ResponseEntity<ApiResponse<List<CategoryExpenseSummary>>> getCategorySummaryAboveAmount(@RequestParam Double amount){
		
		List<CategoryExpenseSummary> response = service.getCategorySummaryAboveAmount(amount);
		
		ApiResponse<List<CategoryExpenseSummary>> apiResponse = new ApiResponse<List<CategoryExpenseSummary>>(true, "Category Summary", response);
		
		return ResponseEntity.ok(apiResponse);
	}
	
	@Operation(
		    summary = "Get expenses with dynamic sorting",
		    description = "USER can retrieve only their own expenses, while ADMIN can retrieve expenses belonging to all users.")
	@GetMapping("/dynamic-sorting")
	public ResponseEntity<ApiResponse<List<ExpenseResponse>>> getDynamicSortedExpensesWithUser(@RequestParam int page, @RequestParam int size, @RequestParam String sortBy, @RequestParam String direction){
		
		List<ExpenseResponse> response = service.getDynamicSortedExpenses(page, size, sortBy, direction);
		
		ApiResponse<List<ExpenseResponse>> apiResponse = new ApiResponse<List<ExpenseResponse>>(true, "Dynamically Sorted Expenses fetched successfully", response);
		
		return ResponseEntity.ok(apiResponse);
	}
}
