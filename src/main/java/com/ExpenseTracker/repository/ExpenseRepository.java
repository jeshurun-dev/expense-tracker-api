package com.ExpenseTracker.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.ExpenseTracker.dto.CategoryExpenseSummary;
import com.ExpenseTracker.dto.ExpenseResponse;
import com.ExpenseTracker.dto.ExpenseUserResponse;
import com.ExpenseTracker.entity.ExpenseEntity;

@Repository
public interface ExpenseRepository extends JpaRepository<ExpenseEntity, Integer>{

	List<ExpenseEntity> findByTitle(String title);
	
	List<ExpenseEntity> findByTitleAndUserId(String title, Integer userId);

	List<ExpenseEntity> findByCategoryAndTitle(String category, String title);
	
	List<ExpenseEntity> findByCategoryAndTitleAndUserId(String category, String title, Integer userId);

	Page<ExpenseEntity> findByCategory(String category, Pageable pageable);

	Page<ExpenseEntity> findByTitleContainingIgnoreCase(String keyword, Pageable pageable);

	Page<ExpenseEntity> findByAmountGreaterThan(double amount, Pageable pageable);

	Page<ExpenseEntity> findByAmountBetween(double minAmount, double maxAmount, Pageable pageable);

	@Query("SELECT e FROM ExpenseEntity e WHERE e.category = :category")
	List<ExpenseEntity> findByCategory(@Param("category") String category);
	
	List<ExpenseEntity> findByCategoryAndUserId(String category, Integer userId);
	
	@Query("SELECT e FROM ExpenseEntity e WHERE LOWER(e.category) = LOWER(:category) AND LOWER(e.title) LIKE LOWER(CONCAT('%',:keyword,'%'))")
	Page<ExpenseEntity> findExpensesByCategoryAndKeyword(
	        @Param("category") String category,
	        @Param("keyword") String keyword,
	        Pageable pageable);
	
	@Query("SELECT e FROM ExpenseEntity e WHERE e.user.id = :userId AND LOWER(e.category) = LOWER(:category) AND LOWER(e.title) LIKE LOWER(CONCAT('%',:keyword,'%'))")
	Page<ExpenseEntity> findExpensesByCategoryAndKeyword(@Param("userId") Integer userId, @Param("category") String category, @Param("keyword") String keyword, Pageable pageable);
	
	@Query("SELECT e FROM ExpenseEntity e JOIN FETCH e.user WHERE LOWER(e.category) = LOWER(:category) AND LOWER(e.title) LIKE LOWER(CONCAT('%', :title, '%'))")
	List<ExpenseEntity> findByCategory(@Param("category") String category,@Param("title") String title);

	@Query("SELECT e FROM ExpenseEntity e WHERE e.amount < :amount AND LOWER(e.title) LIKE LOWER(CONCAT('%', :keyword, '%')) ORDER BY e.amount")
	Page<ExpenseEntity> findByAmountAndKeyword(@Param("amount") double amount,@Param("keyword") String keyword, Pageable pageable);
	
	@Query("SELECT e FROM ExpenseEntity e WHERE e.user.id = :userId AND e.amount < :amount AND LOWER(e.title) LIKE LOWER(CONCAT('%', :keyword, '%'))")
	Page<ExpenseEntity> findByAmountAndKeywordAndUserId(
	        @Param("userId") Integer userId,
	        @Param("amount") double amount,
	        @Param("keyword") String keyword,
	        Pageable pageable);
	
	//AGGREGATE QUERIES
	@Query("SELECT SUM(e.amount) FROM ExpenseEntity e WHERE LOWER(e.category) = LOWER(:category)")
	Double getTotalAmountByCategory(@Param("category") String category);

	@Query("SELECT SUM(e.amount) FROM ExpenseEntity e WHERE e.user.id = :userId AND LOWER(e.category) = LOWER(:category)")
	Double getTotalAmountByCategoryAndUserId(
	        @Param("userId") Integer userId,
	        @Param("category") String category);
	
	@Query("SELECT SUM(e.amount) FROM ExpenseEntity e")
	Double getTotalExpenses();
	
