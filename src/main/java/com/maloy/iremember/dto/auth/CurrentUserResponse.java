package com.maloy.iremember.dto.auth;

import com.maloy.iremember.enums.user.UserRole;

public record CurrentUserResponse(String email,
                                  String firstName,
                                  String lastName,
                                  UserRole role) {
}
