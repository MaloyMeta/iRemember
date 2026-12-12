package com.maloy.iremember.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record registerCompanyRequest(
        @NotBlank(message = "Company Name is required")
        @Size(min = 2,max = 100, message = "Company name must be {min}-{max} characters")String companyName,

        @NotBlank(message = "Company Email is required") @Email String companyEmail,

        @NotBlank(message = "Username is required")
        @Size(min = 3, max = 100, message = "Username must be {min}-{max} characters") String username,

        @NotBlank(message = "First Name is required")
        @Size(min = 2, max = 100, message = "First name must be {min}-{max} characters") String firstName,

        @NotBlank(message = "Last Name is required")
        @Size(min = 2, max = 100, message = "Last name must be {min}-{max} characters") String lastName,

        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 72, message = "Password must be {min}-{max} characters") String password
) {
}
