package com.sentinel;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
    "spring.flyway.enabled=false",
    "spring.jpa.hibernate.ddl-auto=none",
    "spring.datasource.url=jdbc:mysql://localhost:3306/api_key_sentinel_db",
    "spring.mail.host=localhost"
})
class ApiKeySentinelApplicationTests {

    @Test
    void contextLoads() {
        // Verifies that the Spring ApplicationContext loads without errors
    }
}

