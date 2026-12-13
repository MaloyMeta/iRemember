package com.maloy.iremember.services.client;

import com.maloy.iremember.dto.client.ClientRequest;
import com.maloy.iremember.dto.client.ClientUpdateRequest;
import com.maloy.iremember.entity.client.Client;
import com.maloy.iremember.entity.user.Company;
import com.maloy.iremember.entity.user.User;
import com.maloy.iremember.enums.client.ClientStatus;
import com.maloy.iremember.enums.user.UserRole;
import com.maloy.iremember.exceptions.client.ClientContactRequiredException;
import com.maloy.iremember.exceptions.user.UserNotFoundException;
import com.maloy.iremember.repositories.client.ClientRepository;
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

    @InjectMocks
    private ClientService clientService;


    private Client createClient(Long clientId,
                                User linkedManager) {
        Client client = new Client();
        client.setId(clientId);
        client.setLinkedManager(linkedManager);
        client.setPhone("12344567");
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

        ClientUpdateRequest clientUpdateRequest = new ClientRequestBuilder()
                .managerEmail("notsuper@gmail.com")
                .build();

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

        ClientUpdateRequest clientUpdateRequest = new ClientRequestBuilder()
                .managerEmail("newmanager@gmail.com")
                .build();

        when(clientRepository.findByIdAndCompany(1L, myCompany)).thenReturn(Optional.of(client));
        when(userRepository.findByEmail(clientUpdateRequest.managerEmail())).thenReturn(Optional.of(newManager));
        when(clientRepository.save(any())).thenReturn(client);

        clientService.updateClient(myCompany, 1L, clientUpdateRequest, oldManager);

        assertEquals(newManager, client.getLinkedManager());
        verify(clientRepository).save(any());
    }

    @Test
    void shouldThrowClientContactRequiredException_whenAllContactsAreCleared() {
        Company myCompany = createCompany(1L);
        User manager = createUser(1L, myCompany, UserRole.EMPLOYEE, "super@gmail.com");
        Client client = createClient(1L, manager);
        ClientUpdateRequest clientUpdateRequest = new ClientRequestBuilder().email("").phone("").build();

        when(clientRepository.findByIdAndCompany(1L, myCompany)).thenReturn(Optional.of(client));

        assertThrows(ClientContactRequiredException.class,
                () -> clientService.updateClient(myCompany, client.getId(), clientUpdateRequest, manager));
        verify(clientRepository, never()).save(any());
    }

    @Test
    void shouldThrowClientContactRequiredException_whenOnlyOneContactIsRemoved() {
        Company myCompany = createCompany(1L);
        User manager = createUser(1L, myCompany, UserRole.EMPLOYEE, "super@gmail.com");
        Client client = createClient(1L, manager);
        ClientUpdateRequest clientUpdateRequest = new ClientRequestBuilder().phone("").build();

        when(clientRepository.findByIdAndCompany(1L, myCompany)).thenReturn(Optional.of(client));

        assertThrows(ClientContactRequiredException.class,
                () -> clientService.updateClient(myCompany, client.getId(), clientUpdateRequest, manager));
        verify(clientRepository, never()).save(any());
    }

    @Test
    void shouldSaveClient_whenPhoneIsClearedAndEmailIsProvided() {
        Company myCompany = createCompany(1L);
        User manager = createUser(1L, myCompany, UserRole.EMPLOYEE, "super@gmail.com");
        Client client = createClient(1L, manager);
        ClientUpdateRequest clientUpdateRequest = new ClientRequestBuilder().phone("").email("newEmail@gmail.com").build();

        when(clientRepository.findByIdAndCompany(1L, myCompany)).thenReturn(Optional.of(client));
        when(clientRepository.save(any())).thenReturn(client);

        clientService.updateClient(myCompany, client.getId(), clientUpdateRequest, manager);

        assertNull(client.getPhone());
        assertEquals("newEmail@gmail.com", client.getEmail());
        verify(clientRepository).save(any());
    }

    @Test
    void shouldThrowException_whenAllContactsAreClearedInCreationClient() {
        Company myCompany = createCompany(1L);
        User manager = createUser(1L, myCompany, UserRole.EMPLOYEE, "super@gmail.com");
        ClientRequest clientRequest = new ClientRequestBuilder().firstName("Ilya").lastName("Gabi").buildClientRequest();

        assertThrows(ClientContactRequiredException.class,
                () -> clientService.createClient(clientRequest, myCompany, manager));
        verify(clientRepository,never()).save(any());
    }

    private static class ClientRequestBuilder {
        private String email;
        private String firstName;
        private String lastName;
        private String phone;
        private ClientStatus status;
        private String managerEmail;

        ClientRequestBuilder email(String email) {
            this.email = email;
            return this;
        }

        ClientRequestBuilder firstName(String firstName) {
            this.firstName = firstName;
            return this;
        }

        ClientRequestBuilder lastName(String lastName) {
            this.lastName = lastName;
            return this;
        }

        ClientRequestBuilder phone(String phone) {
            this.phone = phone;
            return this;
        }

        ClientRequestBuilder status(ClientStatus status) {
            this.status = status;
            return this;
        }

        ClientRequestBuilder managerEmail(String managerEmail) {
            this.managerEmail = managerEmail;
            return this;
        }

        ClientUpdateRequest build() {
            return new ClientUpdateRequest(email, firstName, lastName, phone, status, managerEmail);
        }
        ClientRequest buildClientRequest() {
            return new ClientRequest(email, firstName, lastName, phone);
        }
    }
}