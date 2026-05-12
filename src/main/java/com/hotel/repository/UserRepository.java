package com.hotel.repository;

import com.hotel.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Додаємо цей метод, щоб Spring зрозумів, як шукати юзера за email
    Optional<User> findByEmail(String email);

    // Якщо в UserService ти також використовуєш пошук за username, додай і його:
    Optional<User> findByUsername(String username);
}