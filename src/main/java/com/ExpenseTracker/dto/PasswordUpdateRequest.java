package com.ExpenseTracker.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class PasswordUpdateRequest {

	@NotBlank(message = "Old password is required")
	@Size(min = 6, message = "Password cannot be less than 6 characters")
	private String oldPassword;

	@NotBlank(message = "New password is required")
	@Size(min = 6, message = "Password cannot be less than 6 characters")
	private String newPassword;

	public PasswordUpdateRequest(String oldPassword, String newPassword) {
		this.oldPassword = oldPassword;
		this.newPassword = newPassword;
	}

	public String getOldPassword() {
		return oldPassword;
	}

	public String getNewPassword() {
		return newPassword;
	}

	public void setOldPassword(String oldPassword) {
		this.oldPassword = oldPassword;
	}

	public void setNewPassword(String newPassword) {
		this.newPassword = newPassword;
	}
}
