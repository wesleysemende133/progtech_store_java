package com.progtech.backend.adapter.output.postgres;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.progtech.backend.adapter.output.postgres.entity.UserJpaEntity;

public interface SpringDataUserRepository extends JpaRepository<UserJpaEntity, Long> {
    Optional<UserJpaEntity> findByEmail(String email);
}