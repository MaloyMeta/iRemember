package com.maloy.iremember.services.user;

import com.maloy.iremember.dto.auth.RegisterCompanyRequest;
import com.maloy.iremember.dto.auth.RegisterUserRequest;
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
    public User registerCompany(RegisterCompanyRequest request){
        if(companyRepository.existsByCompanyName(request.company().companyName())){
            throw new CompanyAlreadyExistsException("Company with this name already exists");
        }
        if(companyRepository.existsByCompanyEmail(request.company().companyEmail())){
            throw new CompanyAlreadyExistsException("Company with this email already exists");
        }
        verifyUserEmail(request.admin().email());
        Company company = new Company();
        company.setCompanyName(request.company().companyName());
        company.setCompanyEmail(request.company().companyEmail());
        companyRepository.save(company);
        return registerAdmin(request.admin(),company);
    }


    private User createUser(RegisterUserRequest request,Company company, UserRole role){
        verifyUserEmail(request.email());
        User user = new User();
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(role);
        user.setCompany(company);
        userRepository.save(user);
        return user;
    }

    @Transactional
    public User registerUser(RegisterUserRequest request, Company company){
        return createUser(request,company,UserRole.EMPLOYEE);
    }

    private User registerAdmin(RegisterUserRequest request, Company company){
        return createUser(request,company,UserRole.ADMIN);
    }

    private void verifyUserEmail(String email){
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException("User with this email already exists");
        }
    }
}
