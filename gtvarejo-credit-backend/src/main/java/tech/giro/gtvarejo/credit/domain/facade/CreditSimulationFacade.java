package tech.giro.gtvarejo.credit.domain.facade;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import tech.giro.gtvarejo.credit.domain.dto.ReverseSimulationRequestDTO;
import tech.giro.gtvarejo.credit.domain.dto.ReverseSimulationResponseDTO;
import tech.giro.gtvarejo.credit.domain.dto.SimulationInstallmentDTO;
import tech.giro.gtvarejo.credit.domain.dto.SimulationRequestDTO;
import tech.giro.gtvarejo.credit.domain.dto.SimulationResponseDTO;
import tech.giro.gtvarejo.credit.domain.enums.AmortizationMethod;
import tech.giro.gtvarejo.credit.domain.enums.FareFinancing;
import tech.giro.gtvarejo.credit.domain.enums.GraceCalculation;
import tech.giro.gtvarejo.credit.domain.enums.IofFinancing;
import tech.giro.gtvarejo.credit.domain.enums.IofRateType;
import tech.giro.gtvarejo.credit.domain.enums.LimitIofCalculation;
import tech.giro.gtvarejo.credit.domain.enums.PersonType;
import tech.giro.gtvarejo.credit.domain.enums.TermDaysCalculation;
import tech.giro.gtvarejo.credit.infrastructure.external.loansimulator.LoanSimulatorApiClient;
import tech.giro.gtvarejo.credit.infrastructure.external.loansimulator.dto.request.CalculationSettings;
import tech.giro.gtvarejo.credit.infrastructure.external.loansimulator.dto.request.FinancingSettings;
import tech.giro.gtvarejo.credit.infrastructure.external.loansimulator.dto.request.LoanSimulationRequest;
import tech.giro.gtvarejo.credit.infrastructure.external.loansimulator.dto.request.ReverseSimulationRequest;
import tech.giro.gtvarejo.credit.infrastructure.external.loansimulator.dto.response.SimulatedLoanInstallmentResponse;
import tech.giro.gtvarejo.credit.infrastructure.external.loansimulator.dto.response.SimulatedLoanResponse;
import tech.giro.gtvarejo.credit.shared.config.LoanSimulatorProperties;
import tech.giro.gtvarejo.credit.shared.exception.ExternalApiException;

@Component
public class CreditSimulationFacade {

    private static final Logger log = LoggerFactory.getLogger(CreditSimulationFacade.class);
    private static final BigDecimal FIXED_MONTHLY_TAX = new BigDecimal("0.04");
    private static final PersonType FIXED_PERSON_TYPE = PersonType.INDIVIDUAL;
    private static final IofRateType FIXED_IOF_RATE_TYPE = IofRateType.INDIVIDUAL;
    private static final BigDecimal FIXED_FARE_AMOUNT = BigDecimal.ZERO;
    private static final int FIRST_INSTALLMENT_DAYS_OFFSET = 30;

    private static final CalculationSettings DEFAULT_CALCULATION = new CalculationSettings(
        TermDaysCalculation.CONTINUOUS_DAYS,
        GraceCalculation.NO_GRACE,
        LimitIofCalculation.CLOSED_YEAR_365_DAYS,
        AmortizationMethod.PRICE
    );

    private static final FinancingSettings DEFAULT_FINANCING = new FinancingSettings(
        IofFinancing.IOF_FINANCED,
        FareFinancing.FARE_FINANCED
    );

    private final LoanSimulatorApiClient apiClient;
    private final LoanSimulatorProperties properties;

    public CreditSimulationFacade(LoanSimulatorApiClient apiClient, LoanSimulatorProperties properties) {
        this.apiClient = apiClient;
        this.properties = properties;
    }

