package com.openclassrooms.mdd.repository;

import com.openclassrooms.mdd.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    Boolean existsByEmail(String email);

    Boolean existsByUsername(String username);

    Boolean existsByEmailAndIdNot(String email, int id);

    Boolean existsByUsernameAndIdNot(String username, int id);

    Optional<User> findByUsername(String username);

    Optional<User> findByUsernameOrEmail(String username, String email);
}
