package tech.giro.gtvarejo;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

class GtvarejoCreditBackendApplicationTest {

    @Nested
    @SpringBootTest
    @ActiveProfiles("test")
    class ContextLoads {

        @Test
        void should_load_application_context() {
        }
    }
}
