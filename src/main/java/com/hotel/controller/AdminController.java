package com.hotel.controller;

import com.hotel.repository.MessageRepository;
import com.hotel.repository.ReservationRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminController {

    private final ReservationRepository reservationRepository;
    private final MessageRepository messageRepository;

    public AdminController(ReservationRepository reservationRepository, MessageRepository messageRepository) {
        this.reservationRepository = reservationRepository;
        this.messageRepository = messageRepository;
    }

    @GetMapping("/admin")
    public String adminPanel(Model model) {
        model.addAttribute("title", "Панель адміністратора");
        // Завантажуємо всі дані з бази для адміна
        model.addAttribute("allBookings", reservationRepository.findAll());
        model.addAttribute("allMessages", messageRepository.findAll());
        return "admin";
    }
}