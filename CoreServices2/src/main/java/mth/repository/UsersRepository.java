package mth.repository;

import mth.models.Users;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UsersRepository
        extends JpaRepository<Users, Long> {

    Users findByEmail(String email);

    Users findByUsername(String username);

    Users findByNameIgnoreCase(String name);

    long countByRole(Integer role);
}
