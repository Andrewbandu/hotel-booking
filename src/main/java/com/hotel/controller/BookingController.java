package com.hotel.controller;

import com.hotel.entity.*;
import com.hotel.repository.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Controller
public class BookingController {

    private final ReservationRepository reservationRepository;
    private final RoomRepository roomRepository;
    private final AdditionalServiceRepository serviceRepository;

    public BookingController(ReservationRepository reservationRepository,
                             RoomRepository roomRepository,
                             AdditionalServiceRepository serviceRepository) {
        this.reservationRepository = reservationRepository;
        this.roomRepository = roomRepository;
        this.serviceRepository = serviceRepository;
    }

    /**
     * НОВИЙ МЕТОД: Дозволяє забронювати номер, знаючи лише ID категорії (Standard, Deluxe тощо)
     */
    @GetMapping("/book-category/{typeId}")
    public String bookByCategory(@PathVariable Long typeId) {
        // Отримуємо всі номери з бази
        List<Room> allRooms = roomRepository.findAll();

        // Знаходимо перший доступний номер, який належить до цієї категорії
        Room availableRoom = allRooms.stream()
                .filter(room -> room.getRoomType().getId().equals(typeId))
                .findFirst()
                .orElse(null);

        if (availableRoom != null) {
            // Якщо номер знайдено — перенаправляємо на стандартну форму бронювання за ID номера
            return "redirect:/book/" + availableRoom.getId();
        }

        // Якщо в базі немає жодного номера такої категорії
        return "redirect:/rooms?error=no_rooms_available";
    }

    /**
     * Показ форми бронювання для конкретного номера
     */
    @GetMapping("/book/{roomId}")
    public String showBookingForm(@PathVariable Long roomId, HttpSession session, Model model) {
        User user = (User) session.getAttribute("currentUser");
        if (user == null) return "redirect:/login";

        Room room = roomRepository.findById(roomId).orElseThrow();

        model.addAttribute("room", room);
        model.addAttribute("allServices", serviceRepository.findAll());
        model.addAttribute("title", "Бронювання");
        return "booking";
    }

    /**
     * Збереження бронювання в базу даних
     */
    @PostMapping("/confirm-booking")
    public String confirmBooking(@RequestParam Long roomId,
                                 @RequestParam String checkIn,
                                 @RequestParam String checkOut,
                                 @RequestParam(required = false) List<Long> selectedServices,
                                 HttpSession session) {

        User user = (User) session.getAttribute("currentUser");
        if (user == null) return "redirect:/login";

        Room room = roomRepository.findById(roomId).orElseThrow();

        // Розрахунок кількості ночей
        LocalDate start = LocalDate.parse(checkIn);
        LocalDate end = LocalDate.parse(checkOut);
        long nights = ChronoUnit.DAYS.between(start, end);
        if (nights <= 0) nights = 1;

        // Базова ціна: ціна за ніч * кількість ночей
        double total = room.getPricePerNight() * nights;

        Reservation res = new Reservation();
        res.setUser(user);
        res.setRoom(room);
        res.setCheckInDate(start);
        res.setCheckOutDate(end);

        // Обробка додаткових послуг
        if (selectedServices != null && !selectedServices.isEmpty()) {
            List<AdditionalService> services = serviceRepository.findAllById(selectedServices);
            res.setServices(services);
            for (AdditionalService s : services) {
                total += s.getPrice();
            }
        }

        res.setTotalPrice(total);
        reservationRepository.save(res);

        return "redirect:/my-bookings?success";
    }

    /**
     * Список замовлень поточного користувача
     */
    @GetMapping("/my-bookings")
    public String myBookings(HttpSession session, Model model) {
        User user = (User) session.getAttribute("currentUser");
        if (user == null) return "redirect:/login";

        model.addAttribute("bookings", reservationRepository.findByUserId(user.getId()));
        model.addAttribute("title", "Мої бронювання");
        return "my-bookings";
    }
}