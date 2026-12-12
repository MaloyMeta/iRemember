package com.maloy.iremember.dto.client;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ClientRequest(
        @Email(message = "This is not email") String email,
        @NotBlank(message = "First Name is required")
        @Size(min = 2, max = 100, message = "First name must be {min}-{max} characters") String firstName,
        @NotBlank(message = "Last Name is required")
        @Size(min = 2, max = 100, message = "Last name must be {min}-{max} characters") String lastName,
        String phone
) {
}
