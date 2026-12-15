package com.progtech.backend.core.domain;

import java.time.Instant;
import com.progtech.backend.core.domain.enumeration.Role;

public class User {
    private Long id;
    private String name;
    private String email;
    private String passwordHash;
    private String phone;
    private String adress;
    private Role role;
    private boolean active;
    private Instant createdAt;
    private Instant updatedAt;

    public User(Long id, String name, String email,
                String passwordHash, String phone,
                Role role, String adress,
                Instant createdAt, Instant updatedAt) {
        this(id, name, email, passwordHash, phone, role, adress, true, createdAt, updatedAt);
    }

    public User(Long id, String name, String email,
                String passwordHash, String phone,
                Role role, String adress, boolean active,
                Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
        this.phone = phone;
        this.adress = adress;
        this.role = role != null ? role : Role.ROLE_CUSTOMER;
        this.active = active;
        this.createdAt = createdAt != null ? createdAt : Instant.now();
        this.updatedAt = updatedAt;
        validate();
    }

    public void validate() {
        if (name == null || name.isBlank()) {
            throw new DomainException("O nome não pode ser nulo ou vazio.");
        }
        if (email == null || email.isBlank()) {
            throw new DomainException("O email não pode ser nulo ou vazio.");
        }
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new DomainException("O password hash não pode ser nulo ou vazio.");
        }
    }

    // Métodos de negócio para atualizar dados internamente no domínio
    public void updateProfile(String name, String phone, String adress) {
        if (name != null && !name.isBlank()) { this.name = name; }
        this.phone = phone;
        this.adress = adress;
        this.updatedAt = Instant.now();
    }

    public void updateRole(Role newRole) {
        if (newRole != null) {
            this.role = newRole;
            this.updatedAt = Instant.now();
        }
    }

    public void updateStatus(boolean active) {
        this.active = active;
        this.updatedAt = Instant.now();
    }

    // Getters
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getPhone() { return phone; }
    public String getAdress() { return adress; }
    public Role getRole() { return role; }
    public boolean isActive() { return active; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}