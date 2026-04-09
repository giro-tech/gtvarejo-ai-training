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

class ReverseSimulationRequestDTOTest extends AbstractUnitTest {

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
            ReverseSimulationRequestDTO dto = new ReverseSimulationRequestDTO(
                12,
                new BigDecimal("1000.00")
            );

            Set<ConstraintViolation<ReverseSimulationRequestDTO>> violations = validator.validate(dto);

            assertThat(violations).isEmpty();
        }

        @Test
        void should_fail_validation_when_number_of_installments_is_null() {
            ReverseSimulationRequestDTO dto = new ReverseSimulationRequestDTO(
                null,
                new BigDecimal("1000.00")
            );

            Set<ConstraintViolation<ReverseSimulationRequestDTO>> violations = validator.validate(dto);

            assertThat(violations).hasSize(1);
            assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("numberOfInstallments"));
        }

        @Test
        void should_fail_validation_when_target_installment_amount_is_null() {
            ReverseSimulationRequestDTO dto = new ReverseSimulationRequestDTO(
                12,
                null
            );

            Set<ConstraintViolation<ReverseSimulationRequestDTO>> violations = validator.validate(dto);

            assertThat(violations).hasSize(1);
            assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("targetInstallmentAmount"));
        }

        @Test
        void should_fail_validation_when_number_of_installments_is_less_than_1() {
            ReverseSimulationRequestDTO dto = new ReverseSimulationRequestDTO(
                0,
                new BigDecimal("1000.00")
            );

            Set<ConstraintViolation<ReverseSimulationRequestDTO>> violations = validator.validate(dto);

            assertThat(violations).hasSize(1);
            assertThat(violations).anyMatch(v ->
                v.getPropertyPath().toString().equals("numberOfInstallments") &&
                v.getMessage().contains("1")
            );
        }

        @Test
        void should_fail_validation_when_number_of_installments_is_negative() {
            ReverseSimulationRequestDTO dto = new ReverseSimulationRequestDTO(
                -1,
                new BigDecimal("1000.00")
            );

            Set<ConstraintViolation<ReverseSimulationRequestDTO>> violations = validator.validate(dto);

            assertThat(violations).hasSize(1);
            assertThat(violations).anyMatch(v ->
                v.getPropertyPath().toString().equals("numberOfInstallments") &&
                v.getMessage().contains("1")
            );
        }

        @Test
        void should_fail_validation_when_number_of_installments_is_greater_than_99() {
            ReverseSimulationRequestDTO dto = new ReverseSimulationRequestDTO(
                100,
                new BigDecimal("1000.00")
            );

            Set<ConstraintViolation<ReverseSimulationRequestDTO>> violations = validator.validate(dto);

            assertThat(violations).hasSize(1);
            assertThat(violations).anyMatch(v ->
                v.getPropertyPath().toString().equals("numberOfInstallments") &&
                v.getMessage().contains("99")
            );
        }

        @Test
        void should_fail_validation_when_target_installment_amount_is_less_than_0_01() {
            ReverseSimulationRequestDTO dto = new ReverseSimulationRequestDTO(
                12,
                new BigDecimal("0.00")
            );

            Set<ConstraintViolation<ReverseSimulationRequestDTO>> violations = validator.validate(dto);

            assertThat(violations).hasSize(1);
            assertThat(violations).anyMatch(v ->
                v.getPropertyPath().toString().equals("targetInstallmentAmount") &&
                v.getMessage().contains("0.01")
            );
        }

        @Test
        void should_fail_validation_when_target_installment_amount_is_negative() {
            ReverseSimulationRequestDTO dto = new ReverseSimulationRequestDTO(
                12,
                new BigDecimal("-100.00")
            );

            Set<ConstraintViolation<ReverseSimulationRequestDTO>> violations = validator.validate(dto);

            assertThat(violations).hasSize(1);
            assertThat(violations).anyMatch(v ->
                v.getPropertyPath().toString().equals("targetInstallmentAmount") &&
                v.getMessage().contains("0.01")
            );
        }
    }
}
