package com.maloy.iremember.dto.client;

import com.maloy.iremember.enums.client.ClientStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ClientUpdateRequest(
        @Email String email,
        @Size(min = 2, max = 100, message = "First name must be {min}-{max} characters")
        @Pattern(regexp = ".*\\S.*", message = "First name must not be blank") String firstName,
        @Size(min = 2, max = 100, message = "Last name must be {min}-{max} characters")
        @Pattern(regexp = ".*\\S.*", message = "First name must not be blank") String lastName,
        String phone,
        ClientStatus status,
        @Email String managerEmail
) {
}
