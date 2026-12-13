package com.maloy.iremember.security;

import com.maloy.iremember.controllers.auth.AuthController;
import com.maloy.iremember.controllers.client.ClientController;
import com.maloy.iremember.entity.user.User;
import com.maloy.iremember.enums.user.UserRole;
import com.maloy.iremember.security.jwt.JwtAuthenticationFilter;
import com.maloy.iremember.security.jwt.JwtService;
import com.maloy.iremember.services.client.ClientService;
import com.maloy.iremember.services.user.UserService;
import io.jsonwebtoken.MalformedJwtException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(value = {ClientController.class, AuthController.class})
@Import({SecurityConfig.class, RestAuthenticationEntryPoint.class,
        RestAccessDeniedHandler.class, JwtAuthenticationFilter.class, PasswordEncoderConfig.class})
public class SecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ClientService clientService;
    @MockitoBean
    private JwtService jwtService;
    @MockitoBean
    private CustomUserDetailsService userDetailsService;

    @MockitoBean
    private UserService userService;
    @MockitoBean private AuthenticationManager authenticationManager;

    @Test
    void shouldReturn401_whenNoToken() throws Exception {
        mockMvc.perform(get("/api/clients"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Authentication required"));
    }

    @Test
    void shouldReturn401_whenTokenIsInvalid() throws Exception {
        when(jwtService.extractUsername("abc")).thenThrow(new MalformedJwtException("Invalid token"));
        mockMvc.perform(get("/api/clients").header("Authorization", "Bearer abc"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Authentication required"));
    }

    @Test
    void shouldReturn401_whenCredentialsAreInvalid() throws Exception{
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("Bad credentials"));
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                        "email":"fake@gmail.com",
                        "password":"fakepass"
                        }
                        """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void shouldReturn403_whenEmployeeRegistersUser() throws Exception {

        mockMvc.perform(post("/api/auth/register-user"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Access Denied"));
    }
    @Test
    void shouldReturnCurrentUser_whenAuthenticated() throws Exception{
        User user = new User();
        user.setEmail("admin@test.com");
        user.setRole(UserRole.ADMIN);
        user.setFirstName("Ilya");
        user.setLastName("Hilo");

        mockMvc.perform(get("/api/auth/me")
                        .with(SecurityMockMvcRequestPostProcessors.user(new CustomUserDetails(user))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }
}
