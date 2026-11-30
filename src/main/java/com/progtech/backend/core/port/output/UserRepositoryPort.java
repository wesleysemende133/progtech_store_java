package com.progtech.backend.core.port.output;

import java.util.List;
import java.util.Optional;
import com.progtech.backend.core.domain.User;
import com.progtech.backend.core.domain.enumeration.Role;

public interface UserRepositoryPort {
    User save(User user); // Serve tanto para criar como para atualizar (upsert/save)
    Optional<User> findUserByEmail(String email);
    Optional<User> findUserById(Long id);
    List<User> listAllUsers();
    void delete(Long id);
}