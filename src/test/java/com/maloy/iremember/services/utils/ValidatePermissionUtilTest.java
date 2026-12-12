package com.maloy.iremember.services.utils;

import com.maloy.iremember.entity.client.Client;
import com.maloy.iremember.entity.user.User;
import com.maloy.iremember.enums.user.UserRole;
import com.maloy.iremember.exceptions.common.PermissionDeniedException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ValidatePermissionUtilTest {

    private User createUser(Long id, UserRole role) {
        User user = new User();
        user.setId(id);
        user.setRole(role);
        return user;
    }

    private Client createClient(User linkedManager) {
        Client client = new Client();
        client.setLinkedManager(linkedManager);
        return client;
    }

    @Test
    void shouldAllowAccess_whenUserIsClientManager() {
        // Arrange
        User user = createUser(1l, UserRole.EMPLOYEE);
        Client client = createClient(user);

        // Act
        // Assert
        assertDoesNotThrow(() -> ValidatePermissionUtil.validatePermission(user, client));
    }

    @Test
    void shouldAllowAccess_whenUserIsAdmin() {
        // Arrange
        User admin = createUser(1l, UserRole.ADMIN);
        User clientManager = createUser(2l, UserRole.EMPLOYEE);
        Client client = createClient(clientManager);

        // Act
        // Assert
        assertDoesNotThrow(() -> ValidatePermissionUtil.validatePermission(admin, client));
    }

    @Test
    void shouldAllowAccess_whenUserIsAdminAndClientManager() {
        // Arrange
        User admin = createUser(1l, UserRole.ADMIN);
        Client client = createClient(admin);

        // Act
        // Assert
        assertDoesNotThrow(() -> ValidatePermissionUtil.validatePermission(admin, client));
    }

    @Test
    void shouldDenyAccess_whenUserNotAdminOrClientManager() {
        // Arrange
        User employee = createUser(1l, UserRole.EMPLOYEE);
        User clientManager = createUser(2l, UserRole.EMPLOYEE);
        Client client = createClient(clientManager);

        // Act
        // Assert
        assertThrows(PermissionDeniedException.class, () -> ValidatePermissionUtil.validatePermission(employee, client));
    }
}