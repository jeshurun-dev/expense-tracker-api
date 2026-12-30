package com.ExpenseTracker.entity;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

@Entity
public class UserEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;
	
	private String name;
	
	@Column(unique = true, nullable = false)
	private String email;
	
	private String password;
	
	private String role;
	
	private String resetToken;
	
	private LocalDateTime resetTokenExpiry;
	
	@OneToMany(mappedBy = "user", cascade = CascadeType.REMOVE)
	@JsonManagedReference
	private List<ExpenseEntity> expenses;
	
	public UserEntity(String name, String email) {
		this.name = name;
		this.email = email;
	}
	
	public UserEntity(String name, String email, String password) { //, String role) {
		this.name = name;
		this.email = email;
		this.password = password;
		//this.role = role;
	}
	
	public UserEntity() {
		
	}

	public List<ExpenseEntity> getExpenses() {
		return expenses;
	}

	public void setExpenses(List<ExpenseEntity> expenses) {
		this.expenses = expenses;
	}

	public int getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getEmail() {
		return email;
	}
	
	public String getPassword() {
		return password;
	}

	public String getRole() {
		return role;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public void setRole(String role) {
		this.role = role;
	}

	public void setId(int id) {
		this.id = id;
	}

	public void setName(String name) {
		this.name = name;
	}

	public void setEmail(String email) {
		this.email = email;
	}
	
	public String getResetToken() {
	    return resetToken;
	}

	public void setResetToken(String resetToken) {
	    this.resetToken = resetToken;
	}

	public LocalDateTime getResetTokenExpiry() {
	    return resetTokenExpiry;
	}

	public void setResetTokenExpiry(LocalDateTime resetTokenExpiry) {
	    this.resetTokenExpiry = resetTokenExpiry;
	}
	
}
