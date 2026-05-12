package com.hotel.service;

import com.hotel.entity.Reservation;
import com.hotel.repository.ReservationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;

    public ReservationService(ReservationRepository reservationRepository) {
        this.reservationRepository = reservationRepository;
    }

    // Створити нове бронювання
    public Reservation createReservation(Reservation reservation) {
        reservation.setStatus("ACTIVE");
        return reservationRepository.save(reservation);
    }

    // Знайти всі бронювання конкретного гостя (для особистого кабінету)
    public List<Reservation> getUserReservations(Long userId) {
        return reservationRepository.findByUserId(userId);
    }

    // Знайти всі бронювання (для адміна)
    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }
}