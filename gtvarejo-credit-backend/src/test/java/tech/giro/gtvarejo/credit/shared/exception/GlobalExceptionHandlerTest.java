package tech.giro.gtvarejo.credit.shared.exception;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import java.net.ConnectException;
import java.net.URI;
import java.time.Instant;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import tech.giro.gtvarejo.credit.infrastructure.primary.CreditSimulationResource;
import tech.giro.gtvarejo.testutil.AbstractUnitTest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest extends AbstractUnitTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Nested
    class HandleExternalApi {

        @Test
        void should_return_problem_detail_with_bad_gateway_status() {
            ExternalApiException exception = new ExternalApiException(
                "External API returned error: 422",
                422,
                "{\"error\": \"Invalid request\"}"
            );

            ProblemDetail result = handler.handleExternalApi(exception);

            assertThat(result.getStatus()).isEqualTo(HttpStatus.BAD_GATEWAY.value());
            assertThat(result.getTitle()).isEqualTo("External API Error");
            assertThat(result.getDetail()).isEqualTo("External API returned error: 422");
            assertThat(result.getType()).isEqualTo(URI.create("about:blank"));
            assertThat(result.getProperties()).containsKey("timestamp");
            assertThat(result.getProperties().get("timestamp")).isInstanceOf(Instant.class);
            assertThat(result.getProperties().get("statusCode")).isEqualTo(422);
        }
    }

    @Nested
    class HandleWebClientResponse {

        @Test
        void should_return_problem_detail_for_web_client_response_exception() {
            WebClientResponseException exception = WebClientResponseException.create(
                422,
                "Unprocessable Entity",
                HttpHeaders.EMPTY,
                new byte[0],
                null
            );

            ProblemDetail result = handler.handleWebClientResponse(exception);

            assertThat(result.getStatus()).isEqualTo(HttpStatus.BAD_GATEWAY.value());
            assertThat(result.getTitle()).isEqualTo("External API Error");
            assertThat(result.getDetail()).isEqualTo("External API returned error");
            assertThat(result.getType()).isEqualTo(URI.create("about:blank"));
            assertThat(result.getProperties()).containsKey("timestamp");
            assertThat(result.getProperties().get("timestamp")).isInstanceOf(Instant.class);
            assertThat(result.getProperties().get("externalStatus")).isEqualTo(422);
        }
    }

    @Nested
    class HandleWebClientRequest {

        @Test
        void should_return_problem_detail_for_web_client_request_exception() {
            WebClientRequestException exception = new WebClientRequestException(
                new ConnectException("Connection refused"),
                HttpMethod.POST,
                URI.create("http://localhost:8083/api/simulations/simulate"),
                HttpHeaders.EMPTY
            );

            ProblemDetail result = handler.handleWebClientRequest(exception);

            assertThat(result.getStatus()).isEqualTo(HttpStatus.BAD_GATEWAY.value());
            assertThat(result.getTitle()).isEqualTo("External API Connection Error");
            assertThat(result.getDetail()).isEqualTo("Failed to connect to external API");
            assertThat(result.getType()).isEqualTo(URI.create("about:blank"));
            assertThat(result.getProperties()).containsKey("timestamp");
            assertThat(result.getProperties().get("timestamp")).isInstanceOf(Instant.class);
        }
    }

    @Nested
    class HandleBusinessValidation {

        @Test
        void should_return_problem_detail_for_business_validation_exception() {
            BusinessValidationException exception = new BusinessValidationException(
                "Bank account data is required when type is ACCOUNT",
                "BANK_ACCOUNT_REQUIRED"
            );

            ProblemDetail result = handler.handleBusinessValidation(exception);

            assertThat(result.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
            assertThat(result.getTitle()).isEqualTo("Business Validation Error");
            assertThat(result.getDetail()).isEqualTo("Bank account data is required when type is ACCOUNT");
            assertThat(result.getType()).isEqualTo(URI.create("about:blank"));
            assertThat(result.getProperties()).containsKey("timestamp");
            assertThat(result.getProperties().get("timestamp")).isInstanceOf(Instant.class);
            assertThat(result.getProperties().get("errorCode")).isEqualTo("BANK_ACCOUNT_REQUIRED");
        }
    }

    @Nested
    class HandleValidation {

        @Test
        void should_return_problem_detail_with_field_errors() throws Exception {
            MethodParameter methodParameter = new MethodParameter(
                CreditSimulationResource.class.getDeclaredMethod("simulate", tech.giro.gtvarejo.credit.domain.dto.SimulationRequestDTO.class),
                0
            );
            BindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "request");
            bindingResult.addError(new FieldError("request", "loanAmount", "must not be null"));
            bindingResult.addError(new FieldError("request", "numberOfInstallments", "must be greater than 0"));
            WebExchangeBindException exception = new WebExchangeBindException(methodParameter, bindingResult);

            ProblemDetail result = handler.handleValidation(exception);

            assertThat(result.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
            assertThat(result.getTitle()).isEqualTo("Validation Error");
            assertThat(result.getDetail()).isEqualTo("Validation failed");
            assertThat(result.getType()).isEqualTo(URI.create("about:blank"));
            assertThat(result.getProperties()).containsKey("timestamp");
            assertThat(result.getProperties()).containsKey("errors");

            @SuppressWarnings("unchecked")
            Map<String, String> errors = (Map<String, String>) result.getProperties().get("errors");
            assertThat(errors).containsEntry("loanAmount", "must not be null");
            assertThat(errors).containsEntry("numberOfInstallments", "must be greater than 0");
        }
    }

    @Nested
    class HandleConstraintViolation {

        @Test
        void should_return_problem_detail_with_constraint_violations() {
            Set<ConstraintViolation<?>> violations = new HashSet<>();

            ConstraintViolation<?> violation1 = mock(ConstraintViolation.class);
            Path path1 = mock(Path.class);
            when(path1.toString()).thenReturn("numberOfInstallments");
            when(violation1.getPropertyPath()).thenReturn(path1);
            when(violation1.getMessage()).thenReturn("must be greater than 0");
            violations.add(violation1);

            ConstraintViolation<?> violation2 = mock(ConstraintViolation.class);
            Path path2 = mock(Path.class);
            when(path2.toString()).thenReturn("loanAmount");
            when(violation2.getPropertyPath()).thenReturn(path2);
            when(violation2.getMessage()).thenReturn("must be positive");
            violations.add(violation2);

            ConstraintViolationException exception = new ConstraintViolationException("Validation failed", violations);

            ProblemDetail result = handler.handleConstraintViolation(exception);

            assertThat(result.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
            assertThat(result.getTitle()).isEqualTo("Validation Error");
            assertThat(result.getDetail()).isEqualTo("Constraint violation");
            assertThat(result.getType()).isEqualTo(URI.create("about:blank"));
            assertThat(result.getProperties()).containsKey("timestamp");
            assertThat(result.getProperties()).containsKey("errors");

            @SuppressWarnings("unchecked")
            Map<String, String> errors = (Map<String, String>) result.getProperties().get("errors");
            assertThat(errors).containsEntry("numberOfInstallments", "must be greater than 0");
            assertThat(errors).containsEntry("loanAmount", "must be positive");
        }
    }

    @Nested
    class HandleGeneric {

        @Test
        void should_return_problem_detail_for_generic_exception() {
            Exception exception = new RuntimeException("Unexpected error");

            ProblemDetail result = handler.handleGeneric(exception);

            assertThat(result.getStatus()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR.value());
            assertThat(result.getTitle()).isEqualTo("Internal Server Error");
            assertThat(result.getDetail()).isEqualTo("An unexpected error occurred");
            assertThat(result.getType()).isEqualTo(URI.create("about:blank"));
            assertThat(result.getProperties()).containsKey("timestamp");
            assertThat(result.getProperties().get("timestamp")).isInstanceOf(Instant.class);
        }
    }
}
