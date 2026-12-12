package com.maloy.iremember.services.user;

import com.maloy.iremember.dto.auth.registerCompanyRequest;
import com.maloy.iremember.dto.auth.registerUserRequest;
import com.maloy.iremember.entity.user.Company;
import com.maloy.iremember.entity.user.User;
import com.maloy.iremember.enums.user.UserRole;
import com.maloy.iremember.exceptions.user.CompanyAlreadyExistsException;
import com.maloy.iremember.exceptions.user.EmailAlreadyExistsException;
import com.maloy.iremember.repositories.user.CompanyRepository;
import com.maloy.iremember.repositories.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public User registerCompany(registerCompanyRequest request){
        if (companyRepository.existsByCompanyName(request.companyName())) {
            throw new CompanyAlreadyExistsException("Компания с таким названием уже существует");
        }

        Company company = new Company();
        company.setCompanyName(request.companyName());
        company.setCompanyEmail(request.companyEmail());
        companyRepository.save(company);
        return registerAdmin(request,company);
    }

    @Transactional
    public User registerUser(registerUserRequest request, Company company){
        verifyUserEmail(request.email());
        User user = new User();
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(UserRole.EMPLOYEE);
        user.setCompany(company);
        userRepository.save(user);
        return user;
    }

    private User registerAdmin(registerCompanyRequest request, Company company){
        verifyUserEmail(request.companyEmail());
        User admin = new User();
        admin.setUsername(request.username());
        admin.setEmail(request.companyEmail());
        admin.setFirstName(request.firstName());
        admin.setLastName(request.lastName());
        admin.setPassword(passwordEncoder.encode(request.password()));
        admin.setRole(UserRole.ADMIN);
        admin.setCompany(company);
        userRepository.save(admin);
        return admin;
    }

    private void verifyUserEmail(String email){
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException("Пользователь с таким email уже существует");
        }
    }
}