    public Mono<SimulationResponseDTO> simulate(SimulationRequestDTO request) {
        log.info("Processing simulation request: installments={}, amount={}", request.numberOfInstallments(), request.loanAmount());
        LocalDate loanDate = LocalDate.now();
        LocalDate firstInstallmentDueDate = loanDate.plusDays(FIRST_INSTALLMENT_DAYS_OFFSET);

        LoanSimulationRequest externalRequest = new LoanSimulationRequest(
            request.numberOfInstallments(),
            loanDate,
            firstInstallmentDueDate,
            FIXED_MONTHLY_TAX,
            request.loanAmount(),
            FIXED_FARE_AMOUNT,
            FIXED_PERSON_TYPE,
            FIXED_IOF_RATE_TYPE,
            DEFAULT_CALCULATION,
            DEFAULT_FINANCING,
            properties.sourceKey(),
            properties.effectiveCostMethod(),
            properties.graceInterestMethod()
        );

        return apiClient.simulate(externalRequest)
            .map(this::toSimulationResponseDTO);
    }

    public Mono<ReverseSimulationResponseDTO> simulateByInstallment(ReverseSimulationRequestDTO request) {
        log.info("Processing reverse simulation request: installments={}, targetAmount={}", request.numberOfInstallments(), request.targetInstallmentAmount());
        LocalDate loanDate = LocalDate.now();
        LocalDate firstInstallmentDueDate = loanDate.plusDays(FIRST_INSTALLMENT_DAYS_OFFSET);

        ReverseSimulationRequest externalRequest = new ReverseSimulationRequest(
            request.numberOfInstallments(),
            loanDate,
            firstInstallmentDueDate,
            FIXED_MONTHLY_TAX,
            request.targetInstallmentAmount(),
            FIXED_FARE_AMOUNT,
            FIXED_PERSON_TYPE,
            FIXED_IOF_RATE_TYPE,
            DEFAULT_CALCULATION,
            DEFAULT_FINANCING,
            properties.sourceKey(),
            properties.effectiveCostMethod(),
            properties.graceInterestMethod()
        );

        return apiClient.simulateByInstallment(externalRequest)
            .map(response -> {
                if (response.simulation() == null) {
                    throw new ExternalApiException("External API returned null simulation in reverse response", 0, null);
                }
                if (!Boolean.TRUE.equals(response.converged())) {
                    log.warn("Reverse simulation did not converge for installments={}, targetAmount={}", 
                        request.numberOfInstallments(), request.targetInstallmentAmount());
                }
                return new ReverseSimulationResponseDTO(
                    response.loanAmount(),
                    response.targetInstallmentAmount(),
                    response.actualInstallmentAmount(),
                    response.convergenceDelta(),
                    response.iterations(),
                    response.converged(),
                    toSimulationResponseDTO(response.simulation())
                );
            });
    }

    private SimulationResponseDTO toSimulationResponseDTO(SimulatedLoanResponse response) {
        List<SimulationInstallmentDTO> installments = response.installments() != null
            ? response.installments().stream().map(this::toInstallmentDTO).toList()
            : List.of();

        return new SimulationResponseDTO(
            response.integrationReference(),
            response.numberOfInstallments(),
            response.loanDate(),
            response.firstInstallmentDueDate(),
            response.lastInstallmentDueDate(),
            response.loanMonthlyTax(),
            response.loanYearlyTax(),
            response.fareAmount(),
            response.iofAmount(),
            response.loanAmount(),
            response.firstInstallmentAmount(),
            response.taxesAmount(),
            response.disbursementAmount(),
            response.financedAmount(),
            response.debitAmount(),
            response.effectiveMonthlyCost(),
            response.effectiveYearlyCost(),
            response.dailyIof(),
            response.additionalIof(),
            response.limitTaxableIofAmount(),
            installments
        );
    }

    private SimulationInstallmentDTO toInstallmentDTO(SimulatedLoanInstallmentResponse installment) {
        return new SimulationInstallmentDTO(
            installment.installmentNumber(),
            installment.termDays(),
            installment.dueDate(),
            installment.installmentAmount(),
            installment.taxAmount(),
            installment.outstandingBalance(),
            installment.amortizedCapital(),
            installment.iofAmount(),
            installment.dailyIofAmount(),
            installment.additionalIofAmount()
        );
    }
}
