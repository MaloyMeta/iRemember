package com.maloy.iremember.controllers.auth;

import com.maloy.iremember.dto.auth.AuthenticationResponse;
import com.maloy.iremember.dto.auth.LoginUserRequest;
import com.maloy.iremember.dto.auth.RegisterCompanyRequest;
import com.maloy.iremember.dto.auth.RegisterUserRequest;
import com.maloy.iremember.entity.user.Company;
import com.maloy.iremember.entity.user.User;
import com.maloy.iremember.security.CustomUserDetails;
import com.maloy.iremember.security.jwt.JwtService;
import com.maloy.iremember.services.user.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserService userService;

    @PostMapping("/register-company")
    public ResponseEntity<AuthenticationResponse> registerCompany(@Valid @RequestBody RegisterCompanyRequest request) {

        User admin = userService.registerCompany(request);

        String token = jwtService.generateToken(new CustomUserDetails(admin));
        return ResponseEntity.ok(new AuthenticationResponse(token));
    }

    @PostMapping("/register-user")
    public ResponseEntity<AuthenticationResponse> registerUser(@Valid @RequestBody RegisterUserRequest request,
                                                               @AuthenticationPrincipal CustomUserDetails currentAdmin) {

        Company company = currentAdmin.getUser().getCompany();

        User user = userService.registerUser(request, company);

        String token = jwtService.generateToken(new CustomUserDetails(user));
        return ResponseEntity.ok(new AuthenticationResponse(token));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> login(@Valid @RequestBody LoginUserRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );
        CustomUserDetails customUserDetails = (CustomUserDetails) authentication.getPrincipal();

        String token = jwtService.generateToken(customUserDetails);
        return ResponseEntity.ok(new AuthenticationResponse(token));
    }

}
