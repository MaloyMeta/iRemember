package com.maloy.iremember.exceptions;

import com.maloy.iremember.exceptions.client.ClientNotFoundException;
import com.maloy.iremember.exceptions.common.PermissionDeniedException;
import com.maloy.iremember.exceptions.finance.ClientHasTransactionsException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GlobalExceptionHandlerTest {
    private MockMvc mockMvc;

    @RestController
    static class TestController{
        @GetMapping("/test/not-found")
        void notFound(){
            throw new ClientNotFoundException("Client not found");
        }

        @GetMapping("/test/conflict")
        void conflict(){
            throw new ClientHasTransactionsException("Client has transaction exception");
        }

        @GetMapping("/test/forbidden")
        void forbidden(){
            throw new PermissionDeniedException("Permission denied");
        }

    }

    @BeforeEach
    void setUp(){
        mockMvc = MockMvcBuilders.standaloneSetup(new TestController()).setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void shouldReturn404_whenNotFoundExceptionThrown() throws Exception{
        mockMvc.perform(get("/test/not-found"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Client not found"));
    }

    @Test
    void shouldReturn409_whenConflictExceptionThrown() throws Exception{
        mockMvc.perform(get("/test/conflict"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Client has transaction exception"));
    }

    @Test
    void shouldReturn403_whenForbiddenExceptionThrown() throws Exception{
        mockMvc.perform(get("/test/forbidden"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Permission denied"));
    }
}