package com.umerqureshicodes.backend.config;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.TestConstructor;
import org.springframework.test.web.servlet.MockMvc;

// Google login is switched off for the first release: its start URL must not redirect to Google.
@SpringBootTest
@AutoConfigureMockMvc
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
class OAuthDisabledTests {

    private final MockMvc mockMvc;

    OAuthDisabledTests(MockMvc mockMvc) {
        this.mockMvc = mockMvc;
    }

    @Test
    void google_login_endpoint_is_not_available() throws Exception {
        mockMvc.perform(get("/oauth2/authorization/google")).andExpect(status().isUnauthorized());
    }
}
