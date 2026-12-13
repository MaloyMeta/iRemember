package com.maloy.iremember.services.user;

import com.maloy.iremember.dto.auth.CompanyRequest;
import com.maloy.iremember.dto.auth.RegisterCompanyRequest;
import com.maloy.iremember.dto.auth.RegisterUserRequest;
import com.maloy.iremember.entity.user.Company;
import com.maloy.iremember.entity.user.User;
import com.maloy.iremember.enums.user.UserRole;
import com.maloy.iremember.exceptions.user.CompanyAlreadyExistsException;
import com.maloy.iremember.exceptions.user.EmailAlreadyExistsException;
import com.maloy.iremember.repositories.user.CompanyRepository;
import com.maloy.iremember.repositories.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import static org.junit.jupiter.api.Assertions.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private CompanyRepository companyRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void shouldSaveCompanyAndAdmin_whenRequestIsValid(){
        when(passwordEncoder.encode("password123")).thenReturn("hashed");

        User admin = userService.registerCompany(createRequest());

        assertEquals(UserRole.ADMIN,admin.getRole());
        assertEquals("hashed",admin.getPassword());
        verify(companyRepository).save(any());
        verify(userRepository).save(any());
    }

    @Test
    void shouldThrowCompanyAlreadyExists_whenCompanyNameIsTaken(){
        RegisterCompanyRequest request = createRequest();
        when(companyRepository.existsByCompanyName(request.company().companyName()))
                .thenReturn(true);

        assertThrows(CompanyAlreadyExistsException.class, ()-> userService.registerCompany(request));
        verify(companyRepository, never()).save(any());
        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldThrowCompanyEmailAlreadyExists_whenCompanyEmailIsTaken(){
        RegisterCompanyRequest request = createRequest();
        when(companyRepository.existsByCompanyEmail(request.company().companyEmail()))
                .thenReturn(true);

        assertThrows(CompanyAlreadyExistsException.class, ()-> userService.registerCompany(request));
        verify(companyRepository, never()).save(any());
        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldThrowEmailAlreadyExistsException_whenUserEmailIsTaken(){
        RegisterCompanyRequest request = createRequest();
        when(userRepository.existsByEmail(request.admin().email()))
                .thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class, ()-> userService.registerCompany(request));
        verify(companyRepository, never()).save(any());
        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldCreateUserWithRoleEmployee_whenRegisteringUser(){
        when(passwordEncoder.encode("password123")).thenReturn("hashed");
        Company company = new Company();
        company.setCompanyName("CompanyName");
        company.setCompanyEmail("CompanyEmail@gmail.com");
        User user = userService.registerUser(createUserRequest(),company);

        verify(userRepository).save(any());
        assertEquals(UserRole.EMPLOYEE,user.getRole());
        assertEquals(company, user.getCompany());
    }

    private RegisterCompanyRequest createRequest(){
        RegisterUserRequest adminRequest = createUserRequest();
        CompanyRequest companyRequest  = new CompanyRequest("Test","Test@gmail.com");
        return new RegisterCompanyRequest(companyRequest,adminRequest);
    }

    private RegisterUserRequest createUserRequest(){
        return new RegisterUserRequest(
                "user","user@gmail.com","user","user","password123"
        );
    }


}