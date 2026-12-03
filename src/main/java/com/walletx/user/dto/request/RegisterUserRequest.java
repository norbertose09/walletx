package com.walletx.user.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email;

public record RegisterUserRequest(
        @NotBlank(message = "Full name is required!")
        @Size(max = 20, message = "Full name cannot exceed 20 characters")
        String fullName,

        @NotBlank(message = "Email is required")
        @Email(message = "Please provide a valid email address")
        @Size(max = 30, message = "Email cannot exceed 30 characters")
        String email
)
{
}
