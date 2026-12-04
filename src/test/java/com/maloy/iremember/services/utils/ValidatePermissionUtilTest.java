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
        // Arrange — подготовка данных
        User user = createUser(1l, UserRole.EMPLOYEE);
        Client client = createClient(user);

        // Act — вызов тестируемого метода
        // Assert — проверка результата
        assertDoesNotThrow(() -> ValidatePermissionUtil.validatePermission(user, client));
    }

    @Test
    void shouldAllowAccess_whenUserIsAdmin() {
        // Arrange — подготовка данных
        User admin = createUser(1l, UserRole.ADMIN);
        User clientManager = createUser(2l, UserRole.EMPLOYEE);
        Client client = createClient(clientManager);

        // Act — вызов тестируемого метода
        // Assert — проверка результата
        assertDoesNotThrow(() -> ValidatePermissionUtil.validatePermission(admin, client));
    }

    @Test
    void shouldAllowAccess_whenUserIsAdminAndClientManager() {
        // Arrange — подготовка данных
        User admin = createUser(1l, UserRole.ADMIN);
        Client client = createClient(admin);

        // Act — вызов тестируемого метода
        // Assert — проверка результата
        assertDoesNotThrow(() -> ValidatePermissionUtil.validatePermission(admin, client));
    }

    @Test
    void shouldDenyAccess_whenUserNotAdminOrClientManager() {
        // Arrange — подготовка данных
        User employee = createUser(1l, UserRole.EMPLOYEE);
        User clientManager = createUser(2l, UserRole.EMPLOYEE);
        Client client = createClient(clientManager);

        // Act — вызов тестируемого метода
        // Assert — проверка результата
        assertThrows(PermissionDeniedException.class, () -> ValidatePermissionUtil.validatePermission(employee, client));
    }
}