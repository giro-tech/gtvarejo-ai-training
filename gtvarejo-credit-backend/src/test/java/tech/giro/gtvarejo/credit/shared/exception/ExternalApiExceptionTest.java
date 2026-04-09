package tech.giro.gtvarejo.credit.shared.exception;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import tech.giro.gtvarejo.testutil.AbstractUnitTest;

import static org.assertj.core.api.Assertions.assertThat;

class ExternalApiExceptionTest extends AbstractUnitTest {

    @Nested
    class ConstructorWithStatusCode {

        @Test
        void should_create_exception_with_message_status_code_and_response_body() {
            String message = "External API error";
            int statusCode = 422;
            String responseBody = "{\"error\": \"Invalid request\"}";

            ExternalApiException exception = new ExternalApiException(message, statusCode, responseBody);

            assertThat(exception.getMessage()).isEqualTo(message);
            assertThat(exception.getStatusCode()).isEqualTo(statusCode);
            assertThat(exception.getResponseBody()).isEqualTo(responseBody);
            assertThat(exception.getCause()).isNull();
        }
    }

    @Nested
    class ConstructorWithCause {

        @Test
        void should_create_exception_with_message_and_cause() {
            String message = "Connection failed";
            Throwable cause = new java.net.ConnectException("Connection refused");

            ExternalApiException exception = new ExternalApiException(message, cause);

            assertThat(exception.getMessage()).isEqualTo(message);
            assertThat(exception.getCause()).isEqualTo(cause);
            assertThat(exception.getStatusCode()).isEqualTo(0);
            assertThat(exception.getResponseBody()).isNull();
        }
    }
}
