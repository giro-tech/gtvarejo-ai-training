package tech.giro.gtvarejo.credit.infrastructure.primary;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import tech.giro.gtvarejo.credit.domain.dto.ContractRequestDTO;
import tech.giro.gtvarejo.credit.domain.dto.ContractResponseDTO;
import tech.giro.gtvarejo.credit.domain.facade.CreditContractFacade;

@RestController
@RequestMapping("/api/credit-contracts")
@Validated
public class CreditContractResource {

    private static final Logger log = LoggerFactory.getLogger(CreditContractResource.class);

    private final CreditContractFacade creditContractFacade;

    public CreditContractResource(CreditContractFacade creditContractFacade) {
        this.creditContractFacade = creditContractFacade;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<ContractResponseDTO> create(@Valid @RequestBody ContractRequestDTO request) {
        log.info("Received credit contract request");
        return creditContractFacade.contract(request);
    }
}
