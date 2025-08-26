package com.scaler.bookmyshow.dtos;

import com.scaler.bookmyshow.models.User;

public class CreateUserResponseDto {
	private User user;

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}
}