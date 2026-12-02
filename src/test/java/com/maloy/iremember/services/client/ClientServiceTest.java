package com.maloy.iremember.services.client;

import com.maloy.iremember.dto.client.ClientUpdateRequest;
import com.maloy.iremember.entity.client.Client;
import com.maloy.iremember.entity.user.Company;
import com.maloy.iremember.entity.user.User;
import com.maloy.iremember.enums.user.UserRole;
import com.maloy.iremember.exceptions.user.UserNotFoundException;
import com.maloy.iremember.repositories.client.ClientRepository;
import com.maloy.iremember.repositories.finance.TransactionRepository;
import com.maloy.iremember.repositories.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceTest {

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private ClientService clientService;


    private Client createClient(Long clientId,
                                User linkedManager) {
        Client client = new Client();
        client.setId(clientId);
        client.setLinkedManager(linkedManager);
        return client;
    }

    private Company createCompany(Long companyId) {
        Company company = new Company();
        company.setId(companyId);
        return company;
    }

    private User createUser(Long id, Company company, UserRole role, String email) {
        User user = new User();
        user.setId(id);
        user.setCompany(company);
        user.setRole(role);
        user.setEmail(email);
        return user;
    }

    @Test
    void shouldThrowUserNotFound_whenNewManagerIsFromAnotherCompany() {
        Company myCompany = createCompany(1L);
        Company falseCompany = createCompany(10L);

        User admin = createUser(1L, myCompany, UserRole.ADMIN, "super@gmail.com");
        User stranger = createUser(2L, falseCompany, UserRole.ADMIN, "notsuper@gmail.com");

        Client client = createClient(1L, admin);

        ClientUpdateRequest clientUpdateRequest = new ClientUpdateRequest(null,
                null, null, null, null, "notsuper@gmail.com");

        when(clientRepository.findByIdAndCompany(1L, myCompany)).thenReturn(Optional.of(client));
        when(userRepository.findByEmail(clientUpdateRequest.managerEmail())).thenReturn(Optional.of(stranger));

        assertThrows(UserNotFoundException.class, () -> clientService.updateClient(myCompany, 1L,
                clientUpdateRequest, admin));
        verify(clientRepository, never()).save(any());
    }

    @Test
    void shouldAssignManager_whenNewManagerIsFromSameCompany() {
        Company myCompany = createCompany(1L);

        User oldManager = createUser(1L, myCompany, UserRole.EMPLOYEE, "super@gmail.com");
        User newManager = createUser(2L, myCompany, UserRole.EMPLOYEE, "newmanager@gmail.com");

        Client client = createClient(1L, oldManager);

        ClientUpdateRequest clientUpdateRequest = new ClientUpdateRequest(null,
                null, null, null, null, "newmanager@gmail.com");

        when(clientRepository.findByIdAndCompany(1L, myCompany)).thenReturn(Optional.of(client));
        when(userRepository.findByEmail(clientUpdateRequest.managerEmail())).thenReturn(Optional.of(newManager));
        when(clientRepository.save(any())).thenReturn(client);

        clientService.updateClient(myCompany, 1L, clientUpdateRequest, oldManager);

        assertEquals(newManager,client.getLinkedManager());
        verify(clientRepository).save(any());
    }
}