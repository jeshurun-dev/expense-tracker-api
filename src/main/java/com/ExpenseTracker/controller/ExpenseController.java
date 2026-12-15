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
			summary = "Add an expense"
			)
	@PostMapping("/add-expense")
	public ResponseEntity<ApiResponse<ExpenseResponse>> addExpense(@Valid @RequestBody ExpenseRequest request){
		
		ExpenseResponse response = service.addExpense(request);
		
		ApiResponse<ExpenseResponse> apiResponse = new ApiResponse<ExpenseResponse>(true, "Expense added successfully", response);
		
		return ResponseEntity.status(HttpStatus.CREATED).body(apiResponse);
	}
	
	@Operation(
			summary = "Show all expeneses(Admin Only)")
	@GetMapping("/all-expenses")
	public ResponseEntity<ApiResponse<List<ExpenseResponse>>> getAllExpenses(@RequestParam int page, @RequestParam int size){
		
		List<ExpenseResponse> expenses = service.getAllExpenses(page, size);
		
		ApiResponse<List<ExpenseResponse>> apiResponse = new ApiResponse<List<ExpenseResponse>>(true, "Expenses fetched successfully", expenses);
		
		return ResponseEntity.ok(apiResponse);
	}
	
	@Operation(
			summary = "Show an expense")
	@GetMapping("/{id}")
	public ResponseEntity<ApiResponse<ExpenseResponse>> getExpenseById(@PathVariable int id){
		
		ExpenseResponse response = service.getExpenseById(id);
		
		ApiResponse<ExpenseResponse> apiResponse = new ApiResponse<ExpenseResponse>(true, "Expense fetched successfully", response);
		
		return ResponseEntity.ok(apiResponse);
	}
	
	@Operation(
			summary = "Update an expense")
	@PutMapping("/{id}")
	public ResponseEntity<ApiResponse<ExpenseResponse>> updateExpenseById(@PathVariable int id, @Valid @RequestBody ExpenseRequest request){
		
		ExpenseResponse response = service.updateExpenseById(id, request);
		
		ApiResponse<ExpenseResponse> apiResponse = new ApiResponse<ExpenseResponse>(true, "Expense updated successfully", response);
		
		return ResponseEntity.ok(apiResponse);
	}
	
	@Operation(
			summary = "Delete an expense")
	@DeleteMapping("/{id}")
	public ResponseEntity<ApiResponse<ExpenseResponse>> deleteExpenseById(@PathVariable int id){
		
		ExpenseResponse response = service.deleteExpenseById(id);
		
		ApiResponse<ExpenseResponse> apiResponse = new ApiResponse<ExpenseResponse>(true, "Expense deleted successfully", response);
		
		return ResponseEntity.ok(apiResponse);
	}
	
	@Operation(
			summary = "Get current user's expeneses")
	@GetMapping("/my-expenses")
	public ResponseEntity<ApiResponse<UserDetailsResponse>> getExpensesByUser() {

		UserDetailsResponse user = service.getExpensesByUser();
		
	    ApiResponse<UserDetailsResponse> apiResponse = new ApiResponse<UserDetailsResponse>(true, "User fetched successfully", user);
	    
	    return ResponseEntity.status(HttpStatus.OK).body(apiResponse);
	}
	
	@GetMapping("/category/{category}")
	public ResponseEntity<ApiResponse<List<ExpenseResponse>>> getExpensesByCategory(@PathVariable String category){
		
		List<ExpenseResponse> response = service.getExpensesByCategory(category);
		
		ApiResponse<List<ExpenseResponse>> apiResponse = new ApiResponse<List<ExpenseResponse>>(true, "Expenses by category", response);
		
		return ResponseEntity.ok(apiResponse);
	}
	
	@GetMapping("/title/{title}")
	public ResponseEntity<ApiResponse<List<ExpenseResponse>>> getExpenseByTitle(@PathVariable String title){
		
		List<ExpenseResponse> response = service.getExpenseByTitle(title);
		
		ApiResponse<List<ExpenseResponse>> apiResponse = new ApiResponse<List<ExpenseResponse>>(true, "Expenses by title", response);
		
		return ResponseEntity.ok(apiResponse);
 	}
	
	@GetMapping("/category/{category}/title/{title}")
	public ResponseEntity<ApiResponse<List<ExpenseResponse>>> getExpenseByCategoryAndTitle(@PathVariable String category, @PathVariable String title){
		
		List<ExpenseResponse> response = service.getExpenseByCategoryAndTitle(category, title);
		
		ApiResponse<List<ExpenseResponse>> apiResponse = new ApiResponse<List<ExpenseResponse>>(true, "Expenses fetched successfully", response);
		
		return ResponseEntity.ok(apiResponse);
	}
	
	@GetMapping("/sorted")
	public ResponseEntity<ApiResponse<List<ExpenseResponse>>> getSortedExpenses(@RequestParam String sortBy){
		
		List<ExpenseResponse> response = service.getSortedExpenses(sortBy);
		
		ApiResponse<List<ExpenseResponse>> apiResponse = new ApiResponse<List<ExpenseResponse>>(true, "Expenses sorted ascending and fetched successfully", response);

		return ResponseEntity.ok(apiResponse);
	}
	
	@GetMapping("/sortedDesc")
	public ResponseEntity<ApiResponse<List<ExpenseResponse>>> getSortedExpensesDescending(@RequestParam String sortBy){
		
		List<ExpenseResponse> response = service.getSortedExpensesDescending(sortBy);
		
		ApiResponse<List<ExpenseResponse>> apiResponse = new ApiResponse<List<ExpenseResponse>>(true, "Expenses sorted descending and fetched successfully", response);
		
		return ResponseEntity.ok(apiResponse);
	}
	
	@GetMapping("/paginated&sorted")
	public ResponseEntity<ApiResponse<List<ExpenseResponse>>> getPaginatedAndSortedExpenses(@RequestParam int page, @RequestParam int size, @RequestParam String sortBy){
		
		List<ExpenseResponse> response = service.getPaginatedAndSortedExpenses(page, size, sortBy);
		
		ApiResponse<List<ExpenseResponse>> apiResponse = new ApiResponse<List<ExpenseResponse>>(true, "Expenses sorted ascending and fetched successfully", response);

		return ResponseEntity.ok(apiResponse);
	}
	
	@GetMapping("/paginated&sortedDesc")
	public ResponseEntity<ApiResponse<List<ExpenseResponse>>> getPaginatedAndSortedExpensesDesc(@RequestParam int page, @RequestParam int size, @RequestParam String sortBy){
		
		List<ExpenseResponse> response = service.getPaginatedAndSortedExpensesDesc(page, size, sortBy);
		
		ApiResponse<List<ExpenseResponse>> apiResponse = new ApiResponse<List<ExpenseResponse>>(true, "Expenses sorted descending and fetched successfully", response);
		
		return ResponseEntity.ok(apiResponse);
	}
	
	@GetMapping("/filter")
	public ResponseEntity<ApiResponse<List<ExpenseResponse>>> getExpensesByCategory(@RequestParam String category, @RequestParam int page, @RequestParam int size, @RequestParam String sortBy){
		
		List<ExpenseResponse> response = service.getExpensesByCategory(category, page, size, sortBy);
		
		ApiResponse<List<ExpenseResponse>> apiResponse = new ApiResponse<List<ExpenseResponse>>(true, "Expenses filtered by category", response);
		
		return ResponseEntity.ok(apiResponse);
	}
	
	@GetMapping("/search")
	public ResponseEntity<ApiResponse<List<ExpenseResponse>>> getExpensesContainingKeyword(@RequestParam int page, @RequestParam int size, @RequestParam String sortBy, @RequestParam String keyword){
		
		List<ExpenseResponse> response = service.getExpensesContainingKeyword(page, size, sortBy, keyword);
		
		ApiResponse<List<ExpenseResponse>> apiResponse = new ApiResponse<List<ExpenseResponse>>(true, "Expenses filtered by keyword", response);
		
		return ResponseEntity.ok(apiResponse);
	}
	
	@GetMapping("/amount")
	public ResponseEntity<ApiResponse<List<ExpenseResponse>>> getExpenseGreaterThan(@RequestParam int page, @RequestParam int size, @RequestParam String sortBy, @RequestParam double amount){
		
		List<ExpenseResponse> response = service.getExpensesByAmountGreaterThan(page, size, sortBy, amount);
		
        ApiResponse<List<ExpenseResponse>> apiResponse = new ApiResponse<List<ExpenseResponse>>(true, "Expenses filtered by expenses greater than the specified amount", response);
		
		return ResponseEntity.ok(apiResponse);
	}
	
	@GetMapping("/amountRange")
	public ResponseEntity<ApiResponse<List<ExpenseResponse>>> getExpenseByAmountBetween(@RequestParam int page, @RequestParam int size, @RequestParam String sortBy, @RequestParam double minAmount, @RequestParam double maxAmount){
		
		List<ExpenseResponse> response = service.getExpensesByAmountBetween(page, size, sortBy, minAmount, maxAmount);
		
		ApiResponse<List<ExpenseResponse>> apiResponse = new ApiResponse<List<ExpenseResponse>>(true, "Expenses filtered by amount in a range", response);
		
		return ResponseEntity.ok(apiResponse);
	}
	
	@GetMapping("/category/keyword")
	public ResponseEntity<ApiResponse<List<ExpenseResponse>>> getExpensesByCategoryAndKeyword(@RequestParam int page, @RequestParam int size, @RequestParam String category, @RequestParam String keyword){
		
		List<ExpenseResponse> expenses = service.getExpensesByCategoryAndKeyword(page,size,category,keyword);
		
		ApiResponse<List<ExpenseResponse>> apiResponse = new ApiResponse<List<ExpenseResponse>>(true, "Expenses fetched by category: "+category+" and keyword: "+keyword, expenses);
		
		return ResponseEntity.ok(apiResponse);
	}
	
	@GetMapping("/amount/keyword")
	public ResponseEntity<ApiResponse<List<ExpenseResponse>>> getExpenseByAmountAndKeyword(@RequestParam int page, @RequestParam int size, @RequestParam double amount, @RequestParam String keyword){
		
		List<ExpenseResponse> response = service.getExpensesByAmountAndKeyword(page, size, amount, keyword);
		
		ApiResponse<List<ExpenseResponse>> apiResponse = new ApiResponse<List<ExpenseResponse>>(true, "Expensse fetched by amount less than "+amount+" and keyword: "+keyword, response);
		
		return ResponseEntity.ok(apiResponse);
	}
	
	@GetMapping("/totalAmount/category")
	public ResponseEntity<ApiResponse<Double>> getTotalExpensesByCategory(@RequestParam String category){
		
		double expenses = service.getTotalExpensesByCategory(category);
		
		ApiResponse<Double> apiResponse = new ApiResponse<Double>(true, "Total expenses by category: "+category, expenses);
		
		return ResponseEntity.ok(apiResponse);
	}
	
	@GetMapping("/overview")
	public ResponseEntity<ApiResponse<Map<String, Object>>> getExpensesOverview(){
		
		Map<String, Object> expenseDetails = service.getExpensesOverview();
		
		ApiResponse<Map<String, Object>> apiResponse = new ApiResponse<Map<String,Object>>(true, "Expenses Overview", expenseDetails);
		
		return ResponseEntity.ok(apiResponse);
	}
	
	@GetMapping("/expense-user")
	public ResponseEntity<ApiResponse<List<ExpenseUserResponse>>> getExpensesAndUser(@RequestParam int page, @RequestParam int size, @RequestParam String sortBy){
		
		List<ExpenseUserResponse> response = service.getExpensesAndUser(page, size, sortBy);
		
		ApiResponse<List<ExpenseUserResponse>> apiResponse = new ApiResponse<List<ExpenseUserResponse>>(true, "Expenses and users", response);
		
		return ResponseEntity.ok(apiResponse);
	}
	
	@GetMapping("/category-summary")
	public ResponseEntity<ApiResponse<List<CategoryExpenseSummary>>> getCategorySummary(@RequestParam Double amount){
		
		List<CategoryExpenseSummary> response = service.getCategorySummary(amount);
		
		ApiResponse<List<CategoryExpenseSummary>> apiResponse = new ApiResponse<List<CategoryExpenseSummary>>(true, "Category Summary", response);
		
		return ResponseEntity.ok(apiResponse);
	}
	
	@GetMapping("/dynamic-sorting")
	public ResponseEntity<ApiResponse<List<ExpenseResponse>>> getDynamicSortedExpensesWithUser(@RequestParam int page, @RequestParam int size, @RequestParam String sortBy, @RequestParam String direction){
		
		List<ExpenseResponse> response = service.getDynamicSortedExpenses(page, size, sortBy, direction);
		
		ApiResponse<List<ExpenseResponse>> apiResponse = new ApiResponse<List<ExpenseResponse>>(true, "Dynamically Sorted Expenses fetched successfully", response);
		
		return ResponseEntity.ok(apiResponse);
	}
}