	@Query("SELECT SUM(e.amount) FROM ExpenseEntity e WHERE e.user.id = :userId")
	Double getTotalExpensesByUserId(@Param("userId") Integer userId);
	
	@Query("SELECT AVG(e.amount) FROM ExpenseEntity e")
	Double getAvgExpenses();
	
	@Query("SELECT AVG(e.amount) FROM ExpenseEntity e WHERE e.user.id = :userId")
	Double getAvgExpensesByUserId(@Param("userId") Integer userId);
	
	@Query("SELECT MAX(e.amount) FROM ExpenseEntity e")
	Double getHighestExpense();
	
	@Query("SELECT MAX(e.amount) FROM ExpenseEntity e WHERE e.user.id = :userId")
	Double getHighestExpenseByUserId(@Param("userId") Integer userId);
	
	@Query("SELECT MIN(e.amount) FROM ExpenseEntity e")
	Double getLowestExpense();
	
	@Query("SELECT MIN(e.amount) FROM ExpenseEntity e WHERE e.user.id = :userId")
	Double getLowestExpenseByUserId(@Param("userId") Integer userId);
	
	@Query("SELECT COUNT(e) FROM ExpenseEntity e")
	Long getExpensesCount();

	@Query("SELECT COUNT(e) FROM ExpenseEntity e WHERE e.user.id = :userId")
	Long getExpensesCountByUserId(@Param("userId") Integer userId);
	
	@Query("SELECT new com.ExpenseTracker.dto.ExpenseUserResponse(e.title, e.amount, e.user.name) FROM ExpenseEntity e")
	Page<ExpenseUserResponse> getAllExpensesAndUsers(Pageable pageable);
	
	@Query("SELECT new com.ExpenseTracker.dto.ExpenseUserResponse(e.title, e.amount, e.user.name) FROM ExpenseEntity e WHERE e.user.id = :userId")
	Page<ExpenseUserResponse> getExpensesAndUsersByUserId(
	        @Param("userId") Integer userId,
	        Pageable pageable);

	@Query("SELECT new com.ExpenseTracker.dto.CategoryExpenseSummary(e.category, SUM(e.amount)) FROM ExpenseEntity e GROUP BY e.category HAVING SUM(e.amount) > :amount")
	List<CategoryExpenseSummary> getCategorySummaryAboveAmount(@Param("amount") Double amount);
	
	@Query("SELECT new com.ExpenseTracker.dto.CategoryExpenseSummary(e.category, SUM(e.amount)) FROM ExpenseEntity e WHERE e.user.id = :userId GROUP BY e.category HAVING SUM(e.amount) > :amount")
	List<CategoryExpenseSummary> getCategorySummaryAboveAmount(@Param("userId") Integer userId, @Param("amount") Double amount);
	
	@Query("SELECT new com.ExpenseTracker.dto.ExpenseResponse(e.id, e.title, e.amount, e.category, e.description, e.user.name) FROM ExpenseEntity e")
	Page<ExpenseResponse> getDynamicSortedExpenses(Pageable pageable);
	
	@Query("SELECT new com.ExpenseTracker.dto.ExpenseResponse(e.id, e.title, e.amount, e.category, e.description, e.user.name) FROM ExpenseEntity e WHERE e.user.id = :userId")
	Page<ExpenseResponse> getDynamicSortedExpenses(@Param("userId") Integer userId ,Pageable pageable);
	
	List<ExpenseEntity> findByUserId(Integer userId, Sort sort);
	
	Page<ExpenseEntity> findByUserId(Integer userId, Pageable pageable);
	
	Page<ExpenseEntity> findByCategoryAndUserId(
	        String category, Integer userId, Pageable pageable);
	
	Page<ExpenseEntity> findByTitleContainingIgnoreCaseAndUserId(
	        String keyword, Integer userId, Pageable pageable);
	
	Page<ExpenseEntity> findByAmountGreaterThanAndUserId(
	        double amount, Integer userId, Pageable pageable);
	
	Page<ExpenseEntity> findByAmountBetweenAndUserId(
	        double minAmount, double maxAmount,
	        Integer userId, Pageable pageable);
}
