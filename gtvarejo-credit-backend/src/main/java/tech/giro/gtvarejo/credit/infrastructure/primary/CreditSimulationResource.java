package tech.giro.gtvarejo.credit.infrastructure.primary;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import tech.giro.gtvarejo.credit.domain.dto.ReverseSimulationRequestDTO;
import tech.giro.gtvarejo.credit.domain.dto.ReverseSimulationResponseDTO;
import tech.giro.gtvarejo.credit.domain.dto.SimulationRequestDTO;
import tech.giro.gtvarejo.credit.domain.dto.SimulationResponseDTO;
import tech.giro.gtvarejo.credit.domain.facade.CreditSimulationFacade;

@RestController
@RequestMapping("/api/credit-simulations")
@Validated
public class CreditSimulationResource {

    private final CreditSimulationFacade facade;

    public CreditSimulationResource(CreditSimulationFacade facade) {
        this.facade = facade;
    }

    @PostMapping("/simulate")
    public Mono<ResponseEntity<SimulationResponseDTO>> simulate(
            @Valid @RequestBody SimulationRequestDTO request) {
        return facade.simulate(request)
            .map(ResponseEntity::ok);
    }

    @PostMapping("/simulate-by-installment")
    public Mono<ResponseEntity<ReverseSimulationResponseDTO>> simulateByInstallment(
            @Valid @RequestBody ReverseSimulationRequestDTO request) {
        return facade.simulateByInstallment(request)
            .map(ResponseEntity::ok);
    }
}
