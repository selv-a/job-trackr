package com.jobtrackr;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// This is the default test class created with every Spring Boot project.
// SpringBootTest loads the full application context for integration tests.
// If the application context fails to load (e.g., missing bean), this test will FAIL,
// which helps us catch configuration errors early.
@SpringBootTest
class JobTrackrApplicationTests {

    @Test
    void contextLoads() {
        // This test just verifies that the Spring Boot application context loads
        // successfully without any errors. If there are configuration problems,
        // this test will tell you!
    }
}
