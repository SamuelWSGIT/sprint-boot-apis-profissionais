package br.com.hermex.auth;

import java.util.UUID;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints para cadastro, login e CRUD da própria conta autenticada. */
@RestController @RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService service; public AuthController(AuthService service){this.service=service;}
    @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED)
    public AuthDtos.TokenResponse register(@Valid @RequestBody AuthDtos.RegisterRequest body){return service.register(body);}
    @PostMapping("/login") public AuthDtos.TokenResponse login(@Valid @RequestBody AuthDtos.LoginRequest body){return service.login(body);}
    @GetMapping("/me") @SecurityRequirement(name="bearerAuth") public AuthDtos.UserResponse me(Authentication auth){return service.me(userId(auth));}
    @PutMapping("/me") @SecurityRequirement(name="bearerAuth") public AuthDtos.UserResponse update(@Valid @RequestBody AuthDtos.UpdateProfileRequest body,Authentication auth){return service.update(userId(auth),body);}
    @PatchMapping("/me/password") @SecurityRequirement(name="bearerAuth") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void password(@Valid @RequestBody AuthDtos.ChangePasswordRequest body,Authentication auth){service.changePassword(userId(auth),body);}
    @DeleteMapping("/me") @SecurityRequirement(name="bearerAuth") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(Authentication auth){service.delete(userId(auth));}
    private UUID userId(Authentication auth){return UUID.fromString(auth.getName());}
}
