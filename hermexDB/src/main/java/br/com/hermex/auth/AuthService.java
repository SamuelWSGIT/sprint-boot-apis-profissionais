package br.com.hermex.auth;

import java.time.Instant;
import java.util.UUID;
import br.com.hermex.common.ConflictException;
import br.com.hermex.common.NotFoundException;
import br.com.hermex.common.UnauthorizedException;
import br.com.hermex.user.User;
import br.com.hermex.user.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Regras de cadastro, login e gerenciamento da conta do usuário atual. */
@Service
public class AuthService {
    private final UserRepository users; private final PasswordEncoder passwords; private final JwtEncoder encoder; private final long ttl;
    public AuthService(UserRepository users,PasswordEncoder passwords,JwtEncoder encoder,@Value("${app.jwt.ttl-seconds}") long ttl){this.users=users;this.passwords=passwords;this.encoder=encoder;this.ttl=ttl;}

    @Transactional
    public AuthDtos.TokenResponse register(AuthDtos.RegisterRequest request){
        String email=normalize(request.email());
        if(users.existsByEmailIgnoreCase(email)) throw new ConflictException("Já existe uma conta com este e-mail.");
        return token(users.save(new User(request.name().trim(),email,passwords.encode(request.password()))));
    }
    @Transactional(readOnly=true)
    public AuthDtos.TokenResponse login(AuthDtos.LoginRequest request){
        User user=users.findByEmailIgnoreCase(normalize(request.email())).orElseThrow(()->new UnauthorizedException("E-mail ou senha inválidos."));
        if(!passwords.matches(request.password(),user.getPasswordHash())) throw new UnauthorizedException("E-mail ou senha inválidos.");
        return token(user);
    }
    @Transactional(readOnly=true)
    public AuthDtos.UserResponse me(UUID id){return response(find(id));}
    @Transactional
    public AuthDtos.UserResponse update(UUID id,AuthDtos.UpdateProfileRequest request){
        User user=find(id); String email=normalize(request.email());
        if(!user.getEmail().equalsIgnoreCase(email)&&users.existsByEmailIgnoreCase(email))throw new ConflictException("Já existe uma conta com este e-mail.");
        user.update(request.name().trim(),email);return response(user);
    }
    @Transactional
    public void changePassword(UUID id,AuthDtos.ChangePasswordRequest request){
        User user=find(id);if(!passwords.matches(request.currentPassword(),user.getPasswordHash()))throw new UnauthorizedException("Senha atual inválida.");
        user.changePassword(passwords.encode(request.newPassword()));
    }
    @Transactional
    public void delete(UUID id){users.delete(find(id));}
    public User find(UUID id){return users.findById(id).orElseThrow(()->new NotFoundException("Usuário não encontrado."));}
    private AuthDtos.TokenResponse token(User user){
        Instant now=Instant.now(),expires=now.plusSeconds(ttl);
        var claims=JwtClaimsSet.builder().issuer("hermex-api").issuedAt(now).expiresAt(expires).subject(user.getId().toString()).claim("email",user.getEmail()).build();
        String jwt=encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(),claims)).getTokenValue();
        return new AuthDtos.TokenResponse(jwt,"Bearer",expires,response(user));
    }
    private AuthDtos.UserResponse response(User u){return new AuthDtos.UserResponse(u.getId(),u.getName(),u.getEmail(),u.getCreatedAt());}
    private String normalize(String email){return email.trim().toLowerCase(java.util.Locale.ROOT);}
}
