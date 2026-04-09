package tech.giro.gtvarejo.credit.domain.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.math.BigDecimal;
import java.util.Set;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import tech.giro.gtvarejo.testutil.AbstractUnitTest;

import static org.assertj.core.api.Assertions.assertThat;

class SimulationRequestDTOTest extends AbstractUnitTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Nested
    class BeanValidation {

        @Test
        void should_pass_validation_for_valid_request() {
            SimulationRequestDTO dto = new SimulationRequestDTO(
                12,
                new BigDecimal("10000.00")
            );

            Set<ConstraintViolation<SimulationRequestDTO>> violations = validator.validate(dto);

            assertThat(violations).isEmpty();
        }

        @Test
        void should_fail_validation_when_number_of_installments_is_null() {
            SimulationRequestDTO dto = new SimulationRequestDTO(
                null,
                new BigDecimal("10000.00")
            );

            Set<ConstraintViolation<SimulationRequestDTO>> violations = validator.validate(dto);

            assertThat(violations).hasSize(1);
            assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("numberOfInstallments"));
        }

        @Test
        void should_fail_validation_when_loan_amount_is_null() {
            SimulationRequestDTO dto = new SimulationRequestDTO(
                12,
                null
            );

            Set<ConstraintViolation<SimulationRequestDTO>> violations = validator.validate(dto);

            assertThat(violations).hasSize(1);
            assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("loanAmount"));
        }

        @Test
        void should_fail_validation_when_number_of_installments_is_less_than_1() {
            SimulationRequestDTO dto = new SimulationRequestDTO(
                0,
                new BigDecimal("10000.00")
            );

            Set<ConstraintViolation<SimulationRequestDTO>> violations = validator.validate(dto);

            assertThat(violations).hasSize(1);
            assertThat(violations).anyMatch(v ->
                v.getPropertyPath().toString().equals("numberOfInstallments") &&
                v.getMessage().contains("1")
            );
        }

        @Test
        void should_fail_validation_when_number_of_installments_is_negative() {
            SimulationRequestDTO dto = new SimulationRequestDTO(
                -1,
                new BigDecimal("10000.00")
            );

            Set<ConstraintViolation<SimulationRequestDTO>> violations = validator.validate(dto);

            assertThat(violations).hasSize(1);
            assertThat(violations).anyMatch(v ->
                v.getPropertyPath().toString().equals("numberOfInstallments") &&
                v.getMessage().contains("1")
            );
        }

        @Test
        void should_fail_validation_when_number_of_installments_is_greater_than_99() {
            SimulationRequestDTO dto = new SimulationRequestDTO(
                100,
                new BigDecimal("10000.00")
            );

            Set<ConstraintViolation<SimulationRequestDTO>> violations = validator.validate(dto);

            assertThat(violations).hasSize(1);
            assertThat(violations).anyMatch(v ->
                v.getPropertyPath().toString().equals("numberOfInstallments") &&
                v.getMessage().contains("99")
            );
        }

        @Test
        void should_fail_validation_when_loan_amount_is_less_than_0_01() {
            SimulationRequestDTO dto = new SimulationRequestDTO(
                12,
                new BigDecimal("0.00")
            );

            Set<ConstraintViolation<SimulationRequestDTO>> violations = validator.validate(dto);

            assertThat(violations).hasSize(1);
            assertThat(violations).anyMatch(v ->
                v.getPropertyPath().toString().equals("loanAmount") &&
                v.getMessage().contains("0.01")
            );
        }

        @Test
        void should_fail_validation_when_loan_amount_is_negative() {
            SimulationRequestDTO dto = new SimulationRequestDTO(
                12,
                new BigDecimal("-500.00")
            );

            Set<ConstraintViolation<SimulationRequestDTO>> violations = validator.validate(dto);

            assertThat(violations).hasSize(1);
            assertThat(violations).anyMatch(v ->
                v.getPropertyPath().toString().equals("loanAmount") &&
                v.getMessage().contains("0.01")
            );
        }
    }
}
