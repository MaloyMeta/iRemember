package com.maloy.iremember.dto.auth;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record RegisterCompanyRequest(
        @NotNull(message = "Company is required") @Valid CompanyRequest company,
        @NotNull(message = "Admin is required") @Valid RegisterUserRequest admin
) {
}
