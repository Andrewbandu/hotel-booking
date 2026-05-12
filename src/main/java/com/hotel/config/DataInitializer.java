package com.hotel.config;

import com.hotel.entity.*;
import com.hotel.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RoomTypeRepository roomTypeRepository;
    private final RoomRepository roomRepository;
    private final AdditionalServiceRepository serviceRepository;
    private final UserRepository userRepository;

    public DataInitializer(RoomTypeRepository roomTypeRepository,
                           RoomRepository roomRepository,
                           AdditionalServiceRepository serviceRepository,
                           UserRepository userRepository) {
        this.roomTypeRepository = roomTypeRepository;
        this.roomRepository = roomRepository;
        this.serviceRepository = serviceRepository;
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) throws Exception {

        // 1. СТВОРЮЄМО АДМІНІСТРАТОРА
        if (userRepository.findByUsername("admin").isEmpty()) {
            User admin = new User();
            admin.setFirstName("Головний");
            admin.setLastName("Адміністратор");
            admin.setUsername("admin");
            admin.setPassword("admin123");
            admin.setEmail("admin@hotel.ua");
            admin.setRole("ADMIN");
            userRepository.save(admin);
            System.out.println(">>> Адмін створений: admin / admin123");
        }

        // 2. НАПОВНЕННЯ НОМЕРІВ ТА ТИПІВ (якщо порожньо)
        if (roomTypeRepository.count() == 0) {
            System.out.println(">>> Наповнюю базу номерами...");

            RoomType standard = createType("Standard", "Затишний номер для відпочинку за вигідною ціною.", "/images/room-standard.png");
            RoomType superior = createType("Superior", "Покращений номер з панорамним вікном та робочою зоною.", "/images/room-superior.png");
            RoomType deluxe = createType("Deluxe", "Розкішний люкс із лаунж-зоною та преміальним сервісом.", "/images/room-deluxe.png");
            RoomType presidential = createType("Presidential", "Найкращий номер готелю: ексклюзивний дизайн та величезний простір.", "/images/room-presidential.png");

            // Створюємо 6 номерів
            createRoom("101", 1500.0, 2, standard);
            createRoom("102", 1500.0, 2, standard);
            createRoom("201", 3200.0, 2, superior);
            createRoom("202", 3200.0, 2, superior);
            createRoom("301", 5500.0, 3, deluxe);
            createRoom("501", 15000.0, 4, presidential);
        }

        // 3. НАПОВНЕННЯ ПОСЛУГ (якщо порожньо)
        if (serviceRepository.count() == 0) {
            System.out.println(">>> Додаю додаткові послуги...");

            createService("Басейн та Спа", 450.0, "Відпочиньте у великому басейні з підігрівом.", "/images/service-pool.png");
            createService("Ресторан", 1200.0, "Вечеря від шеф-кухаря та сніданки шведський стіл.", "/images/service-rest.png");
            createService("Тренажерний зал", 0.0, "Сучасне обладнання для вашої форми.", "/images/service-gym.png");
        }

        System.out.println(">>> Ініціалізацію даних завершено!");
    }

    // Допоміжні методи
    private RoomType createType(String name, String desc, String path) {
        RoomType type = new RoomType();
        type.setName(name);
        type.setDescription(desc);
        type.setImagePath(path);
        return roomTypeRepository.save(type);
    }

    private void createRoom(String number, Double price, Integer capacity, RoomType type) {
        Room room = new Room();
        room.setRoomNumber(number);
        room.setPricePerNight(price);
        room.setCapacity(capacity);
        room.setRoomType(type);
        roomRepository.save(room);
    }

    private void createService(String name, Double price, String desc, String path) {
        AdditionalService service = new AdditionalService();
        service.setServiceName(name);
        service.setPrice(price);
        service.setDescription(desc);
        service.setImagePath(path);
        serviceRepository.save(service);
    }
}