package com.hotel.controller;

import com.hotel.entity.ContactMessage;
import com.hotel.entity.User; // ДОДАНО: імпорт сутності User
import com.hotel.repository.AdditionalServiceRepository;
import com.hotel.repository.MessageRepository;
import com.hotel.repository. ReservationRepository;
import com.hotel.service.RoomService;

import jakarta.servlet.http.HttpSession; // ДОДАНО: Для роботи з сесіями (якщо у тебе старий Spring Boot, тут буде javax.servlet.http.HttpSession)
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class MainController {

    private final RoomService roomService;
    private final AdditionalServiceRepository serviceRepository;
    private final MessageRepository messageRepository;

    // ДОДАНО: Репозиторій для роботи з бронюваннями
    private final  ReservationRepository bookingRepository;


    public MainController(RoomService roomService,
                          AdditionalServiceRepository serviceRepository,
                          MessageRepository messageRepository,
                          ReservationRepository bookingRepository) {
        this.roomService = roomService;
        this.serviceRepository = serviceRepository;
        this.messageRepository = messageRepository;
        this.bookingRepository = bookingRepository;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("title", "Головна");
        return "index";
    }

    @GetMapping("/about")
    public String about(Model model) {
        model.addAttribute("title", "Про нас");
        return "about";
    }

    @GetMapping("/contacts")
    public String contacts(Model model) {
        model.addAttribute("title", "Контакти");
        return "contacts";
    }

    @PostMapping("/send-message")
    public String sendMessage(@RequestParam String name,
                              @RequestParam String email,
                              @RequestParam String message) {
        ContactMessage msg = new ContactMessage();
        msg.setName(name);
        msg.setEmail(email);
        msg.setMessage(message);
        messageRepository.save(msg);
        return "redirect:/contacts?success";
    }

    @GetMapping("/rooms")
    public String rooms(Model model) {
        model.addAttribute("title", "Номери");
        model.addAttribute("roomTypes", roomService.getAllRoomTypes());
        return "rooms";
    }

    @GetMapping("/services")
    public String services(Model model) {
        model.addAttribute("title", "Послуги");
        model.addAttribute("allServices", serviceRepository.findAll());
        return "services";
    }

    // ==========================================
    // НОВИЙ МЕТОД: СКАСУВАННЯ БРОНЮВАННЯ
    // ==========================================
    @PostMapping("/cancel-booking")
    public String cancelBooking(@RequestParam Long bookingId, HttpSession session) {
        // Перевіряємо, чи користувач залогінений
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login"; // Якщо не залогінений - викидаємо на форму входу
        }

        // Видаляємо бронювання з бази по ID
        bookingRepository.deleteById(bookingId);

        // Повертаємо назад на сторінку "Мої бронювання"
        return "redirect:/my-bookings";
    }
}