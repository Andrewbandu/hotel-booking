package com.hotel.controller;

import com.hotel.entity.User;
import com.hotel.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

@Controller
public class AuthController {

    private final UserRepository userRepository;

    public AuthController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("title", "Реєстрація");
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute("user") User user,
                               @RequestParam String confirmPassword,
                               HttpSession session,
                               Model model) {

        // 1. ПЕРЕВІРКА ЧИ ЗБІГАЮТЬСЯ ПАРОЛІ
        if (!user.getPassword().equals(confirmPassword)) {
            model.addAttribute("error", "Паролі не збігаються!");
            return "register";
        }

        // 2. ПЕРЕВІРКА ЧИ ТАКИЙ ЛОГІН ВЖЕ Є
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            model.addAttribute("error", "Цей логін уже зайнятий!");
            return "register";
        }

        // 3. СТАВИМО РОЛЬ ПО ЗАМОВЧУВАННЮ
        user.setRole("USER");

        // 4. ЗБЕРЕЖЕННЯ
        User savedUser = userRepository.save(user);

        // Автоматичний вхід після реєстрації
        session.setAttribute("currentUser", savedUser);

        return "redirect:/?welcome";
    }

    @GetMapping("/login")
    public String showLoginForm(Model model) {
        model.addAttribute("title", "Вхід");
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        HttpSession session,
                        Model model) {

        Optional<User> userOpt = userRepository.findByUsername(username);

        if (userOpt.isPresent() && userOpt.get().getPassword().equals(password)) {
            session.setAttribute("currentUser", userOpt.get());
            return "redirect:/";
        }

        model.addAttribute("error", "Невірний логін або пароль");
        return "login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}