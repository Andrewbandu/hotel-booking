package com.hotel.repository;

import com.hotel.entity.ContactMessage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MessageRepository extends JpaRepository<ContactMessage, Long> {
}