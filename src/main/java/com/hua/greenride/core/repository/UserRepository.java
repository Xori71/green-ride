package com.hua.greenride.core.repository;

import com.hua.greenride.core.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    boolean existsByEmailIgnoreCase(final String email);

    boolean existsByPhoneNumber(final String phoneNumber);

    Optional<User> findByEmailIgnoreCase(final String email);

    Optional<User> findByEmailIgnoreCaseAndPasswordHashed(final String email, final String hashedPassword);
}
