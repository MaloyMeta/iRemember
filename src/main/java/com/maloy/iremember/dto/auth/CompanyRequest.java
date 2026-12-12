package com.maloy.iremember.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CompanyRequest(@NotBlank(message = "Company Name is required")
                             @Size(min = 2,max = 100, message = "Company name must be {min}-{max} characters")String companyName,

                             @NotBlank(message = "Company Email is required") @Email String companyEmail) {
}
