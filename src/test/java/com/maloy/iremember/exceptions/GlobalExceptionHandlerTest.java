package com.maloy.iremember.exceptions;

import com.maloy.iremember.dto.client.ClientRequest;
import com.maloy.iremember.exceptions.client.ClientNotFoundException;
import com.maloy.iremember.exceptions.common.PermissionDeniedException;
import com.maloy.iremember.exceptions.finance.ClientHasTransactionsException;
import jakarta.validation.Valid;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GlobalExceptionHandlerTest {
    private MockMvc mockMvc;

    @RestController
    static class TestController {
        @GetMapping("/test/not-found")
        void notFound() {
            throw new ClientNotFoundException("Client not found");
        }

        @GetMapping("/test/conflict")
        void conflict() {
            throw new ClientHasTransactionsException("Client has transaction exception");
        }

        @GetMapping("/test/forbidden")
        void forbidden() {
            throw new PermissionDeniedException("Permission denied");
        }

        @PostMapping("/test/validation")
        void validation(@Valid @RequestBody ClientRequest request) {
        }

    }

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new TestController()).setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void shouldReturn404_whenNotFoundExceptionThrown() throws Exception {
        mockMvc.perform(get("/test/not-found"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Client not found"));
    }

    @Test
    void shouldReturn409_whenConflictExceptionThrown() throws Exception {
        mockMvc.perform(get("/test/conflict"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Client has transaction exception"));
    }

    @Test
    void shouldReturn403_whenForbiddenExceptionThrown() throws Exception {
        mockMvc.perform(get("/test/forbidden"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Permission denied"));
    }

    @Test
    void shouldReturn200_whenRequestIsValid() throws Exception {
        mockMvc.perform(post("/test/validation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "goodemail@gmail.com", "firstName": "Anna", "lastName": "Smith", "phone": "+380984517468"}
                                """))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturn400WithFieldErrors_whenRequestIsInvalid() throws Exception {
        mockMvc.perform(post("/test/validation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "badEmail", "firstName": "A", "lastName": "B", "phone": "123"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.firstName", contains("First name must be 2-100 characters")))
                .andExpect(jsonPath("$.errors.lastName", contains("Last name must be 2-100 characters")))
                .andExpect(jsonPath("$.errors.email", contains("This is not email")));
    }

    @Test
    void shouldReturnAllErrorsForField_whenFieldViolatesSeveralConstraints() throws Exception {
        mockMvc.perform(post("/test/validation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "anna@mail.com", "firstName": "", "lastName": "Smith", "phone": "123"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.firstName", containsInAnyOrder(
                        "First Name is required",
                        "First name must be 2-100 characters")));
    }
}