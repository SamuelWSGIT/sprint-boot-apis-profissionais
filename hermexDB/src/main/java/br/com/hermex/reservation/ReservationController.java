package br.com.hermex.reservation;

import java.util.List;
import java.util.UUID;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Operações de reservas sempre escopadas ao identificador autenticado no JWT. */
@RestController @RequestMapping("/api/v1/reservations") @SecurityRequirement(name="bearerAuth")
public class ReservationController {
    private final ReservationService service;public ReservationController(ReservationService service){this.service=service;}
    @GetMapping public List<ReservationDtos.Response> list(Authentication auth){return service.list(userId(auth));}
    @GetMapping("/{id}") public ReservationDtos.Response get(@PathVariable UUID id,Authentication auth){return service.get(userId(auth),id);}
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public ReservationDtos.Response create(@Valid @RequestBody ReservationDtos.Request body,Authentication auth){return service.create(userId(auth),body);}
    @PutMapping("/{id}") public ReservationDtos.Response update(@PathVariable UUID id,@Valid @RequestBody ReservationDtos.Request body,Authentication auth){return service.update(userId(auth),id,body);}
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void cancel(@PathVariable UUID id,Authentication auth){service.cancel(userId(auth),id);}
    private UUID userId(Authentication auth){return UUID.fromString(auth.getName());}
}
