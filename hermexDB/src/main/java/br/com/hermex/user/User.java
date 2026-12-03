package br.com.hermex.user;

import java.time.Instant;
import java.util.UUID;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import org.hibernate.annotations.UuidGenerator;

/** Conta persistida; a senha é sempre guardada como hash BCrypt. */
@Entity
@Table(name = "users")
public class User {
    @Id @GeneratedValue @UuidGenerator
    private UUID id;
    @Column(nullable = false, length = 120)
    private String name;
    @Column(nullable = false, unique = true, length = 254)
    private String email;
    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected User() { }
    public User(String name, String email, String passwordHash) { this.name=name; this.email=email; this.passwordHash=passwordHash; }
    @PrePersist void stamp() { createdAt=Instant.now(); }
    public UUID getId(){return id;} public String getName(){return name;} public String getEmail(){return email;}
    public String getPasswordHash(){return passwordHash;} public Instant getCreatedAt(){return createdAt;}
    public void update(String name,String email){this.name=name;this.email=email;}
    public void changePassword(String hash){this.passwordHash=hash;}
}
