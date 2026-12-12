package com.sentinel.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sentinel.dto.ApiKeyRequest;
import com.sentinel.entity.ApiKey;
import com.sentinel.entity.User;
import com.sentinel.entity.enums.Environment;
import com.sentinel.entity.enums.KeyStatus;
import com.sentinel.entity.enums.Role;
import com.sentinel.repository.ApiKeyRepository;
import com.sentinel.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
    "spring.flyway.enabled=false",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;MODE=MySQL",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.mail.host=localhost"
})
class ApiKeySecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ApiKeyRepository apiKeyRepository;

    private User userOne;
    private User userTwo;

    @BeforeEach
    void setUp() {
        apiKeyRepository.deleteAll();
        userRepository.deleteAll();

        userOne = new User("user_one", "one@example.com", "$2a$10$xyz", "User One", Role.ROLE_USER);
        userRepository.save(userOne);

        userTwo = new User("user_two", "two@example.com", "$2a$10$xyz", "User Two", Role.ROLE_USER);
        userRepository.save(userTwo);
    }

    @Test
    @DisplayName("GET /api/keys - Should reject unauthenticated requests with 401 Unauthorized")
    void getKeys_Unauthenticated_Rejected() throws Exception {
        mockMvc.perform(get("/api/keys"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "user_one")
    @DisplayName("POST /api/keys - Should create key with masked identifier for authenticated user")
    void createKey_Authenticated_Success() throws Exception {
        ApiKeyRequest request = new ApiKeyRequest(
                "OpenAI GPT Key",
                "OpenAI",
                "sk-proj-abc123456789xyz0000",
                Environment.PRODUCTION,
                LocalDate.now(),
                LocalDate.now().plusDays(40),
                "Production LLM integration",
                null
        );

        mockMvc.perform(post("/api/keys")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.apiName").value("OpenAI GPT Key"))
                .andExpect(jsonPath("$.maskedKey").value("sk-proj-••••••••0000"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    @WithMockUser(username = "user_two")
    @DisplayName("GET /api/keys/{id} - Should reject cross-user access (User Two cannot view User One's key)")
    void getKey_CrossUserAccess_Forbidden() throws Exception {
        // Create key owned by userOne
        ApiKey keyOwnedByOne = new ApiKey(
                userOne, null, "Confidential Key", "Stripe", "rk_••••1111",
                Environment.PRODUCTION, LocalDate.now(), LocalDate.now().plusDays(20),
                null, KeyStatus.EXPIRING_SOON
        );
        ApiKey saved = apiKeyRepository.save(keyOwnedByOne);

        // Attempt access as user_two
        mockMvc.perform(get("/api/keys/" + saved.getId()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.message").value("You do not have permission to access API Key #" + saved.getId()));
    }

    @Test
    @WithMockUser(username = "user_one")
    @DisplayName("POST /api/keys - Should reject key creation when required fields are missing")
    void createKey_ValidationErrors() throws Exception {
        ApiKeyRequest invalidRequest = new ApiKeyRequest(
                "",                 // blank API name
                "",                 // blank provider
                "",                 // blank key identifier
                null,               // null environment
                null,               // null creation date
                null,               // null expiration date
                null,
                null
        );

        mockMvc.perform(post("/api/keys")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.apiName").exists())
                .andExpect(jsonPath("$.validationErrors.providerName").exists())
                .andExpect(jsonPath("$.validationErrors.keyIdentifier").exists());
    }
}

